package com.example.data.repository

import com.example.data.local.AchievementRuleEntity
import com.example.data.local.DateUtils
import com.example.data.local.ExerciseHabitEntity
import com.example.data.local.SessionLogEntity
import com.example.data.model.AchievementMetricType
import com.example.data.model.CharacterProgress
import com.example.data.model.DailyActivityCell
import com.example.data.model.EvaluatedAchievement
import com.example.data.model.HeroProgress
import com.example.data.model.UniverseTheme
import com.example.data.model.WeeklyEffortPoint

object GamificationEngine {

    const val BASE_SESSION_XP = 25
    const val COMMENT_BONUS_XP = 10
    const val EFFORT_INTENSE_BONUS_XP = 5
    const val DOUBLE_EFFORT_MULTIPLIER = 2

    fun calculateSessionXp(
        comment: String,
        effortLevel: Int,
        isDoubleEffort: Boolean = false
    ): Int {
        var xp = BASE_SESSION_XP
        if (comment.trim().length >= 3) xp += COMMENT_BONUS_XP
        if (effortLevel >= 3) xp += EFFORT_INTENSE_BONUS_XP
        return if (isDoubleEffort) xp * DOUBLE_EFFORT_MULTIPLIER else xp
    }

    /** Progressive XP curve: level 1->2 needs 100 XP, +40 XP per additional level. */
    fun xpRequiredForLevel(level: Int): Int = 100 + (level - 1).coerceAtLeast(0) * 40

    fun computeLevelInfo(totalXp: Int): Triple<Int, Int, Int> {
        var remaining = totalXp.coerceAtLeast(0)
        var level = 1
        while (true) {
            val needed = xpRequiredForLevel(level)
            if (remaining >= needed) {
                remaining -= needed
                level++
            } else {
                return Triple(level, remaining, needed)
            }
        }
    }

    fun computeStreaks(logs: List<SessionLogEntity>): Pair<Int, Int> {
        val activeDates = logs.map { it.dateKey }.toSet()
        if (activeDates.isEmpty()) return 0 to 0

        val today = DateUtils.todayKey()
        val yesterday = DateUtils.offsetDaysFromToday(-1)
        var currentStreak = 0
        var offset = when {
            activeDates.contains(today) -> 0
            activeDates.contains(yesterday) -> -1
            else -> Int.MIN_VALUE
        }
        if (offset != Int.MIN_VALUE) {
            while (activeDates.contains(DateUtils.offsetDaysFromToday(offset))) {
                currentStreak++
                offset--
            }
        }

        val sortedDates = activeDates.sorted()
        var bestStreak = 1
        var run = 1
        for (i in 1 until sortedDates.size) {
            val prev = DateUtils.parseDateKey(sortedDates[i - 1])
            val curr = DateUtils.parseDateKey(sortedDates[i])
            val diffDays = ((curr.timeInMillis - prev.timeInMillis) / (24L * 60L * 60L * 1000L)).toInt()
            if (diffDays == 1) {
                run++
                if (run > bestStreak) bestStreak = run
            } else if (diffDays > 1) {
                run = 1
            }
        }
        if (currentStreak > bestStreak) bestStreak = currentStreak
        return currentStreak to bestStreak
    }

    fun computeCharacterProgressMap(
        logs: List<SessionLogEntity>,
        legacyFallbackCharacterKey: String
    ): Map<String, CharacterProgress> {
        val xpByKey = mutableMapOf<String, Int>()
        for (log in logs) {
            val key = log.characterKey.ifBlank { legacyFallbackCharacterKey }
            xpByKey[key] = (xpByKey[key] ?: 0) + log.xpEarned
        }

        val result = mutableMapOf<String, CharacterProgress>()
        for (universe in UniverseTheme.entries) {
            for (character in universe.characters) {
                val key = character.storageKey
                val xp = xpByKey[key] ?: 0
                val (lvl, inLvl, forNext) = computeLevelInfo(xp)
                result[key] = CharacterProgress(
                    characterKey = key,
                    totalXp = xp,
                    level = lvl,
                    xpInCurrentLevel = inLvl,
                    xpForNextLevel = forNext
                )
            }
        }
        return result
    }

