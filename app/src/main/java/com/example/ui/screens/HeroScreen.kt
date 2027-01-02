package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AchievementRuleEntity
import com.example.data.local.PreferencesRepository
import com.example.data.model.CharacterProgress
import com.example.data.model.CharacterQuotes
import com.example.data.model.EvaluatedAchievement
import com.example.data.model.UniverseCharacter
import com.example.data.model.UniverseTheme
import com.example.data.repository.GamificationEngine
import com.example.data.repository.TimeModePlan
import com.example.designsystem.InkBadge
import com.example.designsystem.InkCard
import com.example.designsystem.InkDashedDivider
import com.example.designsystem.InkFilterChip
import com.example.designsystem.InkHairlineDivider
import com.example.designsystem.InkIconButton
import com.example.designsystem.InkOutlinedButton
import com.example.designsystem.InkPageHeader
import com.example.designsystem.InkSectionHeader
import com.example.designsystem.InkTheme
import com.example.designsystem.InkToggleSwitch
import com.example.ui.components.PixelAchievementIcon
import com.example.ui.components.PixelCharacterSprite
import com.example.ui.theme.CharacterCardPalettes
import com.example.ui.theme.LocalCharacterCardColors
import com.example.ui.theme.PixelFontFamily
import com.example.ui.viewmodel.MainUiState

