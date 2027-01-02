package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CATEGORY_EXERCISE
import com.example.data.local.DateUtils
import com.example.data.local.ExerciseHabitEntity
import com.example.data.model.BodyZone
import com.example.data.model.CharacterQuotes
import com.example.data.model.EffortLevel
import com.example.data.model.HeroProgress
import com.example.data.model.UniverseCharacter
import com.example.data.model.UniverseTheme
import com.example.designsystem.InkBadge
import com.example.designsystem.InkCard
import com.example.designsystem.InkDashedDivider
import com.example.designsystem.InkFilterChip
import com.example.designsystem.InkHairlineDivider
import com.example.designsystem.InkIconButton
import com.example.designsystem.InkOutlinedButton
import com.example.designsystem.InkPrimaryButton
import com.example.designsystem.InkSectionHeader
import com.example.designsystem.InkTheme
import androidx.compose.ui.layout.ContentScale
import com.example.ui.components.HabitImageView
import com.example.ui.components.PixelCharacterSprite
import com.example.ui.theme.LocalCharacterCardColors
import com.example.ui.theme.PixelFontFamily
import com.example.ui.viewmodel.HabitWithTodayStatus
import com.example.ui.viewmodel.MainUiState
import java.util.Locale

@Composable
fun TodayScreen(
    uiState: MainUiState,
    onOpenSermefTab: () -> Unit,
    onOpenHeroTab: () -> Unit,
    onOpenVideoUrl: (String) -> Unit,
    onAddManualHabit: () -> Unit,
    onOpenManageCategories: () -> Unit,
    onOpenArchivedHabits: () -> Unit,
    onSelectCategoryFilter: (String?) -> Unit,
    onEditHabit: (ExerciseHabitEntity) -> Unit,
    onDeleteHabit: (ExerciseHabitEntity) -> Unit,
    onOpenHabitGuide: (ExerciseHabitEntity) -> Unit,
    onOpenSessionDialog: (HabitWithTodayStatus) -> Unit,
    onToggleDoubleEffort: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InkTheme.colors
    val spacing = InkTheme.spacing
    val scheduledTodayCount = uiState.todayItems.count { it.isScheduledToday }
    val completedTodayCount = uiState.todayItems.count { it.todayLog != null }
    val formattedToday = DateUtils.formatDisplayFull(uiState.todayKey)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        // Prominent Today Date Header (Monochrome Ink, clean non-repetitive top row)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenHorizontal, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InkBadge(text = "HOY", inverted = true)
                    Text(
                        text = stringResource(R.string.app_name).uppercase(Locale.getDefault()),
                        style = InkTheme.typography.sectionHeader,
                        color = colors.inkMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(onClick = onOpenHeroTab)
                        .testTag("today_universe_chip"),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    InkBadge(
                        text = uiState.universe.shortName,
                        inverted = false
                    )
                }
            }

            Text(
                text = formattedToday,
                style = InkTheme.typography.display.copy(
                    fontSize = 26.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("today_date_headline")
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        InkHairlineDivider(emphasized = true)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = spacing.screenHorizontal,
                end = spacing.screenHorizontal,
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Color exception #1: Character / Hero card
            item(key = "hero_banner") {
                HeroBannerCard(
                    character = uiState.selectedCharacter,
                    progress = uiState.heroProgress,
                    completedToday = completedTodayCount,
                    scheduledToday = scheduledTodayCount.coerceAtLeast(uiState.todayItems.size),
                    celebrating = uiState.isCelebrating,
                    onClickHero = onOpenHeroTab
                )
            }

            if (uiState.todayItems.isEmpty()) {
                // Clean, compact initial card with character's personalized intro quote and single CTA row (no duplicate sprite or cut-off buttons)
                item(key = "empty_habits") {
                    EmptyTodayCard(
                        character = uiState.selectedCharacter,
                        onCreateManual = onAddManualHabit,
                        onOpenSermef = onOpenSermefTab
                    )
                }
                if (uiState.archivedHabits.isNotEmpty()) {
                    item(key = "empty_archived_habits_cta") {
                        InkOutlinedButton(
                            text = "Ver archivados (${uiState.archivedHabits.size})",
                            icon = Icons.Rounded.Archive,
                            onClick = onOpenArchivedHabits,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("today_archived_habits_button")
                        )
                    }
                }
            } else {
                // Compact horizontal 50/50 quick actions (fixes truncation & saves vertical space)
                item(key = "dual_quick_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            icon = Icons.Rounded.AddCircleOutline,
                            title = stringResource(R.string.today_create_manual),
                            invertedIcon = true,
                            onClick = onAddManualHabit,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("today_add_manual_tile")
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.FitnessCenter,
                            title = "SERMEF",
                            invertedIcon = false,
                            onClick = onOpenSermefTab,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("today_sermef_tile")
                        )
                    }
                }

                // Category Filter & Create Bar (only shown when habits exist)
                item(key = "category_filter_bar") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InkFilterChip(
                            label = "Todas (${uiState.todayItems.size})",
                            selected = uiState.selectedTodayCategory == null,
                            onClick = { onSelectCategoryFilter(null) },
                            modifier = Modifier.testTag("today_cat_all")
                        )
                        uiState.categories.forEach { cat ->
                            val count = uiState.todayItems.count {
                                it.habit.categoryName.equals(cat.name, ignoreCase = true)
                            }
                            InkFilterChip(
                                label = if (count > 0) "${cat.name} ($count)" else cat.name,
                                selected = uiState.selectedTodayCategory.equals(cat.name, ignoreCase = true),
                                onClick = { onSelectCategoryFilter(cat.name) },
                                modifier = Modifier.testTag("today_cat_${cat.name}")
                            )
                        }
                        InkFilterChip(
                            label = "+ Categoría",
                            selected = false,
                            onClick = onOpenManageCategories,
                            modifier = Modifier.testTag("today_manage_categories_chip")
                        )
                        if (uiState.archivedHabits.isNotEmpty()) {
                            InkFilterChip(
                                label = "Archivados (${uiState.archivedHabits.size})",
                                selected = false,
                                onClick = onOpenArchivedHabits,
                                modifier = Modifier.testTag("today_archived_habits_chip")
                            )
                        }
                    }
                }

                if (uiState.filteredTodayItems.isEmpty()) {
                    item(key = "empty_category_habits") {
                        InkCard(contentPadding = 18.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Sin hábitos en «${uiState.selectedTodayCategory}»",
                                    style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                                    color = colors.ink
                                )
                                Text(
                                    text = "Crea tu primer hábito en esta categoría o vuelve a ver todas.",
                                    style = InkTheme.typography.subtitle,
                                    color = colors.inkMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                InkPrimaryButton(
                                    text = "Añadir a ${uiState.selectedTodayCategory}",
                                    icon = Icons.Rounded.Add,
                                    onClick = onAddManualHabit
                                )
                            }
                        }
                    }
                } else {
                    item(key = "section_habits_header") {
                        val headerLabel = if (uiState.selectedTodayCategory != null) {
                            "${uiState.selectedTodayCategory} (${uiState.filteredTodayItems.size})"
                        } else {
                            "Mis hábitos (${uiState.filteredTodayItems.size})"
                        }
                        InkSectionHeader(
                            title = headerLabel,
                            horizontalPadding = 0.dp
                        )
                    }

                    items(
                        items = uiState.filteredTodayItems,
                        key = { it.habit.id }
                    ) { item ->
                        HabitCard(
                            item = item,
                            xpUnit = uiState.universe.xpUnit,
                            onToggleCheck = { onOpenSessionDialog(item) },
                            onToggleDoubleEffort = { onToggleDoubleEffort(item.habit.id) },
                            onOpenGuide = { onOpenHabitGuide(item.habit) },
                            onOpenVideo = { onOpenVideoUrl(item.habit.sermefUrl) },
                            onComment = { onOpenSessionDialog(item) },
                            onEdit = { onEditHabit(item.habit) },
                            onDelete = { onDeleteHabit(item.habit) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    invertedIcon: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes

    InkCard(
        emphasized = invertedIcon,
        onClick = onClick,
        contentPadding = 10.dp,
        modifier = modifier.defaultMinSize(minHeight = 52.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(shapes.iconFrame())
                    .background(if (invertedIcon) colors.ink else colors.paper, shapes.iconFrame())
                    .border(InkTheme.spacing.strokeStrong, colors.borderStrong, shapes.iconFrame()),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (invertedIcon) colors.paper else colors.ink,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = InkTheme.typography.button.copy(fontWeight = FontWeight.Bold),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HeroBannerCard(
    character: UniverseCharacter,
    progress: HeroProgress,
    completedToday: Int,
    scheduledToday: Int,
    celebrating: Boolean,
    onClickHero: () -> Unit
) {
    val inkColors = InkTheme.colors
    val cardColors = LocalCharacterCardColors.current
    val shapes = InkTheme.shapes
    val universe = character.universe
    val animatedFraction by animateFloatAsState(
        targetValue = if (progress.isMaxLevel) 1f else progress.levelFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "xp_bar_anim"
    )

    val containerShape = shapes.container()
    val spriteShape = shapes.control(roundedRadius = 10.dp)
    val badgeShape = shapes.badge()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(cardColors.cardTint, containerShape)
            .border(InkTheme.spacing.strokeStrong, cardColors.accent, containerShape)
            .clickable(onClick = onClickHero)
            .padding(12.dp)
            .testTag("today_hero_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .clip(spriteShape)
                    .background(cardColors.spriteFrameBg, spriteShape)
                    .border(InkTheme.spacing.strokeDefault, cardColors.accent.copy(alpha = 0.55f), spriteShape)
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                PixelCharacterSprite(
                    character = character,
                    stage = progress.evolutionStage,
                    size = 66.dp,
                    celebrating = celebrating
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(cardColors.badgeBg, badgeShape)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LVL ${progress.level}",
                                fontFamily = PixelFontFamily,
                                fontSize = 10.sp,
                                color = cardColors.badgeFg
                            )
                        }
                        if (progress.isMaxLevel) {
                            InkBadge(text = "MAX", inverted = true)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .border(InkTheme.spacing.strokeDefault, cardColors.secondary, badgeShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = cardColors.secondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${progress.currentStreak}d",
                                style = InkTheme.typography.badge,
                                color = cardColors.secondary
                            )
                        }
                        if (scheduledToday > 0) {
                            InkBadge(
                                text = "$completedToday/$scheduledToday",
                                inverted = false
                            )
                        }
                    }
                }

                Text(
                    text = character.displayName,
                    style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                    color = inkColors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${universe.rankForLevel(progress.level)} · ${UniverseTheme.stageLabels[progress.evolutionStage]}",
                    style = InkTheme.typography.caption,
                    color = inkColors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                RetroSegmentedXpBar(
                    fraction = animatedFraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (progress.isMaxLevel) {
                            "Nivel máximo (Nv. ${UniverseTheme.MAX_CHARACTER_LEVEL})"
                        } else {
                            "${progress.xpInCurrentLevel} / ${progress.xpForNextLevel} ${universe.xpUnit}"
                        },
                        style = InkTheme.typography.caption,
                        color = inkColors.inkMuted
                    )
                    Text(
                        text = "${progress.totalXp} ${universe.xpUnit}",
                        style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                        color = cardColors.accent
                    )
                }
            }
        }
    }
}

@Composable
fun RetroSegmentedXpBar(
    fraction: Float,
    modifier: Modifier = Modifier
) {
    val cardColors = LocalCharacterCardColors.current
    Canvas(modifier = modifier) {
        val segments = 12
        val gap = 3.dp.toPx()
        val segWidth = (size.width - gap * (segments - 1)) / segments
        val filledSegments = (fraction * segments)
        for (i in 0 until segments) {
            val left = i * (segWidth + gap)
            val fillRatio = (filledSegments - i).coerceIn(0f, 1f)
            drawRoundRect(
                color = cardColors.xpTrack,
                topLeft = Offset(left, 0f),
                size = Size(segWidth, size.height),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            if (fillRatio > 0f) {
                drawRoundRect(
                    color = if (i >= segments - 2) cardColors.secondary else cardColors.accent,
                    topLeft = Offset(left, 0f),
                    size = Size(segWidth * fillRatio, size.height),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun EmptyTodayCard(
    character: UniverseCharacter,
    onCreateManual: () -> Unit,
    onOpenSermef: () -> Unit
) {
    val colors = InkTheme.colors
    val introQuote = CharacterQuotes.introFor(character)

    InkCard(emphasized = true, contentPadding = 16.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InkBadge(text = character.displayName, inverted = true)
                Text(
                    text = "TE DA LA BIENVENIDA",
                    style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                    color = colors.inkMuted
                )
            }

            Text(
                text = "«$introQuote»",
                style = InkTheme.typography.title.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontStyle = FontStyle.Italic
                ),
                color = colors.ink
            )

            InkDashedDivider(alpha = 0.45f)

            Text(
                text = "Crea hábitos de estudio, trabajo o salud, o importa ejercicios con vídeo desde SERMEF para subir de nivel.",
                style = InkTheme.typography.subtitle,
                color = colors.inkMuted
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InkPrimaryButton(
                    text = stringResource(R.string.today_create_manual),
                    icon = Icons.Rounded.Add,
                    onClick = onCreateManual,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("empty_create_manual_button")
                )
                InkOutlinedButton(
                    text = "SERMEF",
                    icon = Icons.Rounded.FitnessCenter,
                    onClick = onOpenSermef,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("empty_go_sermef_button")
                )
            }
        }
    }
}

@Composable
private fun HabitCard(
    item: HabitWithTodayStatus,
    xpUnit: String,
    onToggleCheck: () -> Unit,
    onToggleDoubleEffort: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenVideo: () -> Unit,
    onComment: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes
    val todayLog = item.todayLog
    val isDone = todayLog != null
    val isDoubleEffort = todayLog?.isDoubleEffort == true
    val isExercise = item.habit.categoryName.equals(CATEGORY_EXERCISE, ignoreCase = true)
    val zone = BodyZone.fromKey(item.habit.bodyZone)
    val hasSermefLink = item.habit.sermefUrl.isNotBlank()
    val hasImage = item.habit.imagePath.isNotBlank()
    val hasGuide = hasImage || item.habit.notes.isNotBlank()

    InkCard(
        emphasized = isDone,
        contentPadding = 14.dp,
        modifier = Modifier.testTag("habit_card_${item.habit.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isDone) colors.ink else colors.paper)
                        .border(
                            width = InkTheme.spacing.strokeStrong,
                            color = colors.borderStrong,
                            shape = CircleShape
                        )
                        .clickable(onClick = onToggleCheck)
                        .testTag("habit_check_${item.habit.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Sesión completada",
                            tint = colors.paper,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InkBadge(text = item.habit.categoryName, inverted = false)
                        if (isExercise && zone != BodyZone.GENERAL) {
                            InkBadge(text = zone.shortLabel, inverted = false)
                        }
                        if (isDone) {
                            InkBadge(
                                text = stringResource(R.string.habit_completed_badge),
                                inverted = true
                            )
                        } else if (!item.isScheduledToday) {
                            InkBadge(text = "Opcional", inverted = false)
                        }
                        if (isDoubleEffort) {
                            InkBadge(text = "×2 BOOST", inverted = true)
                        }
                    }

                    Text(
                        text = item.habit.title,
                        style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (item.habit.notes.isNotBlank() || hasImage) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shapes.control())
                                .clickable(onClick = onOpenGuide)
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasImage) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(shapes.control())
                                        .border(InkTheme.spacing.strokeDefault, colors.borderStrong, shapes.control())
                                ) {
                                    HabitImageView(
                                        imagePath = item.habit.imagePath,
                                        contentDescription = "Imagen de ${item.habit.title}",
                                        maxDimension = 256,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            if (item.habit.notes.isNotBlank()) {
                                Text(
                                    text = item.habit.notes,
                                    style = InkTheme.typography.subtitle,
                                    color = colors.inkMuted,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Text(
                                    text = "Toca para ver la imagen explicativa",
                                    style = InkTheme.typography.caption,
                                    color = colors.inkMuted,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            if (todayLog != null) {
                InkDashedDivider(alpha = 0.45f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (todayLog.comment.isNotBlank()) "«${todayLog.comment}»" else "Sesión registrada (+${todayLog.xpEarned} $xpUnit)",
                        style = InkTheme.typography.subtitle,
                        color = if (todayLog.comment.isNotBlank()) colors.ink else colors.inkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    InkBadge(
                        text = EffortLevel.fromValue(todayLog.effortLevel).label,
                        inverted = false
                    )
                }
            }

            InkHairlineDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quick 1-tap Double Effort (×2 XP boost) toggle
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(shapes.control())
                            .clickable(onClick = onToggleDoubleEffort)
                            .padding(vertical = 6.dp)
                            .testTag("habit_double_effort_${item.habit.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(shapes.control())
                                .background(if (isDoubleEffort) colors.ink else colors.paper, shapes.control())
                                .border(
                                    width = if (isDoubleEffort) InkTheme.spacing.strokeStrong else InkTheme.spacing.strokeDefault,
                                    color = colors.borderStrong,
                                    shape = shapes.control()
                                )
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Doble esfuerzo por 2",
                                tint = if (isDoubleEffort) colors.paper else colors.ink,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "×2",
                                style = InkTheme.typography.button.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (isDoubleEffort) colors.paper else colors.ink
                            )
                        }
                    }

                    if (hasGuide) {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(shapes.control())
                                .clickable(onClick = onOpenGuide)
                                .padding(horizontal = 8.dp)
                                .testTag("habit_guide_${item.habit.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Guía",
                                style = InkTheme.typography.button,
                                color = colors.ink
                            )
                        }
                    }

                    if (hasSermefLink) {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(shapes.control())
                                .clickable(onClick = onOpenVideo)
                                .padding(horizontal = 8.dp)
                                .testTag("habit_video_${item.habit.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.habit_watch_video),
                                style = InkTheme.typography.button,
                                color = colors.ink
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(shapes.control())
                            .clickable(onClick = onComment)
                            .padding(horizontal = 8.dp)
                            .testTag("habit_comment_${item.habit.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Comment,
                            contentDescription = null,
                            tint = colors.ink,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.habit_comment_action),
                            style = InkTheme.typography.button,
                            color = colors.ink
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    InkIconButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.habit_edit_action),
                        bordered = false,
                        onClick = onEdit,
                        modifier = Modifier.testTag("habit_edit_${item.habit.id}")
                    )
                    InkIconButton(
                        icon = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.habit_delete_action),
                        bordered = false,
                        onClick = onDelete,
                        modifier = Modifier.testTag("habit_delete_${item.habit.id}")
                    )
                }
            }
        }
    }
}