    fun computeHeroProgress(
        habits: List<ExerciseHabitEntity>,
        logs: List<SessionLogEntity>,
        activeCharacterKey: String
    ): HeroProgress {
        val charMap = computeCharacterProgressMap(logs, activeCharacterKey)
        val activeChar = charMap[activeCharacterKey] ?: CharacterProgress(activeCharacterKey)
        val globalTotalXp = logs.sumOf { it.xpEarned }
        val (currentStreak, bestStreak) = computeStreaks(logs)

        // 30-day adherence over scheduled habits
        val logsByDate = logs.groupBy { it.dateKey }
        var totalScheduled = 0
        var totalCompleted = 0
        if (habits.isNotEmpty()) {
            for (d in -29..0) {
                val key = DateUtils.offsetDaysFromToday(d)
                val dayMillisEnd = DateUtils.parseDateKey(key).timeInMillis + 12L * 60L * 60L * 1000L
                val scheduledForDay = habits.count { habit ->
                    !habit.isArchived &&
                        habit.createdAtMillis <= dayMillisEnd &&
                        DateUtils.isHabitScheduledOn(habit.scheduledDaysMask, key)
                }
                if (scheduledForDay > 0) {
                    totalScheduled += scheduledForDay
                    val doneOnDay = logsByDate[key]?.map { it.habitId }?.distinct()?.size ?: 0
                    totalCompleted += doneOnDay.coerceAtMost(scheduledForDay)
                }
            }
        }
        val adherence = if (totalScheduled == 0) {
            if (logs.isNotEmpty()) 100 else 0
        } else {
            ((totalCompleted * 100f) / totalScheduled).toInt().coerceIn(0, 100)
        }

        val totalComments = logs.count { it.comment.isNotBlank() }
        val doubleEffortCount = logs.count { it.isDoubleEffort }
        val maxedCharactersTotal = charMap.values.count { it.isMaxLevel }
        val completedUniverses = UniverseTheme.entries.filter { theme ->
            theme.characters.isNotEmpty() && theme.characters.all { ch ->
                charMap[ch.storageKey]?.isMaxLevel == true
            }
        }.toSet()

        return HeroProgress(
            totalXp = activeChar.totalXp,
            globalTotalXp = globalTotalXp,
            level = activeChar.level,
            xpInCurrentLevel = activeChar.xpInCurrentLevel,
            xpForNextLevel = activeChar.xpForNextLevel,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            adherence30dPercent = adherence,
            totalSessions = logs.size,
            doubleEffortSessions = doubleEffortCount,
            totalComments = totalComments,
            maxedCharactersTotal = maxedCharactersTotal,
            completedUniverses = completedUniverses,
            characterProgressMap = charMap
        )
    }

    fun computeHeatmap28Days(
        habits: List<ExerciseHabitEntity>,
        logs: List<SessionLogEntity>,
        filterHabitId: Long? = null
    ): List<DailyActivityCell> {
        val filteredHabits = if (filterHabitId == null) {
            habits.filter { !it.isArchived }
        } else {
            habits.filter { it.id == filterHabitId }
        }
        val filteredLogs = if (filterHabitId == null) logs else logs.filter { it.habitId == filterHabitId }
        val logsByDate = filteredLogs.groupBy { it.dateKey }
        val today = DateUtils.todayKey()

        return (-27..0).map { offset ->
            val key = DateUtils.offsetDaysFromToday(offset)
            val dayLogs = logsByDate[key].orEmpty()
            val scheduledCount = filteredHabits.count { DateUtils.isHabitScheduledOn(it.scheduledDaysMask, key) }
            val avgEffort = if (dayLogs.isEmpty()) 0f else dayLogs.map { it.effortLevel }.average().toFloat()
            DailyActivityCell(
                dateKey = key,
                dayOfMonth = DateUtils.dayNumber(key),
                completedCount = dayLogs.size,
                scheduledCount = scheduledCount,
                avgEffort = avgEffort,
                isToday = key == today,
                doubleEffortCount = dayLogs.count { it.isDoubleEffort }
            )
        }
    }

    fun computeWeeklyEffort4Weeks(
        logs: List<SessionLogEntity>,
        filterHabitId: Long? = null
    ): List<WeeklyEffortPoint> {
        val filteredLogs = if (filterHabitId == null) logs else logs.filter { it.habitId == filterHabitId }
        val logsByDate = filteredLogs.groupBy { it.dateKey }
        val ranges = listOf(
            "Sem -3" to (-27..-21),
            "Sem -2" to (-20..-14),
            "Sem -1" to (-13..-7),
            "Actual" to (-6..0)
        )
        return ranges.map { (label, range) ->
            val weekLogs = range.flatMap { offset -> logsByDate[DateUtils.offsetDaysFromToday(offset)].orEmpty() }
            val avg = if (weekLogs.isEmpty()) 0f else weekLogs.map { it.effortLevel }.average().toFloat()
            WeeklyEffortPoint(
                weekLabel = label,
                avgEffort = avg,
                sessionCount = weekLogs.size
            )
        }
    }

    fun metricValueFor(metric: AchievementMetricType, progress: HeroProgress): Int = when (metric) {
        AchievementMetricType.STREAK_DAYS -> progress.bestStreak
        AchievementMetricType.DOUBLE_EFFORT_COUNT -> progress.doubleEffortSessions
        AchievementMetricType.TOTAL_SESSIONS -> progress.totalSessions
        AchievementMetricType.COMMENTED_SESSIONS -> progress.totalComments
        AchievementMetricType.CHARACTER_MAX_LEVEL -> progress.maxedCharactersTotal
        AchievementMetricType.THEME_ALL_MAX_LEVEL -> progress.completedUniverses.size
    }

    fun evaluateAchievementRules(
        rules: List<AchievementRuleEntity>,
        progress: HeroProgress
    ): List<EvaluatedAchievement> {
        return rules.map { rule ->
            val metric = AchievementMetricType.fromKey(rule.metricType)
            val current = metricValueFor(metric, progress)
            val metNow = current >= rule.targetValue.coerceAtLeast(1)
            EvaluatedAchievement(
                rule = rule,
                currentValue = current,
                isUnlocked = rule.isUnlocked || metNow
            )
        }
    }
}
