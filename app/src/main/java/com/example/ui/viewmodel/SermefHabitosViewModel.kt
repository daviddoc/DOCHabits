package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AchievementRuleEntity
import com.example.data.local.DateUtils
import com.example.data.local.ExerciseHabitEntity
import com.example.data.local.HabitCategoryEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.SessionLogEntity
import com.example.data.model.AchievementMetricType
import com.example.data.model.BodyZone
import com.example.data.model.CharacterQuotes
import com.example.data.model.DailyActivityCell
import com.example.data.model.EvaluatedAchievement
import com.example.data.model.HeroProgress
import com.example.data.model.UniverseCharacter
import com.example.data.model.UniverseTheme
import com.example.data.model.WeeklyEffortPoint
import com.example.data.repository.GamificationEngine
import com.example.data.repository.HabitRepository
import com.example.data.repository.ProgressExporter
import com.example.data.repository.TimeModePlan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    TODAY,
    SERMEF,
    PROGRESS,
    HERO
}

data class HabitWithTodayStatus(
    val habit: ExerciseHabitEntity,
    val todayLog: SessionLogEntity?,
    val isScheduledToday: Boolean,
    val recentLogs: List<SessionLogEntity>
)

data class JournalEntry(
    val log: SessionLogEntity,
    val habitTitle: String,
    val categoryName: String,
    val bodyZone: BodyZone,
    val isArchivedHabit: Boolean = false
)

data class MainUiState(
    val currentTab: AppTab = AppTab.TODAY,
    val universe: UniverseTheme = UniverseTheme.LOTR,
    val selectedCharacter: UniverseCharacter = UniverseTheme.LOTR.characterById(null),
    val selectedCharactersByUniverse: Map<UniverseTheme, UniverseCharacter> = UniverseTheme.entries.associateWith { it.characterById(null) },
    val todayKey: String = DateUtils.todayKey(),
    val categories: List<HabitCategoryEntity> = emptyList(),
    val selectedTodayCategory: String? = null,
    val habits: List<ExerciseHabitEntity> = emptyList(),
    val archivedHabits: List<ExerciseHabitEntity> = emptyList(),
    val todayItems: List<HabitWithTodayStatus> = emptyList(),
    val filteredTodayItems: List<HabitWithTodayStatus> = emptyList(),
    val allLogs: List<SessionLogEntity> = emptyList(),
    val heroProgress: HeroProgress = HeroProgress(),
    val achievements: List<EvaluatedAchievement> = emptyList(),
    val heatmapCells: List<DailyActivityCell> = emptyList(),
    val weeklyEffort: List<WeeklyEffortPoint> = emptyList(),
    val journalEntries: List<JournalEntry> = emptyList(),
    val selectedStatsHabitId: Long? = null,
    val selectedHeatmapDateKey: String? = null,
    val pendingBrowserUrl: String? = null,
    val lastSermefUrl: String = PreferencesRepository.DEFAULT_SERMEF_URL,
    val timeModeDays: Int = PreferencesRepository.DEFAULT_TIME_MODE_DAYS,
    val timeModePlan: TimeModePlan = TimeModePlan(),
    val isCelebrating: Boolean = false,
    val snackbarMessage: String? = null
)

private data class CoreDbSnapshot(
    val categories: List<HabitCategoryEntity>,
    val habits: List<ExerciseHabitEntity>,
    val logs: List<SessionLogEntity>,
    val achievementRules: List<AchievementRuleEntity>
)

private data class PrefsSnapshot(
    val universe: UniverseTheme,
    val charsByUniverse: Map<UniverseTheme, UniverseCharacter>,
    val lastUrl: String,
    val timeModeDays: Int
)

private data class LocalUiOverrides(
    val currentTab: AppTab = AppTab.TODAY,
    val selectedTodayCategory: String? = null,
    val selectedStatsHabitId: Long? = null,
    val selectedHeatmapDateKey: String? = null,
    val pendingBrowserUrl: String? = null,
    val isCelebrating: Boolean = false,
    val snackbarMessage: String? = null
)

