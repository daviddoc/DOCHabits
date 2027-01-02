package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM habit_categories ORDER BY isSystemExercise DESC, name COLLATE NOCASE ASC")
    fun observeCategories(): Flow<List<HabitCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: HabitCategoryEntity): Long

    @Query("DELETE FROM habit_categories WHERE id = :categoryId AND isSystemExercise = 0")
    suspend fun deleteCustomCategoryById(categoryId: Long)

    @Query("DELETE FROM habit_categories WHERE isSystemExercise = 0")
    suspend fun deleteAllCustomCategories()

    @Query("SELECT COUNT(*) FROM habit_categories")
    suspend fun countCategories(): Int
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM exercise_habits WHERE isArchived = 0 ORDER BY createdAtMillis DESC")
    fun observeActiveHabits(): Flow<List<ExerciseHabitEntity>>

    @Query("SELECT * FROM exercise_habits ORDER BY createdAtMillis DESC")
    fun observeAllHabits(): Flow<List<ExerciseHabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: ExerciseHabitEntity): Long

    @Update
    suspend fun updateHabit(habit: ExerciseHabitEntity)

    @Delete
    suspend fun deleteHabit(habit: ExerciseHabitEntity)

    @Query("DELETE FROM exercise_habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: Long)

    @Query("UPDATE exercise_habits SET isArchived = 1, archivedAtMillis = :archivedAtMillis WHERE id = :habitId")
    suspend fun archiveHabitById(habitId: Long, archivedAtMillis: Long)

    @Query("UPDATE exercise_habits SET isArchived = 0, archivedAtMillis = NULL WHERE id = :habitId")
    suspend fun restoreHabitById(habitId: Long)

    @Query("UPDATE exercise_habits SET categoryName = :newCategory WHERE categoryName = :oldCategory")
    suspend fun reassignCategory(oldCategory: String, newCategory: String)

    @Query("DELETE FROM exercise_habits")
    suspend fun deleteAllHabits()
}

@Dao
interface SessionLogDao {
    @Query("SELECT * FROM session_logs ORDER BY dateKey DESC, completedAtMillis DESC")
    fun observeAllLogs(): Flow<List<SessionLogEntity>>

    @Query("SELECT * FROM session_logs WHERE dateKey = :dateKey ORDER BY completedAtMillis DESC")
    fun observeLogsForDate(dateKey: String): Flow<List<SessionLogEntity>>

    @Query("SELECT * FROM session_logs WHERE habitId = :habitId ORDER BY dateKey DESC LIMIT 20")
    fun observeLogsForHabit(habitId: Long): Flow<List<SessionLogEntity>>

    @Query("SELECT * FROM session_logs WHERE habitId = :habitId AND dateKey = :dateKey LIMIT 1")
    suspend fun getLogForHabitOnDate(habitId: Long, dateKey: String): SessionLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: SessionLogEntity): Long

    @Query("DELETE FROM session_logs WHERE habitId = :habitId AND dateKey = :dateKey")
    suspend fun deleteLogForHabitOnDate(habitId: Long, dateKey: String)

    @Query("DELETE FROM session_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: Long)

    @Query("DELETE FROM session_logs WHERE characterKey = :characterKey")
    suspend fun deleteLogsForCharacter(characterKey: String)

    @Query("DELETE FROM session_logs WHERE characterKey = ''")
    suspend fun deleteLegacyEmptyCharacterLogs()

    @Query("DELETE FROM session_logs")
    suspend fun deleteAllLogs()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM unlocked_achievements ORDER BY unlockedAtMillis DESC")
    fun observeUnlocked(): Flow<List<UnlockedAchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlock(entity: UnlockedAchievementEntity): Long
}

@Dao
interface AchievementRuleDao {
    @Query("SELECT * FROM achievement_rules ORDER BY isEnabled DESC, id ASC")
    fun observeRules(): Flow<List<AchievementRuleEntity>>

    @Query("SELECT * FROM achievement_rules ORDER BY id ASC")
    suspend fun getAllRules(): List<AchievementRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: AchievementRuleEntity): Long

    @Update
    suspend fun updateRule(rule: AchievementRuleEntity)

    @Query("DELETE FROM achievement_rules WHERE id = :ruleId")
    suspend fun deleteRuleById(ruleId: Long)

    @Query("UPDATE achievement_rules SET isUnlocked = 1, unlockedAtMillis = :unlockedAt WHERE id = :ruleId")
    suspend fun markUnlocked(ruleId: Long, unlockedAt: Long)

    @Query("UPDATE achievement_rules SET isUnlocked = 0, unlockedAtMillis = NULL")
    suspend fun resetAllUnlocked()

    @Query("DELETE FROM achievement_rules")
    suspend fun deleteAllRules()

    @Query("SELECT COUNT(*) FROM achievement_rules")
    suspend fun countRules(): Int
}
