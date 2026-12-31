package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.AchievementRuleEntity
import com.example.data.local.CATEGORY_EXERCISE
import com.example.data.local.CATEGORY_PERSONAL
import com.example.data.local.ExerciseHabitEntity
import com.example.data.model.BodyZone
import com.example.data.model.CapturedSermefPage
import com.example.designsystem.InkHairlineDivider
import com.example.designsystem.InkTheme
import com.example.ui.components.AchievementRuleDialog
import com.example.ui.components.DeleteHabitConfirmDialog
import com.example.ui.components.HabitFormDialog
import com.example.ui.components.ManageCategoriesDialog
import com.example.ui.components.SessionCheckDialog
import com.example.ui.screens.HeroScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SermefBrowserScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.SermefHabitosTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.HabitWithTodayStatus
import com.example.ui.viewmodel.SermefHabitosViewModel

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val Destinations = listOf(
    NavDestination(AppTab.TODAY, R.string.nav_today, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_today"),
    NavDestination(AppTab.SERMEF, R.string.nav_sermef, Icons.Rounded.Public, Icons.Outlined.Public, "nav_sermef"),
    NavDestination(AppTab.PROGRESS, R.string.nav_progress, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_progress"),
    NavDestination(AppTab.HERO, R.string.nav_hero, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_hero")
)

@Composable
fun SermefHabitosApp(viewModel: SermefHabitosViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showManualAddDialog by remember { mutableStateOf(false) }
    var showManageCategoriesDialog by remember { mutableStateOf(false) }
    var capturedPageForDialog by remember { mutableStateOf<CapturedSermefPage?>(null) }
    var editingHabit by remember { mutableStateOf<ExerciseHabitEntity?>(null) }
    var deletingHabit by remember { mutableStateOf<ExerciseHabitEntity?>(null) }
    var sessionDialogHabitId by remember { mutableStateOf<Long?>(null) }
    var showAddAchievementDialog by remember { mutableStateOf(false) }
    var editingAchievementRule by remember { mutableStateOf<AchievementRuleEntity?>(null) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = uiState.currentTab != AppTab.TODAY) {
        viewModel.selectTab(AppTab.TODAY)
    }

    SermefHabitosTheme(universe = uiState.universe) {
        val colors = InkTheme.colors
        val shapes = InkTheme.shapes

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.paper)
        ) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = colors.paper,
                contentColor = colors.ink,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        val snackbarShape = shapes.control()
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .background(colors.ink, snackbarShape)
                                .border(InkTheme.spacing.strokeStrong, colors.paper, snackbarShape)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = data.visuals.message,
                                style = InkTheme.typography.body.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.paper
                                ),
                                color = colors.paper
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        Column(modifier = Modifier.background(colors.paper)) {
                            InkHairlineDivider(emphasized = false)
                            NavigationBar(
                                containerColor = colors.paper,
                                contentColor = colors.ink,
                                tonalElevation = 0.dp
                            ) {
                                Destinations.forEach { dest ->
                                    val selected = uiState.currentTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                style = InkTheme.typography.caption.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.paper,
                                            selectedTextColor = colors.ink,
                                            indicatorColor = colors.ink,
                                            unselectedIconColor = colors.inkMuted,
                                            unselectedTextColor = colors.inkMuted
                                        ),
                                        modifier = Modifier.testTag(dest.tag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = colors.paper,
                            contentColor = colors.ink,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Destinations.forEach { dest ->
                                val selected = uiState.currentTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = InkTheme.typography.caption.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = colors.paper,
                                        selectedTextColor = colors.ink,
                                        indicatorColor = colors.ink,
                                        unselectedIconColor = colors.inkMuted,
                                        unselectedTextColor = colors.inkMuted
                                    ),
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                        VerticalDivider(
                            thickness = InkTheme.spacing.strokeHairline,
                            color = colors.hairline,
                            modifier = Modifier.width(InkTheme.spacing.strokeHairline)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = if (uiState.currentTab == AppTab.SERMEF) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .fillMaxSize()
                                .widthIn(max = 640.dp)
                        }

                        when (uiState.currentTab) {
                            AppTab.TODAY -> TodayScreen(
                                uiState = uiState,
                                onOpenSermefTab = { viewModel.selectTab(AppTab.SERMEF) },
                                onOpenHeroTab = { viewModel.selectTab(AppTab.HERO) },
                                onOpenVideoUrl = { url -> viewModel.openSermefUrl(url) },
                                onAddManualHabit = { showManualAddDialog = true },
                                onOpenManageCategories = { showManageCategoriesDialog = true },
                                onSelectCategoryFilter = { viewModel.selectTodayCategory(it) },
                                onEditHabit = { editingHabit = it },
                                onDeleteHabit = { deletingHabit = it },
                                onOpenSessionDialog = { item: HabitWithTodayStatus ->
                                    sessionDialogHabitId = item.habit.id
                                },
                                onToggleDoubleEffort = { habitId ->
                                    viewModel.toggleTodayDoubleEffort(habitId)
                                },
                                modifier = contentModifier
                            )

                            AppTab.SERMEF -> SermefBrowserScreen(
                                initialUrl = uiState.pendingBrowserUrl ?: uiState.lastSermefUrl,
                                pendingUrl = uiState.pendingBrowserUrl,
                                onPendingUrlConsumed = { viewModel.consumePendingBrowserUrl() },
                                onUrlChanged = { url -> viewModel.recordLastBrowserUrl(url) },
                                onCaptureExercise = { captured -> capturedPageForDialog = captured },
                                modifier = contentModifier
                            )

                            AppTab.PROGRESS -> ProgressScreen(
                                uiState = uiState,
                                onSelectHabitFilter = { viewModel.selectStatsHabitFilter(it) },
                                onToggleHeatmapDate = { viewModel.toggleHeatmapDate(it) },
                                modifier = contentModifier
                            )

                            AppTab.HERO -> HeroScreen(
                                uiState = uiState,
                                onSelectUniverse = { viewModel.selectUniverse(it) },
                                onSelectCharacter = { viewModel.selectCharacter(it) },
                                onAddAchievementClick = { showAddAchievementDialog = true },
                                onEditAchievementClick = { editingAchievementRule = it },
                                onToggleAchievementEnabled = { viewModel.toggleAchievementRuleEnabled(it) },
                                onDeleteAchievementClick = { viewModel.deleteAchievementRule(it) },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }

            if (showManageCategoriesDialog) {
                ManageCategoriesDialog(
                    categories = uiState.categories,
                    onAddCategory = { viewModel.addCategory(it) },
                    onDeleteCategory = { viewModel.deleteCategory(it) },
                    onDismiss = { showManageCategoriesDialog = false }
                )
            }

            val captured = capturedPageForDialog
            if (captured != null) {
                HabitFormDialog(
                    isEdit = false,
                    categories = uiState.categories,
                    initialTitle = captured.title,
                    initialCategory = CATEGORY_EXERCISE,
                    initialZone = captured.bodyZone,
                    initialUrl = captured.url,
                    initialNotes = captured.snippet,
                    isSermefImport = true,
                    hasVideoDetected = captured.hasVideo,
                    onCreateCategory = { name, onCreated -> viewModel.addCategory(name, onCreated) },
                    onDismiss = { capturedPageForDialog = null },
                    onSave = { title, categoryName, zone, url, notes, daysMask ->
                        viewModel.addHabit(title, categoryName, zone, url, notes, daysMask)
                        capturedPageForDialog = null
                    }
                )
            }

            if (showManualAddDialog) {
                val defaultManualCategory = uiState.selectedTodayCategory
                    ?: uiState.categories.firstOrNull { !it.isSystemExercise }?.name
                    ?: CATEGORY_PERSONAL
                HabitFormDialog(
                    isEdit = false,
                    categories = uiState.categories,
                    initialCategory = defaultManualCategory,
                    isSermefImport = false,
                    onCreateCategory = { name, onCreated -> viewModel.addCategory(name, onCreated) },
                    onDismiss = { showManualAddDialog = false },
                    onSave = { title, categoryName, zone, url, notes, daysMask ->
                        viewModel.addHabit(title, categoryName, zone, url, notes, daysMask)
                        showManualAddDialog = false
                    }
                )
            }

            val habitToEdit = editingHabit
            if (habitToEdit != null) {
                HabitFormDialog(
                    isEdit = true,
                    categories = uiState.categories,
                    initialTitle = habitToEdit.title,
                    initialCategory = habitToEdit.categoryName,
                    initialZone = BodyZone.fromKey(habitToEdit.bodyZone),
                    initialUrl = habitToEdit.sermefUrl,
                    initialNotes = habitToEdit.notes,
                    initialDaysMask = habitToEdit.scheduledDaysMask,
                    isSermefImport = habitToEdit.sermefUrl.contains("sermef.es", ignoreCase = true),
                    onCreateCategory = { name, onCreated -> viewModel.addCategory(name, onCreated) },
                    onDismiss = { editingHabit = null },
                    onSave = { title, categoryName, zone, url, notes, daysMask ->
                        viewModel.updateHabit(
                            habitToEdit.copy(
                                title = title,
                                categoryName = categoryName,
                                bodyZone = zone.name,
                                sermefUrl = url,
                                notes = notes,
                                scheduledDaysMask = daysMask
                            )
                        )
                        editingHabit = null
                    }
                )
            }

            val habitToDelete = deletingHabit
            if (habitToDelete != null) {
                DeleteHabitConfirmDialog(
                    habitTitle = habitToDelete.title,
                    onDismiss = { deletingHabit = null },
                    onConfirm = {
                        viewModel.deleteHabit(habitToDelete.id, habitToDelete.title)
                        deletingHabit = null
                    }
                )
            }

            val activeSessionItem = sessionDialogHabitId?.let { id ->
                uiState.todayItems.firstOrNull { it.habit.id == id }
            }
            if (activeSessionItem != null) {
                SessionCheckDialog(
                    habit = activeSessionItem.habit,
                    existingTodayLog = activeSessionItem.todayLog,
                    recentLogs = activeSessionItem.recentLogs,
                    xpUnit = uiState.universe.xpUnit,
                    onDismiss = { sessionDialogHabitId = null },
                    onSave = { comment, effortLevel, isDoubleEffort ->
                        viewModel.saveSession(
                            habitId = activeSessionItem.habit.id,
                            comment = comment,
                            effortLevel = effortLevel,
                            isDoubleEffort = isDoubleEffort
                        )
                        sessionDialogHabitId = null
                    },
                    onUnmark = {
                        viewModel.unmarkSession(activeSessionItem.habit.id)
                        sessionDialogHabitId = null
                    }
                )
            }

            if (showAddAchievementDialog || editingAchievementRule != null) {
                val targetRule = editingAchievementRule
                AchievementRuleDialog(
                    editingRule = targetRule,
                    onDismiss = {
                        showAddAchievementDialog = false
                        editingAchievementRule = null
                    },
                    onSave = { title, description, metric, target ->
                        if (targetRule != null) {
                            viewModel.updateAchievementRule(
                                targetRule.copy(
                                    title = title,
                                    description = description,
                                    metricType = metric.name,
                                    targetValue = target
                                )
                            )
                        } else {
                            viewModel.addAchievementRule(title, description, metric, target)
                        }
                        showAddAchievementDialog = false
                        editingAchievementRule = null
                    }
                )
            }
        }
    }
}