class SermefHabitosViewModel(
    private val repository: HabitRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {

    private val overrides = MutableStateFlow(LocalUiOverrides())

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
            repository.ensureDefaultAchievementRules()
        }
    }

    private val coreDataFlow = combine(
        repository.categories,
        repository.allHabits,
        repository.allLogs,
        repository.achievementRules
    ) { categories, habits, logs, rules ->
        CoreDbSnapshot(categories, habits, logs, rules)
    }

    private val prefsFlow = combine(
        preferences.selectedUniverse,
        preferences.selectedCharactersByUniverse,
        preferences.lastSermefUrl,
        preferences.timeModeDays
    ) { universe, charsByUniverse, lastUrl, timeModeDays ->
        PrefsSnapshot(universe, charsByUniverse, lastUrl, timeModeDays)
    }

    val uiState: StateFlow<MainUiState> = combine(
        coreDataFlow,
        prefsFlow,
        overrides
    ) { db, prefs, ui ->
        val universe = prefs.universe
        val charsByUniverse = prefs.charsByUniverse
        val lastUrl = prefs.lastUrl
        val timeModeDays = prefs.timeModeDays
        val today = DateUtils.todayKey()
        val logsByHabit = db.logs.groupBy { it.habitId }
        val activeHabits = db.habits.filter { !it.isArchived }
        val archivedHabits = db.habits
            .filter { it.isArchived }
            .sortedByDescending { it.archivedAtMillis ?: it.createdAtMillis }
        val orderedAllHabits = activeHabits + archivedHabits
        val habitMap = orderedAllHabits.associateBy { it.id }

        val todayItems = activeHabits.map { habit ->
            val habitLogs = logsByHabit[habit.id].orEmpty()
            val todayLog = habitLogs.firstOrNull { it.dateKey == today }
            HabitWithTodayStatus(
                habit = habit,
                todayLog = todayLog,
                isScheduledToday = DateUtils.isHabitScheduledOn(habit.scheduledDaysMask, today),
                recentLogs = habitLogs.take(8)
            )
        }.sortedWith(
            compareByDescending<HabitWithTodayStatus> { it.isScheduledToday }
                .thenBy { it.todayLog != null }
                .thenByDescending { it.habit.createdAtMillis }
        )

        val activeCategoryFilter = ui.selectedTodayCategory?.takeIf { selected ->
            db.categories.any { it.name.equals(selected, ignoreCase = true) }
        }
        val filteredTodayItems = if (activeCategoryFilter == null) {
            todayItems
        } else {
            todayItems.filter { it.habit.categoryName.equals(activeCategoryFilter, ignoreCase = true) }
        }

        val activeChar = charsByUniverse[universe] ?: universe.characterById(null)
        val progress = GamificationEngine.computeHeroProgress(orderedAllHabits, db.logs, activeChar.storageKey)
        val evaluatedAchievements = GamificationEngine.evaluateAchievementRules(db.achievementRules, progress)
        val timeModePlan = GamificationEngine.computeTimeModePlan(orderedAllHabits, timeModeDays)

        val validFilterId = ui.selectedStatsHabitId?.takeIf { habitMap.containsKey(it) }
        val heatmap = GamificationEngine.computeHeatmap28Days(orderedAllHabits, db.logs, validFilterId)
        val weeklyEffort = GamificationEngine.computeWeeklyEffort4Weeks(db.logs, validFilterId)

        val journal = db.logs
            .filter { log ->
                (validFilterId == null || log.habitId == validFilterId) &&
                    (ui.selectedHeatmapDateKey == null || log.dateKey == ui.selectedHeatmapDateKey)
            }
            .mapNotNull { log ->
                val habit = habitMap[log.habitId] ?: return@mapNotNull null
                JournalEntry(
                    log = log,
                    habitTitle = habit.title,
                    categoryName = habit.categoryName,
                    bodyZone = BodyZone.fromKey(habit.bodyZone),
                    isArchivedHabit = habit.isArchived
                )
            }

        MainUiState(
            currentTab = ui.currentTab,
            universe = universe,
            selectedCharacter = activeChar,
            selectedCharactersByUniverse = charsByUniverse,
            todayKey = today,
            categories = db.categories,
            selectedTodayCategory = activeCategoryFilter,
            habits = orderedAllHabits,
            archivedHabits = archivedHabits,
            todayItems = todayItems,
            filteredTodayItems = filteredTodayItems,
            allLogs = db.logs,
            heroProgress = progress,
            achievements = evaluatedAchievements,
            heatmapCells = heatmap,
            weeklyEffort = weeklyEffort,
            journalEntries = journal,
            selectedStatsHabitId = validFilterId,
            selectedHeatmapDateKey = ui.selectedHeatmapDateKey,
            pendingBrowserUrl = ui.pendingBrowserUrl,
            lastSermefUrl = lastUrl,
            timeModeDays = timeModeDays,
            timeModePlan = timeModePlan,
            isCelebrating = ui.isCelebrating,
            snackbarMessage = ui.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun selectTab(tab: AppTab) {
        overrides.update { it.copy(currentTab = tab) }
    }

    fun selectTodayCategory(categoryName: String?) {
        overrides.update { it.copy(selectedTodayCategory = categoryName) }
    }

    fun addCategory(name: String, onCreated: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            val created = repository.addCategory(name)
            if (created != null) {
                overrides.update { it.copy(snackbarMessage = "Categoría «$created» creada") }
                onCreated?.invoke(created)
            } else {
                overrides.update { it.copy(snackbarMessage = "Esa categoría ya existe o está vacía") }
            }
        }
    }

    fun deleteCategory(category: HabitCategoryEntity) {
        viewModelScope.launch {
            val removed = repository.deleteCategory(category)
            if (removed) {
                overrides.update {
                    val nextFilter = if (it.selectedTodayCategory.equals(category.name, ignoreCase = true)) null else it.selectedTodayCategory
                    it.copy(
                        selectedTodayCategory = nextFilter,
                        snackbarMessage = "Categoría «${category.name}» eliminada"
                    )
                }
            }
        }
    }

    fun openSermefUrl(url: String) {
        val target = url.trim().ifBlank { PreferencesRepository.DEFAULT_SERMEF_URL }
        overrides.update { it.copy(currentTab = AppTab.SERMEF, pendingBrowserUrl = target) }
    }

    fun consumePendingBrowserUrl() {
        overrides.update { it.copy(pendingBrowserUrl = null) }
    }

    fun recordLastBrowserUrl(url: String) {
        viewModelScope.launch {
            preferences.setLastSermefUrl(url)
        }
    }

    fun addHabit(
        title: String,
        categoryName: String,
        bodyZone: BodyZone,
        sermefUrl: String,
        notes: String,
        scheduledDaysMask: Int,
        imagePath: String = ""
    ) {
        viewModelScope.launch {
            repository.addHabit(
                title = title,
                categoryName = categoryName,
                bodyZone = bodyZone,
                sermefUrl = sermefUrl,
                notes = notes,
                scheduledDaysMask = scheduledDaysMask,
                imagePath = imagePath
            )
            overrides.update { it.copy(snackbarMessage = "«${title.trim()}» añadido a $categoryName") }
        }
    }

    fun updateHabit(habit: ExerciseHabitEntity) {
        viewModelScope.launch {
            repository.updateHabit(habit)
            overrides.update { it.copy(snackbarMessage = "Hábito actualizado") }
        }
    }

    fun archiveHabit(habitId: Long, habitTitle: String) {
        viewModelScope.launch {
            repository.archiveHabit(habitId)
            overrides.update { it.copy(snackbarMessage = "«$habitTitle» archivado · XP y racha conservados") }
        }
    }

    fun restoreHabit(habitId: Long, habitTitle: String) {
        viewModelScope.launch {
            repository.restoreHabit(habitId)
            overrides.update { it.copy(snackbarMessage = "«$habitTitle» restaurado a Hoy") }
        }
    }

    fun deleteHabit(habitId: Long, habitTitle: String) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
            overrides.update { it.copy(snackbarMessage = "«$habitTitle» eliminado") }
        }
    }

    fun setTimeModeDays(days: Int) {
        viewModelScope.launch {
            preferences.setTimeModeDays(days)
            val state = uiState.value
            val plan = GamificationEngine.computeTimeModePlan(state.habits, days)
            val msg = if (days > 0) {
                "Modo tiempo: $days días (${plan.baseSessionXp} ${state.universe.xpUnit}/sesión)"
            } else {
                "Modo libre activado (25 ${state.universe.xpUnit} base/sesión)"
            }
            overrides.update { it.copy(snackbarMessage = msg) }
        }
    }

    fun buildExportMarkdown(): String {
        val state = uiState.value
        return ProgressExporter.buildPlainTextReport(
            universe = state.universe,
            selectedCharacter = state.selectedCharacter,
            heroProgress = state.heroProgress,
            timeModePlan = state.timeModePlan,
            habits = state.habits,
            logs = state.allLogs,
            achievements = state.achievements
        )
    }

    fun notifyMessage(message: String) {
        overrides.update { it.copy(snackbarMessage = message) }
    }

    fun resetHabitProgress(habit: ExerciseHabitEntity) {
        viewModelScope.launch {
            repository.resetHabitHistory(habit.id)
            overrides.update { it.copy(snackbarMessage = "Historial de «${habit.title}» reiniciado") }
        }
    }

    fun resetCharacterProgress(character: UniverseCharacter) {
        viewModelScope.launch {
            val isCurrent = uiState.value.selectedCharacter.storageKey == character.storageKey
            repository.resetCharacterHistory(
                characterKey = character.storageKey,
                clearLegacyFallback = isCurrent
            )
            overrides.update { it.copy(snackbarMessage = "Progreso de ${character.displayName} reiniciado a Nv. 1") }
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            overrides.update {
                it.copy(
                    selectedHeatmapDateKey = null,
                    snackbarMessage = "Todo el progreso reiniciado · Tus hábitos siguen intactos"
                )
            }
        }
    }

    fun resetEverything(onClearImages: () -> Unit) {
        viewModelScope.launch {
            repository.resetEverything()
            preferences.resetAllPreferences()
            onClearImages()
            overrides.update {
                LocalUiOverrides(
                    currentTab = AppTab.TODAY,
                    snackbarMessage = "Reinicio total completado"
                )
            }
        }
    }

    fun saveSession(
        habitId: Long,
        dateKey: String = DateUtils.todayKey(),
        comment: String,
        effortLevel: Int,
        isDoubleEffort: Boolean
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val character = state.selectedCharacter
            val plan = state.timeModePlan
            val result = repository.saveSession(
                habitId = habitId,
                dateKey = dateKey,
                comment = comment,
                effortLevel = effortLevel,
                isDoubleEffort = isDoubleEffort,
                activeCharacterKey = character.storageKey,
                baseSessionXp = plan.baseSessionXp,
                isTimeMode = plan.isTimeMode
            )
            val universe = state.universe
            val effectiveLevel = result.leveledUpTo ?: state.heroProgress.level
            val levelQuote = CharacterQuotes.levelQuoteFor(character, effectiveLevel)

            val message = when {
                result.newlyUnlockedAchievements.isNotEmpty() -> {
                    val achTitle = result.newlyUnlockedAchievements.first().title
                    "Logro: $achTitle · «$levelQuote»"
                }
                result.leveledUpTo != null -> {
                    "¡${character.displayName} sube a Nv. ${result.leveledUpTo}! «$levelQuote»"
                }
                else -> {
                    val boost = if (result.isDoubleEffort) " · Boost ×2" else ""
                    "+${result.xpEarned} ${universe.xpUnit}$boost"
                }
            }
            overrides.update { it.copy(snackbarMessage = message) }
            triggerCelebration()
        }
    }

    fun toggleTodayDoubleEffort(habitId: Long) {
        viewModelScope.launch {
            val state = uiState.value
            val character = state.selectedCharacter
            val plan = state.timeModePlan
            val result = repository.toggleDoubleEffortToday(
                habitId = habitId,
                activeCharacterKey = character.storageKey,
                baseSessionXp = plan.baseSessionXp,
                isTimeMode = plan.isTimeMode
            )
            val universe = state.universe
            val effectiveLevel = result.leveledUpTo ?: state.heroProgress.level
            val levelQuote = CharacterQuotes.levelQuoteFor(character, effectiveLevel)

            val message = when {
                result.newlyUnlockedAchievements.isNotEmpty() -> {
                    val achTitle = result.newlyUnlockedAchievements.first().title
                    "Logro: $achTitle · «$levelQuote»"
                }
                result.leveledUpTo != null -> {
                    "¡${character.displayName} sube a Nv. ${result.leveledUpTo}! «$levelQuote»"
                }
                result.isDoubleEffort -> {
                    "Doble esfuerzo ×2 (+${result.xpEarned} ${universe.xpUnit})"
                }
                else -> {
                    "Sesión normal (+${result.xpEarned} ${universe.xpUnit})"
                }
            }
            overrides.update { it.copy(snackbarMessage = message) }
            if (result.isDoubleEffort || result.leveledUpTo != null || result.newlyUnlockedAchievements.isNotEmpty()) {
                triggerCelebration()
            }
        }
    }

    fun unmarkSession(habitId: Long, dateKey: String = DateUtils.todayKey()) {
        viewModelScope.launch {
            repository.removeSession(habitId, dateKey)
            overrides.update { it.copy(snackbarMessage = "Sesión desmarcada") }
        }
    }

    fun addAchievementRule(
        title: String,
        description: String,
        metricType: AchievementMetricType,
        targetValue: Int
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val character = state.selectedCharacter
            val unlocked = repository.addAchievementRule(title, description, metricType, targetValue, character.storageKey)
            val msg = if (unlocked.isNotEmpty()) {
                val quote = CharacterQuotes.levelQuoteFor(character, state.heroProgress.level)
                "Logro: ${unlocked.first().title} · «$quote»"
            } else {
                "Logro «${title.trim()}» añadido"
            }
            overrides.update { it.copy(snackbarMessage = msg) }
            if (unlocked.isNotEmpty()) triggerCelebration()
        }
    }

    fun updateAchievementRule(rule: AchievementRuleEntity) {
        viewModelScope.launch {
            val activeKey = uiState.value.selectedCharacter.storageKey
            repository.updateAchievementRule(rule, activeKey)
            overrides.update { it.copy(snackbarMessage = "Logro «${rule.title}» actualizado") }
        }
    }

    fun toggleAchievementRuleEnabled(rule: AchievementRuleEntity) {
        viewModelScope.launch {
            repository.toggleAchievementRuleEnabled(rule)
        }
    }

    fun deleteAchievementRule(rule: AchievementRuleEntity) {
        viewModelScope.launch {
            repository.deleteAchievementRule(rule.id)
            overrides.update { it.copy(snackbarMessage = "Logro «${rule.title}» eliminado") }
        }
    }

    fun selectUniverse(universe: UniverseTheme) {
        viewModelScope.launch {
            preferences.setUniverse(universe)
            val chosen = uiState.value.selectedCharactersByUniverse[universe] ?: universe.characterById(null)
            overrides.update {
                it.copy(snackbarMessage = "${universe.shortName} · ${chosen.displayName}: «${CharacterQuotes.introFor(chosen)}»")
            }
            triggerCelebration()
        }
    }

    fun selectCharacter(character: UniverseCharacter) {
        viewModelScope.launch {
            preferences.setCharacter(character)
            overrides.update {
                it.copy(snackbarMessage = "${character.displayName}: «${CharacterQuotes.introFor(character)}»")
            }
            triggerCelebration()
        }
    }

    fun selectStatsHabitFilter(habitId: Long?) {
        overrides.update { it.copy(selectedStatsHabitId = habitId) }
    }

    fun toggleHeatmapDate(dateKey: String) {
        overrides.update { current ->
            val next = if (current.selectedHeatmapDateKey == dateKey) null else dateKey
            current.copy(selectedHeatmapDateKey = next)
        }
    }

    fun clearSnackbar() {
        overrides.update { it.copy(snackbarMessage = null) }
    }

    private fun triggerCelebration() {
        viewModelScope.launch {
            overrides.update { it.copy(isCelebrating = true) }
            delay(2_200)
            overrides.update { it.copy(isCelebrating = false) }
        }
    }

    class Factory(
        private val repository: HabitRepository,
        private val preferences: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SermefHabitosViewModel(repository, preferences) as T
        }
    }
}