@Composable
fun HeroScreen(
    uiState: MainUiState,
    onSelectUniverse: (UniverseTheme) -> Unit,
    onSelectCharacter: (UniverseCharacter) -> Unit,
    onSelectTimeModeDays: (Int) -> Unit,
    onExportProgressClick: () -> Unit,
    onOpenResetDialog: () -> Unit,
    onAddAchievementClick: () -> Unit,
    onEditAchievementClick: (AchievementRuleEntity) -> Unit,
    onToggleAchievementEnabled: (AchievementRuleEntity) -> Unit,
    onDeleteAchievementClick: (AchievementRuleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InkTheme.colors
    val spacing = InkTheme.spacing
    val progress = uiState.heroProgress
    val currentStage = progress.evolutionStage
    val activeUniverseMaxed = progress.maxedCountFor(uiState.universe)
    val activeUniverseTotal = uiState.universe.characters.size
    val activeUniverseComplete = activeUniverseMaxed >= activeUniverseTotal

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        InkPageHeader(
            title = stringResource(R.string.nav_hero),
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InkBadge(
                        text = if (progress.isMaxLevel) "LVL ${progress.level} MAX" else "LVL ${progress.level}",
                        inverted = true
                    )
                    InkIconButton(
                        icon = Icons.Rounded.RestartAlt,
                        contentDescription = "Exportar o reiniciar progreso",
                        bordered = true,
                        onClick = onOpenResetDialog,
                        modifier = Modifier.testTag("hero_open_reset_icon")
                    )
                }
            }
        )
        InkHairlineDivider()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = spacing.screenHorizontal,
                end = spacing.screenHorizontal,
                top = 14.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Color exception: Character Stage Card
            item(key = "hero_stage") {
                HeroStageCard(uiState = uiState)
            }

            // 4-stage level evolution strip (Color on character cards)
            item(key = "evolution_strip") {
                CharacterEvolutionStrip(
                    character = uiState.selectedCharacter,
                    currentLevel = progress.level,
                    currentStage = currentStage
                )
            }

            // Personalized character quotes (Intro + 7 level quotes, pure monochrome Ink)
            item(key = "character_quotes_card") {
                CharacterLevelQuotesCard(
                    character = uiState.selectedCharacter,
                    currentLevel = progress.level
                )
            }

            // Time Mode (30 / 45 / 60 days or Free mode, pure monochrome Ink)
            item(key = "time_mode_card") {
                TimeModeSelectorCard(
                    plan = uiState.timeModePlan,
                    xpUnit = uiState.universe.xpUnit,
                    onSelectDays = onSelectTimeModeDays
                )
            }

            // 7 interchangeable universes
            item(key = "themes_header") {
                Column {
                    InkSectionHeader(
                        title = stringResource(R.string.hero_theme_picker),
                        horizontalPadding = 0.dp
                    )
                    Text(
                        text = "${UniverseTheme.entries.size} universos intercambiables en 16 bits · Cada personaje sube su propio nivel",
                        style = InkTheme.typography.caption,
                        color = colors.inkMuted
                    )
                }
            }

            item(key = "themes_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UniverseTheme.entries.forEach { theme ->
                        val previewChar = uiState.selectedCharactersByUniverse[theme] ?: theme.characterById(null)
                        val previewProgress = progress.progressFor(previewChar)
                        val maxedInTheme = progress.maxedCountFor(theme)
                        UniversePickerCard(
                            theme = theme,
                            previewCharacter = previewChar,
                            stage = previewProgress.evolutionStage,
                            maxedCount = maxedInTheme,
                            totalCount = theme.characters.size,
                            isSelected = uiState.universe == theme,
                            onSelect = { onSelectUniverse(theme) }
                        )
                    }
                }
            }

            // Character selector & Theme Mastery tracker
            item(key = "characters_header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InkSectionHeader(
                        title = "Personajes · ${uiState.universe.shortName}",
                        horizontalPadding = 0.dp
                    )
                    ThemeMasteryCard(
                        universe = uiState.universe,
                        maxedCount = activeUniverseMaxed,
                        totalCount = activeUniverseTotal,
                        isComplete = activeUniverseComplete
                    )
                }
            }

            val characterRows = uiState.universe.characters.chunked(3)
            items(
                items = characterRows,
                key = { row -> "chars_${uiState.universe.name}_${row.joinToString("_") { it.id }}" }
            ) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { character ->
                        val charProgress = progress.progressFor(character)
                        CharacterPickerCard(
                            character = character,
                            characterProgress = charProgress,
                            isSelected = uiState.selectedCharacter.id == character.id,
                            onSelect = { onSelectCharacter(character) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Configurable Unlockable Achievements (Pure monochrome Ink)
            item(key = "achievements_header") {
                val enabledRules = uiState.achievements.filter { it.rule.isEnabled }
                val unlockedCount = enabledRules.count { it.isUnlocked }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InkSectionHeader(
                            title = "${stringResource(R.string.hero_achievements)} ($unlockedCount/${enabledRules.size})",
                            horizontalPadding = 0.dp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        InkOutlinedButton(
                            text = "Nuevo",
                            icon = Icons.Rounded.Add,
                            onClick = onAddAchievementClick,
                            modifier = Modifier.testTag("add_achievement_button")
                        )
                    }
                    Text(
                        text = "Configurables: rachas, doble esfuerzo (×2), sesiones, notas y dominio de tema",
                        style = InkTheme.typography.caption,
                        color = colors.inkMuted
                    )
                }
            }

            if (uiState.achievements.isEmpty()) {
                item(key = "achievements_empty") {
                    InkCard(contentPadding = 16.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Aún no tienes logros configurados",
                                style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                                color = colors.ink
                            )
                            Text(
                                text = "Crea tus propios retos de racha, doble esfuerzo o dominio de tema.",
                                style = InkTheme.typography.caption,
                                color = colors.inkMuted,
                                textAlign = TextAlign.Center
                            )
                            InkOutlinedButton(
                                text = "Crear primer logro",
                                icon = Icons.Rounded.Add,
                                onClick = onAddAchievementClick
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.achievements,
                    key = { it.rule.id }
                ) { evaluated ->
                    AchievementRuleRowCard(
                        item = evaluated,
                        activeCharacter = uiState.selectedCharacter,
                        characterLevel = progress.level,
                        onToggleEnabled = { onToggleAchievementEnabled(evaluated.rule) },
                        onEdit = { onEditAchievementClick(evaluated.rule) },
                        onDelete = { onDeleteAchievementClick(evaluated.rule) }
                    )
                }
            }

            // Export plain text & selective/total reset card (Monochrome Ink)
            item(key = "data_and_reset_card") {
                DataAndResetCard(
                    onExport = onExportProgressClick,
                    onOpenReset = onOpenResetDialog
                )
            }
        }
    }
}

