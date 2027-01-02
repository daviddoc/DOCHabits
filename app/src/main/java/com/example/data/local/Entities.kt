package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val CATEGORY_EXERCISE = "Ejercicio"
const val CATEGORY_PERSONAL = "Personal"

@Entity(
    tableName = "habit_categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class HabitCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isSystemExercise: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercise_habits")
data class ExerciseHabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryName: String = CATEGORY_EXERCISE,
    val bodyZone: String = "GENERAL",
    val sermefUrl: String = "",
    val notes: String = "",
    val scheduledDaysMask: Int = 127,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val archivedAtMillis: Long? = null,
    val imagePath: String = ""
)

@Entity(
    tableName = "session_logs",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseHabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId"]),
        Index(value = ["dateKey"]),
        Index(value = ["habitId", "dateKey"], unique = true)
    ]
)
data class SessionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateKey: String,
    val completedAtMillis: Long = System.currentTimeMillis(),
    val comment: String = "",
    val effortLevel: Int = 2,
    val xpEarned: Int = 25,
    val isDoubleEffort: Boolean = false,
    val characterKey: String = ""
)

@Entity(tableName = "unlocked_achievements")
data class UnlockedAchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievement_rules")
data class AchievementRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val metricType: String,
    val targetValue: Int,
    val isEnabled: Boolean = true,
    val isUnlocked: Boolean = false,
    val unlockedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
