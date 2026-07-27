package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val weightKg: Double = 70.0,
    val heightCm: Double = 170.0,
    val calorieGoal: Int = 2100,
    val proteinGoal: Int = 126,
    val carbGoal: Int = 236,
    val fatGoal: Int = 63,
    val isDarkMode: Boolean = true,
    val waterGoalMl: Int = 2450,
    val waterReminderEnabled: Boolean = false,
    val currentMonth: Int = 1,
    val lastWaterSummaryShownDate: String = "",
    val isOnboarded: Boolean = false
)

@Entity(tableName = "grocery_items")
data class GroceryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val monthIndex: Int = 1,
    val category: String, // "Hortifruti & Prod. Frescos", "Mercearia & Grãos", "Carnes & Proteínas", "Temperos & Laticínios", "Frios e Congelados"
    val name: String,
    val quantity: String,
    val price: Double = 0.0,
    val isInCart: Boolean = false
)

@Entity(tableName = "grocery_history")
data class GroceryHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val monthName: String,
    val completedDate: String,
    val totalItems: Int,
    val totalSpent: Double
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // YYYY-MM-DD
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)