@Composable
private fun TimeModeSelectorCard(
    plan: TimeModePlan,
    xpUnit: String,
    onSelectDays: (Int) -> Unit
) {
    val colors = InkTheme.colors
    val options = listOf(
        30 to "30 días",
        45 to "45 días",
        60 to "60 días",
        PreferencesRepository.TIME_MODE_FREE to "Libre"
    )

    InkCard(emphasized = true, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Modo tiempo (Nv. 1 → Nv. ${UniverseTheme.MAX_CHARACTER_LEVEL})",
                        style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink
                    )
                }
                InkBadge(
                    text = "+${plan.baseSessionXp} $xpUnit/ses.",
                    inverted = true
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { (days, label) ->
                    InkFilterChip(
                        label = label,
                        selected = plan.targetDays == days,
                        onClick = { onSelectDays(days) },
                        modifier = Modifier.testTag("time_mode_chip_$days")
                    )
                }
            }

            InkDashedDivider(alpha = 0.45f)

            val summaryText = if (plan.isTimeMode) {
                if (plan.activeHabitsCount > 0) {
                    "Meta: ${plan.targetDays} días (${GamificationEngine.MAX_LEVEL_TOTAL_XP} $xpUnit). Con ${plan.activeHabitsCount} hábito(s) activo(s) (${plan.weeklySessions} ses./sem), cada sesión otorga ${plan.baseSessionXp} $xpUnit enteros (~${plan.estimatedDaysToMax} días cumpliendo todo). Si añades o quitas hábitos, se recalcula solo."
                } else {
                    "Meta: ${plan.targetDays} días (${GamificationEngine.MAX_LEVEL_TOTAL_XP} $xpUnit). Crea hábitos activos para ajustar automáticamente los $xpUnit enteros por sesión (base estimada: ${plan.baseSessionXp} $xpUnit/sesión)."
                }
            } else {
                "Modo libre: cada sesión otorga 25 $xpUnit base (+10 comentario, +5 intenso, ×2 doble esfuerzo)."
            }
            Text(
                text = summaryText,
                style = InkTheme.typography.caption,
                color = colors.inkMuted
            )
        }
    }
}

@Composable
private fun DataAndResetCard(
    onExport: () -> Unit,
    onOpenReset: () -> Unit
) {
    val colors = InkTheme.colors
    InkCard(contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "COPIA DE SEGURIDAD Y REINICIO",
                style = InkTheme.typography.sectionHeader,
                color = colors.inkSecondary
            )
            Text(
                text = "Exporta tus progresos en texto plano (.md) legible en cualquier editor o reinicia un hábito, un personaje o la app completa.",
                style = InkTheme.typography.caption,
                color = colors.inkMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InkOutlinedButton(
                    text = "Exportar .md",
                    icon = Icons.Rounded.Download,
                    onClick = onExport,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_export_markdown_button")
                )
                InkOutlinedButton(
                    text = "Reiniciar...",
                    icon = Icons.Rounded.RestartAlt,
                    onClick = onOpenReset,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_open_reset_button")
                )
            }
        }
    }
}

