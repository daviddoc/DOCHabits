package com.example.data.repository

import com.example.data.local.AchievementRuleDao
import com.example.data.local.AchievementRuleEntity
import com.example.data.local.CATEGORY_EXERCISE
import com.example.data.local.CATEGORY_PERSONAL
import com.example.data.local.CategoryDao
import com.example.data.local.DateUtils
import com.example.data.local.ExerciseHabitEntity
import com.example.data.local.HabitCategoryEntity
import com.example.data.local.HabitDao
import com.example.data.local.SessionLogDao
import com.example.data.local.SessionLogEntity
import com.example.data.model.AchievementMetricType
import com.example.data.model.BodyZone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

data class SessionSaveResult(
    val xpEarned: Int,
    val isDoubleEffort: Boolean,
    val newlyUnlockedAchievements: List<AchievementRuleEntity>,
    val leveledUpTo: Int?
)

class HabitRepository(
    private val categoryDao: CategoryDao,
    private val habitDao: HabitDao,
    private val sessionLogDao: SessionLogDao,
    private val achievementRuleDao: AchievementRuleDao
) {
    val categories: Flow<List<HabitCategoryEntity>> = categoryDao.observeCategories()
    val activeHabits: Flow<List<ExerciseHabitEntity>> = habitDao.observeActiveHabits()
    val allHabits: Flow<List<ExerciseHabitEntity>> = habitDao.observeAllHabits()
    val allLogs: Flow<List<SessionLogEntity>> = sessionLogDao.observeAllLogs()
    val achievementRules: Flow<List<AchievementRuleEntity>> = achievementRuleDao.observeRules()

    suspend fun ensureDefaultCategories() {
        val defaults = listOf(
            HabitCategoryEntity(name = CATEGORY_EXERCISE, isSystemExercise = true),
            HabitCategoryEntity(name = "Estudio", isSystemExercise = false),
            HabitCategoryEntity(name = "Trabajo", isSystemExercise = false),
            HabitCategoryEntity(name = "Salud", isSystemExercise = false),
            HabitCategoryEntity(name = CATEGORY_PERSONAL, isSystemExercise = false)
        )
        val existing = categoryDao.observeCategories().first()
        if (existing.isEmpty()) {
            defaults.forEach { categoryDao.insertCategory(it) }
        } else if (existing.none { it.name.equals(CATEGORY_EXERCISE, ignoreCase = true) }) {
            categoryDao.insertCategory(HabitCategoryEntity(name = CATEGORY_EXERCISE, isSystemExercise = true))
        }
    }

    suspend fun ensureDefaultAchievementRules() {
        if (achievementRuleDao.countRules() > 0) return
        val defaults = listOf(
            AchievementRuleEntity(
                title = "Primer impulso",
                description = "Completa tu primera sesión de cualquier hábito",
                metricType = AchievementMetricType.TOTAL_SESSIONS.name,
                targetValue = 1
            ),
            AchievementRuleEntity(
                title = "Racha de 3 días",
                description = "Mantén 3 días seguidos cumpliendo hábitos",
                metricType = AchievementMetricType.STREAK_DAYS.name,
                targetValue = 3
            ),
            AchievementRuleEntity(
                title = "Semana imparable",
                description = "Alcanza 7 días consecutivos de constancia",
                metricType = AchievementMetricType.STREAK_DAYS.name,
                targetValue = 7
            ),
            AchievementRuleEntity(
                title = "Hábito forjado (21 días)",
                description = "Encadena 21 días seguidos sin romper la racha",
                metricType = AchievementMetricType.STREAK_DAYS.name,
                targetValue = 21
            ),
            AchievementRuleEntity(
                title = "Doble esfuerzo ×2",
                description = "Marca tu primera sesión de doble esfuerzo (doble tiempo o doble sesión)",
                metricType = AchievementMetricType.DOUBLE_EFFORT_COUNT.name,
                targetValue = 1
            ),
            AchievementRuleEntity(
                title = "Modo superación",
                description = "Acumula 5 sesiones con boost de doble esfuerzo (×2)",
                metricType = AchievementMetricType.DOUBLE_EFFORT_COUNT.name,
                targetValue = 5
            ),
            AchievementRuleEntity(
                title = "Diario de constancia",
                description = "Añade comentarios o notas en 5 sesiones",
                metricType = AchievementMetricType.COMMENTED_SESSIONS.name,
                targetValue = 5
            ),
            AchievementRuleEntity(
                title = "Maestría de Universo",
                description = "Lleva todos los personajes de un mismo tema al nivel máximo (Nv. 7)",
                metricType = AchievementMetricType.THEME_ALL_MAX_LEVEL.name,
                targetValue = 1
            )
        )
        defaults.forEach { achievementRuleDao.insertRule(it) }
    }

    suspend fun addAchievementRule(
        title: String,
        description: String,
        metricType: AchievementMetricType,
        targetValue: Int,
        activeCharacterKey: String
    ): List<AchievementRuleEntity> {
        val cleanTitle = title.trim().ifEmpty { metricType.label }
        val cleanTarget = targetValue.coerceAtLeast(1)
        val cleanDesc = description.trim().ifEmpty { metricType.defaultRequirementText(cleanTarget) }
        achievementRuleDao.insertRule(
            AchievementRuleEntity(
                title = cleanTitle,
                description = cleanDesc,
                metricType = metricType.name,
                targetValue = cleanTarget,
                isEnabled = true
            )
        )
        return syncAchievementRules(activeCharacterKey)
    }

    suspend fun updateAchievementRule(
        rule: AchievementRuleEntity,
        activeCharacterKey: String
    ): List<AchievementRuleEntity> {
        val metric = AchievementMetricType.fromKey(rule.metricType)
        val cleanTarget = rule.targetValue.coerceAtLeast(1)
        val cleanTitle = rule.title.trim().ifEmpty { metric.label }
        val cleanDesc = rule.description.trim().ifEmpty { metric.defaultRequirementText(cleanTarget) }
        achievementRuleDao.updateRule(
            rule.copy(
                title = cleanTitle,
                description = cleanDesc,
                targetValue = cleanTarget
            )
        )
        return syncAchievementRules(activeCharacterKey)
    }

    suspend fun toggleAchievementRuleEnabled(rule: AchievementRuleEntity) {
        achievementRuleDao.updateRule(rule.copy(isEnabled = !rule.isEnabled))
    }

    suspend fun deleteAchievementRule(ruleId: Long) {
        achievementRuleDao.deleteRuleById(ruleId)
    }

    suspend fun addCategory(rawName: String): String? {
        val clean = rawName.trim().replace(Regex("\\s+"), " ").take(28)
        if (clean.isBlank()) return null
        val existing = categoryDao.observeCategories().first()
        if (existing.any { it.name.equals(clean, ignoreCase = true) }) {
            return null
        }
        val inserted = categoryDao.insertCategory(
            HabitCategoryEntity(name = clean, isSystemExercise = false)
        )
        return if (inserted != -1L) clean else null
    }

    suspend fun deleteCategory(category: HabitCategoryEntity): Boolean {
        if (category.isSystemExercise) return false
        categoryDao.insertCategory(HabitCategoryEntity(name = CATEGORY_PERSONAL, isSystemExercise = false))
        habitDao.reassignCategory(oldCategory = category.name, newCategory = CATEGORY_PERSONAL)
        categoryDao.deleteCustomCategoryById(category.id)
        return true
    }

    suspend fun addHabit(
        title: String,
        categoryName: String,
        bodyZone: BodyZone,
        sermefUrl: String,
        notes: String,
        scheduledDaysMask: Int,
        imagePath: String = ""
    ) {
        val cleanTitle = title.trim().ifEmpty { "Nuevo hábito" }
        val cleanUrl = sermefUrl.trim()
        val isSermef = cleanUrl.contains("sermef.es", ignoreCase = true)
        val effectiveCategory = if (isSermef) CATEGORY_EXERCISE else categoryName.trim().ifBlank { CATEGORY_PERSONAL }
        val cleanDays = if (scheduledDaysMask == 0) 127 else scheduledDaysMask

        categoryDao.insertCategory(
            HabitCategoryEntity(
                name = effectiveCategory,
                isSystemExercise = effectiveCategory.equals(CATEGORY_EXERCISE, ignoreCase = true)
            )
        )

        habitDao.insertHabit(
            ExerciseHabitEntity(
                title = cleanTitle,
                categoryName = effectiveCategory,
                bodyZone = if (effectiveCategory.equals(CATEGORY_EXERCISE, ignoreCase = true)) bodyZone.name else BodyZone.GENERAL.name,
                sermefUrl = cleanUrl,
                notes = notes.trim(),
                scheduledDaysMask = cleanDays,
                imagePath = imagePath.trim()
            )
        )
    }

    suspend fun updateHabit(habit: ExerciseHabitEntity) {
        val cleanUrl = habit.sermefUrl.trim()
        val isSermef = cleanUrl.contains("sermef.es", ignoreCase = true)
        val effectiveCategory = if (isSermef) CATEGORY_EXERCISE else habit.categoryName.trim().ifBlank { CATEGORY_PERSONAL }
        val cleanDays = if (habit.scheduledDaysMask == 0) 127 else habit.scheduledDaysMask
        habitDao.updateHabit(
            habit.copy(
                title = habit.title.trim().ifEmpty { habit.title },
                categoryName = effectiveCategory,
                sermefUrl = cleanUrl,
                notes = habit.notes.trim(),
                scheduledDaysMask = cleanDays
            )
        )
    }

    suspend fun archiveHabit(habitId: Long) {
        habitDao.archiveHabitById(habitId, System.currentTimeMillis())
    }

    suspend fun restoreHabit(habitId: Long) {
        habitDao.restoreHabitById(habitId)
    }

    suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteHabitById(habitId)
    }

    suspend fun resetHabitHistory(habitId: Long) {
        sessionLogDao.deleteLogsForHabit(habitId)
    }

    suspend fun resetCharacterHistory(characterKey: String, clearLegacyFallback: Boolean) {
        sessionLogDao.deleteLogsForCharacter(characterKey)
        if (clearLegacyFallback) {
            sessionLogDao.deleteLegacyEmptyCharacterLogs()
        }
    }

    suspend fun resetAllProgress() {
        sessionLogDao.deleteAllLogs()
        achievementRuleDao.resetAllUnlocked()
    }

    suspend fun resetEverything() {
        sessionLogDao.deleteAllLogs()
        habitDao.deleteAllHabits()
        categoryDao.deleteAllCustomCategories()
        achievementRuleDao.deleteAllRules()
        ensureDefaultCategories()
        ensureDefaultAchievementRules()
    }

    suspend fun saveSession(
        habitId: Long,
        dateKey: String = DateUtils.todayKey(),
        comment: String,
        effortLevel: Int,
        isDoubleEffort: Boolean,
        activeCharacterKey: String,
        baseSessionXp: Int = GamificationEngine.BASE_SESSION_XP,
        isTimeMode: Boolean = false
    ): SessionSaveResult {
        val habitsBefore = habitDao.observeAllHabits().first()
        val logsBefore = sessionLogDao.observeAllLogs().first()
        val levelBefore = GamificationEngine.computeHeroProgress(habitsBefore, logsBefore, activeCharacterKey).level

        val existing = sessionLogDao.getLogForHabitOnDate(habitId, dateKey)
        val assignedCharacterKey = existing?.characterKey?.ifBlank { activeCharacterKey } ?: activeCharacterKey
        val xp = GamificationEngine.calculateSessionXp(
            comment = comment,
            effortLevel = effortLevel,
            isDoubleEffort = isDoubleEffort,
            baseSessionXp = baseSessionXp,
            isTimeMode = isTimeMode
        )
        val entity = SessionLogEntity(
            id = existing?.id ?: 0,
            habitId = habitId,
            dateKey = dateKey,
            completedAtMillis = System.currentTimeMillis(),
            comment = comment.trim(),
            effortLevel = effortLevel.coerceIn(1, 3),
            xpEarned = xp,
            isDoubleEffort = isDoubleEffort,
            characterKey = assignedCharacterKey
        )
        sessionLogDao.upsertLog(entity)

        val habitsAfter = habitDao.observeAllHabits().first()
        val logsAfter = sessionLogDao.observeAllLogs().first()
        val levelAfter = GamificationEngine.computeHeroProgress(habitsAfter, logsAfter, activeCharacterKey).level
        val newlyUnlocked = syncAchievementRules(activeCharacterKey)

        return SessionSaveResult(
            xpEarned = xp,
            isDoubleEffort = isDoubleEffort,
            newlyUnlockedAchievements = newlyUnlocked,
            leveledUpTo = if (levelAfter > levelBefore) levelAfter else null
        )
    }

    /**
     * Quick one-tap toggle for Double Effort (×2 XP):
     * - If the habit isn't logged today yet, logs it immediately with double effort active!
     * - If already logged today, toggles isDoubleEffort on/off and recalculates XP.
     */
    suspend fun toggleDoubleEffortToday(
        habitId: Long,
        activeCharacterKey: String,
        baseSessionXp: Int = GamificationEngine.BASE_SESSION_XP,
        isTimeMode: Boolean = false,
        dateKey: String = DateUtils.todayKey()
    ): SessionSaveResult {
        val existing = sessionLogDao.getLogForHabitOnDate(habitId, dateKey)
        val nextDouble = !(existing?.isDoubleEffort ?: false)
        return saveSession(
            habitId = habitId,
            dateKey = dateKey,
            comment = existing?.comment ?: "",
            effortLevel = existing?.effortLevel ?: 2,
            isDoubleEffort = nextDouble,
            activeCharacterKey = activeCharacterKey,
            baseSessionXp = baseSessionXp,
            isTimeMode = isTimeMode
        )
    }

    suspend fun removeSession(habitId: Long, dateKey: String = DateUtils.todayKey()) {
        sessionLogDao.deleteLogForHabitOnDate(habitId, dateKey)
    }

    private suspend fun syncAchievementRules(activeCharacterKey: String): List<AchievementRuleEntity> {
        val habits = habitDao.observeAllHabits().first()
        val logs = sessionLogDao.observeAllLogs().first()
        val rules = achievementRuleDao.getAllRules()
        val progress = GamificationEngine.computeHeroProgress(habits, logs, activeCharacterKey)

        val newlyUnlocked = mutableListOf<AchievementRuleEntity>()
        val now = System.currentTimeMillis()
        for (rule in rules) {
            if (!rule.isEnabled || rule.isUnlocked) continue
            val metric = AchievementMetricType.fromKey(rule.metricType)
            val current = GamificationEngine.metricValueFor(metric, progress)
            if (current >= rule.targetValue.coerceAtLeast(1)) {
                achievementRuleDao.markUnlocked(rule.id, now)
                newlyUnlocked += rule.copy(isUnlocked = true, unlockedAtMillis = now)
            }
        }
        return newlyUnlocked
    }
}
