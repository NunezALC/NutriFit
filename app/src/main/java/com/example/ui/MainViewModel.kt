package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.GroceryHistoryEntity
import com.example.data.local.GroceryItemEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WaterLogEntity
import com.example.data.model.DefaultData
import com.example.data.model.MealItem
import com.example.data.model.MealType
import com.example.data.repository.AppRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class YesterdayWaterSummary(
    val rawDateString: String,
    val formattedDate: String,
    val totalMl: Int,
    val goalMl: Int
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    val isSplashScreenVisible = MutableStateFlow(true)
    val showSavedIndicator = MutableStateFlow(false)
    val yesterdayWaterSummary = MutableStateFlow<YesterdayWaterSummary?>(null)
    private var saveIndicatorJob: Job? = null

    val todayDateString: String
        get() {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }

    val userProfile = MutableStateFlow(UserProfileEntity())
    val groceryItems = MutableStateFlow<List<GroceryItemEntity>>(emptyList())
    val groceryHistory = MutableStateFlow<List<GroceryHistoryEntity>>(emptyList())
    val todayWaterLogs = MutableStateFlow<List<WaterLogEntity>>(emptyList())

    // Meal Plan State
    val allMealItems = DefaultData.generate30DaysMealPlan()
    val searchQuery = MutableStateFlow("")
    val selectedWeek = MutableStateFlow(0) // 0 = Todas, 1..4
    val selectedMealType = MutableStateFlow<MealType?>(null) // null = Todos
    val selectedWorkLunchboxOnly = MutableStateFlow(false)

    val filteredMealItems: StateFlow<List<MealItem>> = combine(
        searchQuery,
        selectedWeek,
        selectedMealType,
        selectedWorkLunchboxOnly
    ) { query, week, type, lunchboxOnly ->
        allMealItems.filter { item ->
            val matchesQuery = query.isBlank() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.ingredients.any { it.contains(query, ignoreCase = true) } ||
                    (item.marinadeName != null && item.marinadeName.contains(query, ignoreCase = true))

            val matchesWeek = week == 0 || item.weekNumber == week
            val matchesType = type == null || item.mealType == type
            val matchesLunchbox = !lunchboxOnly || item.isWorkLunchbox

            matchesQuery && matchesWeek && matchesType && matchesLunchbox
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allMealItems)

    init {
        val db = AppDatabase.getDatabase(application)
        repository = AppRepository(db)

        viewModelScope.launch {
            repository.ensureProfileExists()
            repository.userProfile.filterNotNull().collect { profile ->
                userProfile.value = profile
                repository.ensureGroceryItemsLoaded(profile.currentMonth)
            }
        }

        viewModelScope.launch {
            userProfile.flatMapLatest { profile ->
                repository.getGroceryItems(profile.currentMonth)
            }.collect { items ->
                groceryItems.value = items
            }
        }

        viewModelScope.launch {
            repository.groceryHistory.collect { history ->
                groceryHistory.value = history
            }
        }

        viewModelScope.launch {
            repository.getTodayWaterLogs(todayDateString).collect { logs ->
                todayWaterLogs.value = logs
            }
        }

        // Check for previous day water consumption log summary
        viewModelScope.launch {
            userProfile.collect { profile ->
                if (profile.lastWaterSummaryShownDate != todayDateString) {
                    val summary = repository.getPreviousDayWaterSummary(todayDateString)
                    if (summary != null) {
                        val (dateStr, totalMl) = summary
                        val formattedDate = try {
                            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            val parsed = inputFormat.parse(dateStr)
                            if (parsed != null) outputFormat.format(parsed) else dateStr
                        } catch (e: Exception) {
                            dateStr
                        }
                        yesterdayWaterSummary.value = YesterdayWaterSummary(
                            rawDateString = dateStr,
                            formattedDate = formattedDate,
                            totalMl = totalMl,
                            goalMl = profile.waterGoalMl
                        )
                    }
                }
            }
        }

        // Hide splash screen after 2.8 seconds
        viewModelScope.launch {
            delay(2800)
            isSplashScreenVisible.value = false
        }
    }

    fun dismissYesterdayWaterSummary() {
        val currentSummary = yesterdayWaterSummary.value
        yesterdayWaterSummary.value = null
        if (currentSummary != null) {
            val updated = userProfile.value.copy(lastWaterSummaryShownDate = todayDateString)
            userProfile.value = updated
            viewModelScope.launch {
                repository.saveProfile(updated)
            }
        }
    }

    fun triggerSaveNotification() {
        saveIndicatorJob?.cancel()
        saveIndicatorJob = viewModelScope.launch {
            showSavedIndicator.value = true
            delay(2000)
            showSavedIndicator.value = false
        }
    }

    fun emergencySave() {
        viewModelScope.launch {
            repository.saveProfile(userProfile.value)
            triggerSaveNotification()
        }
    }

    fun toggleDarkMode() {
        val updated = userProfile.value.copy(isDarkMode = !userProfile.value.isDarkMode)
        userProfile.value = updated
        viewModelScope.launch {
            repository.saveProfile(updated)
            triggerSaveNotification()
        }
    }

    fun calculateNutrition(
        name: String,
        weightKg: Double,
        heightCm: Double,
        customCalorieGoal: Int? = null,
        currentProfile: UserProfileEntity = userProfile.value
    ): UserProfileEntity {
        val water = (weightKg * 35.0).toInt().coerceIn(1500, 5000)
        val cal = customCalorieGoal ?: (weightKg * 30.0).toInt().coerceIn(1200, 4500)
        val protein = (weightKg * 1.8).toInt().coerceIn(50, 300)
        val fat = (weightKg * 0.9).toInt().coerceIn(30, 150)
        val carb = ((cal - (protein * 4 + fat * 9)) / 4).coerceAtLeast(50)

        return currentProfile.copy(
            name = name.trim(),
            weightKg = weightKg,
            heightCm = heightCm,
            calorieGoal = cal,
            proteinGoal = protein,
            fatGoal = fat,
            carbGoal = carb,
            waterGoalMl = water,
            isOnboarded = true
        )
    }

    fun saveOnboardingProfile(name: String, weight: Double, height: Double) {
        val updated = calculateNutrition(name, weight, height)
        userProfile.value = updated
        viewModelScope.launch {
            repository.saveProfile(updated)
            triggerSaveNotification()
        }
    }

    fun updateProfile(name: String, weight: Double, height: Double, calorieGoal: Int) {
        val updated = calculateNutrition(name, weight, height, customCalorieGoal = calorieGoal)
        userProfile.value = updated
        viewModelScope.launch {
            repository.saveProfile(updated)
            triggerSaveNotification()
        }
    }

    fun toggleGroceryItem(item: GroceryItemEntity) {
        viewModelScope.launch {
            repository.toggleGroceryCart(item)
            triggerSaveNotification()
        }
    }

    fun updateGroceryPrice(item: GroceryItemEntity, newPrice: Double) {
        if (item.price == newPrice) return
        viewModelScope.launch {
            repository.updateGroceryPrice(item, newPrice)
        }
    }

    fun addGroceryItem(category: String, name: String, price: Double) {
        viewModelScope.launch {
            repository.addCustomGroceryItem(userProfile.value.currentMonth, category, name, price)
            triggerSaveNotification()
        }
    }

    fun deleteGroceryItem(item: GroceryItemEntity) {
        viewModelScope.launch {
            repository.deleteGroceryItem(item)
            triggerSaveNotification()
        }
    }

    fun completeGroceryMonth(totalItems: Int, totalSpent: Double) {
        viewModelScope.launch {
            repository.completeGroceryMonth(userProfile.value.currentMonth, totalItems, totalSpent)
            triggerSaveNotification()
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWaterLog(todayDateString, amountMl)
            triggerSaveNotification()
        }
    }

    fun deleteWaterLog(log: WaterLogEntity) {
        viewModelScope.launch {
            repository.deleteWaterLog(log)
            triggerSaveNotification()
        }
    }

    fun toggleWaterReminder(enabled: Boolean) {
        val updated = userProfile.value.copy(waterReminderEnabled = enabled)
        userProfile.value = updated
        viewModelScope.launch {
            repository.saveProfile(updated)
            triggerSaveNotification()
        }
    }

    // Calculations
    val totalWaterTodayMl: Int
        get() = todayWaterLogs.value.sumOf { it.amountMl }

    val calculatedImc: Double
        get() {
            val h = userProfile.value.heightCm / 100.0
            return if (h > 0) userProfile.value.weightKg / (h * h) else 0.0
        }

    val imcCategory: String
        get() {
            val imc = calculatedImc
            return when {
                imc < 18.5 -> "Abaixo do peso"
                imc < 25.0 -> "Peso normal"
                imc < 30.0 -> "Sobrepeso"
                imc < 35.0 -> "Obesidade Grau I"
                imc < 40.0 -> "Obesidade Grau II"
                else -> "Obesidade Grau III"
            }
        }
}