@Composable
private fun CharacterLevelQuotesCard(
    character: UniverseCharacter,
    currentLevel: Int
) {
    val colors = InkTheme.colors
    val quoteSet = CharacterQuotes.forCharacter(character)
    val unlockedCount = currentLevel.coerceIn(1, UniverseTheme.MAX_CHARACTER_LEVEL)

    InkCard(contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Frases de ${character.displayName}",
                    style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink
                )
                InkBadge(
                    text = "$unlockedCount/${UniverseTheme.MAX_CHARACTER_LEVEL}",
                    inverted = false
                )
            }

            // Intro presentation quote
            Text(
                text = "Presentación: «${quoteSet.introQuote}»",
                style = InkTheme.typography.caption.copy(fontStyle = FontStyle.Italic),
                color = colors.inkSecondary
            )

            InkDashedDivider(alpha = 0.45f)

            // 7 level quotes (Nv. 1 .. Nv. 7)
            for (lvl in 1..UniverseTheme.MAX_CHARACTER_LEVEL) {
                val isUnlocked = currentLevel >= lvl
                val isCurrent = currentLevel.coerceAtMost(UniverseTheme.MAX_CHARACTER_LEVEL) == lvl
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InkBadge(
                        text = if (lvl == UniverseTheme.MAX_CHARACTER_LEVEL) "NV.$lvl MAX" else "NV.$lvl",
                        inverted = isCurrent
                    )
                    if (isUnlocked) {
                        Text(
                            text = "«${quoteSet.quoteForLevel(lvl)}»",
                            style = InkTheme.typography.caption.copy(
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                fontStyle = FontStyle.Italic
                            ),
                            color = if (isCurrent) colors.ink else colors.inkSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Bloqueada",
                                tint = colors.inkDisabled,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Se desbloquea al llegar al nivel $lvl",
                                style = InkTheme.typography.caption,
                                color = colors.inkDisabled
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeMasteryCard(
    universe: UniverseTheme,
    maxedCount: Int,
    totalCount: Int,
    isComplete: Boolean
) {
    val colors = InkTheme.colors
    val fraction = if (totalCount <= 0) 0f else (maxedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    InkCard(emphasized = isComplete, contentPadding = 12.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dominio de ${universe.shortName}",
                    style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink
                )
                InkBadge(
                    text = if (isComplete) "TEMA COMPLETO" else "$maxedCount / $totalCount al Nv. ${UniverseTheme.MAX_CHARACTER_LEVEL}",
                    inverted = isComplete
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(colors.hairline)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(6.dp)
                        .background(colors.ink, RoundedCornerShape(3.dp))
                )
            }
            Text(
                text = if (isComplete) {
                    "¡Has llevado a todos los personajes de ${universe.shortName} al nivel máximo!"
                } else {
                    "Lleva a todos los personajes de este tema al Nv. ${UniverseTheme.MAX_CHARACTER_LEVEL} para desbloquear el logro de dominio."
                },
                style = InkTheme.typography.caption,
                color = colors.inkMuted
            )
        }
    }
}

@Composable
private fun HeroStageCard(uiState: MainUiState) {
    val inkColors = InkTheme.colors
    val cardColors = LocalCharacterCardColors.current
    val shapes = InkTheme.shapes
    val progress = uiState.heroProgress
    val character = uiState.selectedCharacter
    val activeQuote = CharacterQuotes.levelQuoteFor(character, progress.level)

    val containerShape = shapes.container()
    val badgeShape = shapes.badge()
    val spriteFrameShape = shapes.control(roundedRadius = 12.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(cardColors.cardTint, containerShape)
            .border(InkTheme.spacing.strokeStrong, cardColors.accent, containerShape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(cardColors.badgeBg, badgeShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "NIVEL ${progress.level}",
                        fontFamily = PixelFontFamily,
                        fontSize = 10.sp,
                        color = cardColors.badgeFg
                    )
                }
                if (progress.isMaxLevel) {
                    InkBadge(text = "MAX", inverted = true)
                }
            }
            Box(
                modifier = Modifier
                    .border(InkTheme.spacing.strokeDefault, cardColors.secondary, badgeShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = UniverseTheme.stageLabels[progress.evolutionStage].uppercase(),
                    style = InkTheme.typography.badge,
                    color = cardColors.secondary
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(spriteFrameShape)
                .background(cardColors.spriteFrameBg, spriteFrameShape)
                .border(InkTheme.spacing.strokeDefault, cardColors.accent.copy(alpha = 0.55f), spriteFrameShape)
                .padding(horizontal = 24.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            PixelCharacterSprite(
                character = character,
                stage = progress.evolutionStage,
                size = 120.dp,
                celebrating = uiState.isCelebrating
            )
        }

        Text(
            text = character.displayName,
            style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
            color = inkColors.ink
        )
        Text(
            text = "${uiState.universe.rankForLevel(progress.level)} · ${uiState.universe.displayName}",
            style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
            color = cardColors.accent,
            textAlign = TextAlign.Center
        )
        Text(
            text = "«$activeQuote»",
            style = InkTheme.typography.caption.copy(fontStyle = FontStyle.Italic),
            color = inkColors.inkSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))
        RetroSegmentedXpBar(
            fraction = if (progress.isMaxLevel) 1f else progress.levelFraction,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (progress.isMaxLevel) {
                    "¡Nivel máximo alcanzado!"
                } else {
                    "${progress.xpInCurrentLevel} / ${progress.xpForNextLevel} ${uiState.universe.xpUnit}"
                },
                style = InkTheme.typography.caption,
                color = inkColors.inkMuted
            )
            Text(
                text = "${progress.totalXp} ${uiState.universe.xpUnit} · Global ${progress.globalTotalXp}",
                style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                color = cardColors.accent
            )
        }
    }
}

