package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.DefaultData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class AppRepository(private val db: AppDatabase) {

    private val userProfileDao = db.userProfileDao()
    private val groceryDao = db.groceryDao()
    private val groceryHistoryDao = db.groceryHistoryDao()
    private val waterLogDao = db.waterLogDao()

    val userProfile: Flow<UserProfileEntity?> = userProfileDao.getUserProfile()
    val groceryHistory: Flow<List<GroceryHistoryEntity>> = groceryHistoryDao.getAllHistory()

    suspend fun ensureProfileExists(): UserProfileEntity {
        var profile = userProfileDao.getUserProfileDirect()
        if (profile == null) {
            profile = UserProfileEntity()
            userProfileDao.saveUserProfile(profile)
        }
        return profile
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        userProfileDao.saveUserProfile(profile)
    }

    fun getGroceryItems(monthIndex: Int): Flow<List<GroceryItemEntity>> {
        return groceryDao.getGroceryItems(monthIndex)
    }

    suspend fun ensureGroceryItemsLoaded(monthIndex: Int): List<GroceryItemEntity> {
        var items = groceryDao.getGroceryItemsDirect(monthIndex)
        if (items.isEmpty()) {
            val initial = DefaultData.getInitialGroceryItems(monthIndex).map { (category, name, price) ->
                GroceryItemEntity(
                    monthIndex = monthIndex,
                    category = category,
                    name = name,
                    quantity = "1",
                    price = price,
                    isInCart = false
                )
            }
            groceryDao.insertItems(initial)
            items = groceryDao.getGroceryItemsDirect(monthIndex)
        }
        return items
    }

    suspend fun toggleGroceryCart(item: GroceryItemEntity) {
        groceryDao.updateItem(item.copy(isInCart = !item.isInCart))
    }

    suspend fun updateGroceryPrice(item: GroceryItemEntity, newPrice: Double) {
        groceryDao.updateItem(item.copy(price = newPrice))
    }

    suspend fun addCustomGroceryItem(monthIndex: Int, category: String, name: String, price: Double) {
        groceryDao.insertItems(
            listOf(
                GroceryItemEntity(
                    monthIndex = monthIndex,
                    category = category,
                    name = name,
                    quantity = "1",
                    price = price,
                    isInCart = false
                )
            )
        )
    }

    suspend fun deleteGroceryItem(item: GroceryItemEntity) {
        groceryDao.deleteItem(item)
    }

    suspend fun completeGroceryMonth(currentMonth: Int, totalItems: Int, totalSpent: Double): Int {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val history = GroceryHistoryEntity(
            monthName = "Feira do Mês $currentMonth",
            completedDate = currentDate,
            totalItems = totalItems,
            totalSpent = totalSpent
        )
        groceryHistoryDao.insertHistory(history)

        val nextMonth = currentMonth + 1
        var profile = ensureProfileExists()
        profile = profile.copy(currentMonth = nextMonth)
        userProfileDao.saveUserProfile(profile)

        // Seed next month items
        ensureGroceryItemsLoaded(nextMonth)

        return nextMonth
    }

    fun getTodayWaterLogs(dateString: String): Flow<List<WaterLogEntity>> {
        return waterLogDao.getTodayLogs(dateString)
    }

    suspend fun addWaterLog(dateString: String, amountMl: Int) {
        waterLogDao.insertWaterLog(
            WaterLogEntity(
                dateString = dateString,
                amountMl = amountMl,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteWaterLog(log: WaterLogEntity) {
        waterLogDao.deleteWaterLog(log)
    }

    suspend fun clearWaterLogs(dateString: String) {
        waterLogDao.clearWaterLogsForDate(dateString)
    }

    suspend fun getPreviousDayWaterSummary(todayDate: String): Pair<String, Int>? {
        val previousLogs = waterLogDao.getPreviousWaterLogs(todayDate)
        if (previousLogs.isEmpty()) return null
        val lastDate = previousLogs.first().dateString
        val totalMl = previousLogs.filter { it.dateString == lastDate }.sumOf { it.amountMl }
        return if (totalMl > 0) Pair(lastDate, totalMl) else null
    }
}
