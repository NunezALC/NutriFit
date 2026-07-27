package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfileDirect(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfileEntity)
}

@Dao
interface GroceryDao {
    @Query("SELECT * FROM grocery_items WHERE monthIndex = :month ORDER BY id ASC")
    fun getGroceryItems(month: Int): Flow<List<GroceryItemEntity>>

    @Query("SELECT * FROM grocery_items WHERE monthIndex = :month ORDER BY id ASC")
    suspend fun getGroceryItemsDirect(month: Int): List<GroceryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<GroceryItemEntity>)

    @Update
    suspend fun updateItem(item: GroceryItemEntity)

    @Delete
    suspend fun deleteItem(item: GroceryItemEntity)

    @Query("DELETE FROM grocery_items WHERE monthIndex = :month")
    suspend fun deleteMonthItems(month: Int)
}

@Dao
interface GroceryHistoryDao {
    @Query("SELECT * FROM grocery_history ORDER BY id DESC")
    fun getAllHistory(): Flow<List<GroceryHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: GroceryHistoryEntity)
}

@Dao
interface WaterLogDao {
    @Query("SELECT * FROM water_logs WHERE dateString = :date ORDER BY timestamp DESC")
    fun getTodayLogs(date: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs WHERE dateString = :date ORDER BY timestamp DESC")
    suspend fun getTodayLogsDirect(date: String): List<WaterLogEntity>

    @Query("SELECT * FROM water_logs WHERE dateString != :today ORDER BY dateString DESC")
    suspend fun getPreviousWaterLogs(today: String): List<WaterLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity)

    @Delete
    suspend fun deleteWaterLog(log: WaterLogEntity)

    @Query("DELETE FROM water_logs WHERE dateString = :date")
    suspend fun clearWaterLogsForDate(date: String)
}