@Composable
private fun CharacterEvolutionStrip(
    character: UniverseCharacter,
    currentLevel: Int,
    currentStage: Int
) {
    val inkColors = InkTheme.colors
    val cardColors = LocalCharacterCardColors.current
    val shapes = InkTheme.shapes
    val stageShape = shapes.control(roundedRadius = 10.dp)

    InkCard(contentPadding = 14.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Evolución de ${character.displayName}",
                    style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                    color = inkColors.ink
                )
                InkBadge(text = "Fase ${currentStage + 1}/4", inverted = false)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (stage in 0..3) {
                    val minLevel = UniverseTheme.stageMinLevels[stage]
                    val isUnlocked = currentLevel >= minLevel
                    val isCurrent = stage == currentStage
                    val cellBg = if (isCurrent) cardColors.cardTint else inkColors.paper
                    val cellBorder = when {
                        isCurrent -> cardColors.accent
                        isUnlocked -> cardColors.accent.copy(alpha = 0.5f)
                        else -> inkColors.hairline
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(stageShape)
                            .background(cellBg, stageShape)
                            .border(
                                width = if (isCurrent) InkTheme.spacing.strokeStrong else InkTheme.spacing.strokeDefault,
                                color = cellBorder,
                                shape = stageShape
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PixelCharacterSprite(
                                character = character,
                                stage = stage,
                                size = 54.dp,
                                celebrating = false,
                                animateBounce = isCurrent,
                                locked = !isUnlocked
                            )
                            if (!isUnlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Desbloqueado en nivel $minLevel",
                                    tint = inkColors.ink,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                        Text(
                            text = if (minLevel >= UniverseTheme.MAX_CHARACTER_LEVEL) "Nv. $minLevel MAX" else "Nv. $minLevel+",
                            style = InkTheme.typography.caption.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isCurrent) cardColors.accent else inkColors.inkMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UniversePickerCard(
    theme: UniverseTheme,
    previewCharacter: UniverseCharacter,
    stage: Int,
    maxedCount: Int,
    totalCount: Int,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val inkColors = InkTheme.colors
    val themeCardColors = CharacterCardPalettes.forTheme(theme, inkColors.isDark)
    val shape = InkTheme.shapes.container()
    val isMastered = maxedCount >= totalCount

    Column(
        modifier = Modifier
            .width(142.dp)
            .clip(shape)
            .background(themeCardColors.cardTint, shape)
            .border(
                width = if (isSelected) 2.dp else InkTheme.spacing.strokeDefault,
                color = if (isSelected) themeCardColors.accent else inkColors.border,
                shape = shape
            )
            .clickable(onClick = onSelect)
            .padding(12.dp)
            .testTag("universe_card_${theme.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            PixelCharacterSprite(
                character = previewCharacter,
                stage = stage,
                size = 62.dp,
                celebrating = false,
                animateBounce = isSelected,
                modifier = Modifier.align(Alignment.Center)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Universo activo",
                    tint = themeCardColors.accent,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                )
            }
        }

        Text(
            text = theme.shortName,
            style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.Bold),
            color = inkColors.ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = if (isMastered) "★ $maxedCount/$totalCount MAX" else "$maxedCount/$totalCount al MAX",
            style = InkTheme.typography.caption.copy(
                fontWeight = if (isMastered) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isMastered) themeCardColors.accent else inkColors.inkMuted,
            maxLines = 1
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 18.dp, height = 5.dp)
                    .background(themeCardColors.accent, RoundedCornerShape(3.dp))
            )
            Box(
                modifier = Modifier
                    .size(width = 18.dp, height = 5.dp)
                    .background(themeCardColors.secondary, RoundedCornerShape(3.dp))
            )
        }

        Box(
            modifier = Modifier
                .background(
                    if (isSelected) themeCardColors.badgeBg else inkColors.paper,
                    InkTheme.shapes.badge()
                )
                .border(
                    width = InkTheme.spacing.strokeDefault,
                    color = if (isSelected) themeCardColors.badgeBg else inkColors.border,
                    shape = InkTheme.shapes.badge()
                )
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (isSelected) "ACTIVO" else "ELEGIR",
                style = InkTheme.typography.badge,
                color = if (isSelected) themeCardColors.badgeFg else inkColors.ink
            )
        }
    }
}

@Composable
private fun CharacterPickerCard(
    character: UniverseCharacter,
    characterProgress: CharacterProgress,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inkColors = InkTheme.colors
    val cardColors = LocalCharacterCardColors.current
    val shape = InkTheme.shapes.container()
    val badgeShape = InkTheme.shapes.badge()

    Column(
        modifier = modifier
            .clip(shape)
            .background(if (isSelected) cardColors.cardTint else inkColors.paper, shape)
            .border(
                width = if (isSelected) 2.dp else InkTheme.spacing.strokeDefault,
                color = if (isSelected) cardColors.accent else inkColors.border,
                shape = shape
            )
            .clickable(onClick = onSelect)
            .padding(horizontal = 6.dp, vertical = 10.dp)
            .testTag("character_card_${character.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            PixelCharacterSprite(
                character = character,
                stage = characterProgress.evolutionStage,
                size = 62.dp,
                celebrating = false,
                animateBounce = isSelected,
                modifier = Modifier.align(Alignment.Center)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Personaje elegido",
                    tint = cardColors.accent,
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd)
                )
            }
        }
        Text(
            text = character.displayName,
            style = InkTheme.typography.caption.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (isSelected) cardColors.accent else inkColors.ink,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .background(
                    if (characterProgress.isMaxLevel) cardColors.badgeBg else inkColors.paper,
                    badgeShape
                )
                .border(
                    width = InkTheme.spacing.strokeDefault,
                    color = if (characterProgress.isMaxLevel) cardColors.badgeBg else inkColors.hairline,
                    shape = badgeShape
                )
                .padding(horizontal = 6.dp, vertical = 1.dp)
        ) {
            Text(
                text = if (characterProgress.isMaxLevel) "MAX" else "Nv. ${characterProgress.level}",
                style = InkTheme.typography.caption.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (characterProgress.isMaxLevel) cardColors.badgeFg else inkColors.inkMuted
            )
        }
    }
}

@Composable
private fun AchievementRuleRowCard(
    item: EvaluatedAchievement,
    activeCharacter: UniverseCharacter,
    characterLevel: Int,
    onToggleEnabled: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes
    val enabled = item.rule.isEnabled
    val unlocked = item.isUnlocked && enabled

    InkCard(
        emphasized = unlocked,
        contentPadding = 12.dp,
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.58f)
            .testTag("achievement_card_${item.rule.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(shapes.iconFrame())
                        .background(if (unlocked) colors.ink else colors.paper, shapes.iconFrame())
                        .border(
                            width = InkTheme.spacing.strokeDefault,
                            color = if (unlocked) colors.ink else colors.hairline,
                            shape = shapes.iconFrame()
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    PixelAchievementIcon(
                        iconKey = item.metric.iconKey,
                        tint = if (unlocked) colors.paper else colors.inkDisabled,
                        unlocked = unlocked,
                        size = 24.dp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.rule.title,
                        style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                        color = if (unlocked) colors.ink else colors.inkSecondary
                    )
                    Text(
                        text = item.requirementText,
                        style = InkTheme.typography.caption,
                        color = colors.inkMuted
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                when {
                    !enabled -> InkBadge(text = "OFF", inverted = false)
                    unlocked -> InkBadge(text = "OK", inverted = true)
                    else -> Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Bloqueado",
                        tint = colors.inkDisabled,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (unlocked) {
                val levelQuote = CharacterQuotes.levelQuoteFor(activeCharacter, characterLevel)
                Text(
                    text = "«$levelQuote» — ${activeCharacter.displayName} (Nv. $characterLevel)",
                    style = InkTheme.typography.caption.copy(fontStyle = FontStyle.Italic),
                    color = colors.inkSecondary
                )
            }

            // Progress bar & numeric progress (Monochrome Ink)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colors.hairline)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(item.progressFraction)
                            .height(6.dp)
                            .background(if (enabled) colors.ink else colors.inkMuted, RoundedCornerShape(3.dp))
                    )
                }
                Text(
                    text = "${item.currentValue.coerceAtMost(item.rule.targetValue)} / ${item.rule.targetValue}",
                    style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                    color = colors.inkSecondary
                )
            }

            InkHairlineDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    InkToggleSwitch(
                        checked = enabled,
                        onCheckedChange = { onToggleEnabled() },
                        modifier = Modifier.testTag("achievement_toggle_${item.rule.id}")
                    )
                    Text(
                        text = if (enabled) "Activo" else "Desactivado",
                        style = InkTheme.typography.caption,
                        color = colors.inkMuted
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    InkIconButton(
                        icon = Icons.Rounded.Edit,
                        contentDescription = "Editar logro",
                        bordered = false,
                        onClick = onEdit,
                        modifier = Modifier.testTag("achievement_edit_${item.rule.id}")
                    )
                    InkIconButton(
                        icon = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar logro",
                        bordered = false,
                        onClick = onDelete,
                        modifier = Modifier.testTag("achievement_delete_${item.rule.id}")
                    )
                }
            }
        }
    }
}
