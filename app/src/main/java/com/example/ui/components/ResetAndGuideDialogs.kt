package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CATEGORY_EXERCISE
import com.example.data.local.DateUtils
import com.example.data.local.ExerciseHabitEntity
import com.example.data.local.HabitImageStorage
import com.example.data.local.SessionLogEntity
import com.example.data.model.BodyZone
import com.example.data.model.HeroProgress
import com.example.data.model.UniverseCharacter
import com.example.data.model.UniverseTheme
import com.example.designsystem.InkBadge
import com.example.designsystem.InkCard
import com.example.designsystem.InkDashedDivider
import com.example.designsystem.InkDialog
import com.example.designsystem.InkFilterChip
import com.example.designsystem.InkOutlinedButton
import com.example.designsystem.InkPrimaryButton
import com.example.designsystem.InkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HabitImageView(
    imagePath: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    maxDimension: Int = 1080,
    contentScale: ContentScale = ContentScale.Crop
) {
    val colors = InkTheme.colors
    val bitmap by produceState<ImageBitmap?>(initialValue = null, imagePath, maxDimension) {
        value = withContext(Dispatchers.IO) {
            HabitImageStorage.loadImageBitmap(imagePath, maxDimension)
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(colors.paper),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Image,
                contentDescription = contentDescription,
                tint = colors.inkMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private sealed interface ExplanationLine {
    data class Bullet(val marker: String, val text: String) : ExplanationLine
    data class Paragraph(val text: String) : ExplanationLine
}

private fun parseExplanationLines(raw: String): List<ExplanationLine> {
    val numberedRegex = Regex("^(\\d+[.)])\\s+(.*)$")
    val bulletRegex = Regex("^[-*•–—]\\s+(.*)$")
    return raw.lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { line ->
            val numMatch = numberedRegex.matchEntire(line)
            val bulletMatch = bulletRegex.matchEntire(line)
            when {
                numMatch != null -> ExplanationLine.Bullet(numMatch.groupValues[1], numMatch.groupValues[2])
                bulletMatch != null -> ExplanationLine.Bullet("—", bulletMatch.groupValues[1])
                else -> ExplanationLine.Paragraph(line)
            }
        }
}

@Composable
fun HabitGuideDialog(
    habit: ExerciseHabitEntity,
    onOpenVideo: () -> Unit,
    onEdit: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes
    val zone = BodyZone.fromKey(habit.bodyZone)
    val isExercise = habit.categoryName.equals(CATEGORY_EXERCISE, ignoreCase = true)
    val days = remember(habit.scheduledDaysMask) {
        DateUtils.dayLabelsShort
            .filterIndexed { idx, _ -> (habit.scheduledDaysMask and (1 shl idx)) != 0 }
            .joinToString(" · ")
    }
    val parsedLines = remember(habit.notes) { parseExplanationLines(habit.notes) }

    InkDialog(
        title = habit.title,
        onDismissRequest = onDismiss,
        confirmText = stringResource(R.string.action_close),
        confirmTestTag = "habit_guide_close_button",
        onConfirm = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InkBadge(text = habit.categoryName, inverted = true)
                if (isExercise && zone != BodyZone.GENERAL) {
                    InkBadge(text = zone.shortLabel, inverted = false)
                }
                if (days.isNotBlank()) {
                    InkBadge(text = days, inverted = false)
                }
            }

            if (habit.imagePath.isNotBlank()) {
                val frameShape = shapes.container()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp, max = 260.dp)
                        .clip(frameShape)
                        .background(colors.paper, frameShape)
                        .border(InkTheme.spacing.strokeStrong, colors.borderStrong, frameShape)
                        .testTag("habit_guide_image")
                ) {
                    HabitImageView(
                        imagePath = habit.imagePath,
                        contentDescription = "Imagen explicativa de ${habit.title}",
                        maxDimension = 1280,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                }
            }

            if (parsedLines.isNotEmpty()) {
                Text(
                    text = "PASOS Y EXPLICACIÓN",
                    style = InkTheme.typography.sectionHeader,
                    color = colors.inkSecondary
                )
                InkCard(contentPadding = 12.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        parsedLines.forEach { item ->
                            when (item) {
                                is ExplanationLine.Bullet -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .background(colors.ink, shapes.badge())
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = item.marker,
                                                style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                                                color = colors.paper
                                            )
                                        }
                                        Text(
                                            text = item.text,
                                            style = InkTheme.typography.body,
                                            color = colors.ink,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                is ExplanationLine.Paragraph -> {
                                    Text(
                                        text = item.text,
                                        style = InkTheme.typography.body,
                                        color = colors.ink
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (habit.imagePath.isBlank()) {
                InkCard(contentPadding = 12.dp) {
                    Text(
                        text = "Este hábito aún no tiene pasos ni imagen explicativa. Pulsa «Editar» para añadir una guía.",
                        style = InkTheme.typography.subtitle,
                        color = colors.inkMuted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (habit.sermefUrl.isNotBlank()) {
                    InkOutlinedButton(
                        text = stringResource(R.string.habit_watch_video),
                        icon = Icons.Rounded.PlayCircle,
                        onClick = onOpenVideo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("habit_guide_video_button")
                    )
                }
                InkOutlinedButton(
                    text = stringResource(R.string.habit_edit_action),
                    icon = Icons.Rounded.Edit,
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("habit_guide_edit_button")
                )
            }
        }
    }
}

private enum class ResetScope(val label: String, val subtitle: String) {
    HABIT("Un hábito", "Borra solo las sesiones registradas de ese hábito"),
    CHARACTER("Un personaje", "Borra todas las sesiones y XP de ese personaje (vuelve a Nv. 1)"),
    ALL_PROGRESS("Todo el progreso", "Borra sesiones, XP, rachas y logros; mantiene tus hábitos"),
    TOTAL("Reinicio total", "Borra hábitos, imágenes, sesiones, categorías y ajustes")
}

@Composable
fun ResetProgressDialog(
    habits: List<ExerciseHabitEntity>,
    logs: List<SessionLogEntity>,
    activeCharacter: UniverseCharacter,
    heroProgress: HeroProgress,
    onExportPlainText: () -> Unit,
    onResetHabit: (ExerciseHabitEntity) -> Unit,
    onResetCharacter: (UniverseCharacter) -> Unit,
    onResetAllProgress: () -> Unit,
    onResetEverything: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = InkTheme.colors
    val shapes = InkTheme.shapes

    var selectedScope by remember { mutableStateOf(ResetScope.CHARACTER) }
    var selectedHabitId by remember(habits) { mutableStateOf(habits.firstOrNull()?.id) }

    val charactersForReset = remember(activeCharacter, heroProgress) {
        val withXp = UniverseTheme.entries
            .flatMap { it.characters }
            .filter { ch ->
                ch.storageKey == activeCharacter.storageKey || heroProgress.progressFor(ch).totalXp > 0
            }
            .sortedByDescending { ch ->
                if (ch.storageKey == activeCharacter.storageKey) Int.MAX_VALUE
                else heroProgress.progressFor(ch).totalXp
            }
        withXp.ifEmpty { listOf(activeCharacter) }
    }
    var selectedCharacterKey by remember(activeCharacter, charactersForReset) {
        mutableStateOf(activeCharacter.storageKey)
    }
    var awaitingSecondConfirm by remember { mutableStateOf(false) }

    val selectedHabit = habits.firstOrNull { it.id == selectedHabitId }
    val selectedCharacter = charactersForReset.firstOrNull { it.storageKey == selectedCharacterKey }
        ?: activeCharacter

    val canExecute = when (selectedScope) {
        ResetScope.HABIT -> selectedHabit != null
        ResetScope.CHARACTER -> true
        ResetScope.ALL_PROGRESS -> true
        ResetScope.TOTAL -> true
    }

    val summaryWarning = when (selectedScope) {
        ResetScope.HABIT -> {
            val h = selectedHabit
            if (h != null) "Se borrarán las sesiones y comentarios de «${h.title}» (${logs.count { it.habitId == h.id }} sesiones). El hábito seguirá en Hoy."
            else "No tienes hábitos creados todavía."
        }
        ResetScope.CHARACTER -> {
            val cp = heroProgress.progressFor(selectedCharacter)
            "Se borrarán todas las sesiones, XP (${cp.totalXp}) y nivel (Nv. ${cp.level}) de ${selectedCharacter.displayName}. El calendario y la racha se recalcularán sin ellas."
        }
        ResetScope.ALL_PROGRESS ->
            "Se borrarán las ${logs.size} sesiones, XP de todos los personajes, rachas y logros desbloqueados. Tus hábitos seguirán guardados."
        ResetScope.TOTAL ->
            "Se eliminarán TODOS los hábitos (${habits.size}), imágenes explicativas, sesiones (${logs.size}), categorías personalizadas, logros y preferencias."
    }

    InkDialog(
        title = "Reiniciar y exportar",
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 510.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Plain-text Markdown export before resetting
            InkCard(emphasized = true, contentPadding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "COPIA EN TEXTO PLANO (.MD)",
                        style = InkTheme.typography.sectionHeader,
                        color = colors.ink
                    )
                    Text(
                        text = "Exporta tus hábitos, pasos, XP por personaje, rachas y diario en un archivo .md legible en cualquier editor de texto antes de reiniciar.",
                        style = InkTheme.typography.caption,
                        color = colors.inkMuted
                    )
                    InkPrimaryButton(
                        text = "Exportar progreso (.md)",
                        icon = Icons.Rounded.Download,
                        onClick = onExportPlainText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_export_markdown_button")
                    )
                }
            }

            InkDashedDivider(alpha = 0.5f)

            Text(
                text = "¿QUÉ QUIERES REINICIAR?",
                style = InkTheme.typography.sectionHeader,
                color = colors.inkSecondary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ResetScope.entries.forEach { scope ->
                    val isSelected = selectedScope == scope
                    InkCard(
                        inverted = isSelected,
                        emphasized = isSelected,
                        onClick = {
                            selectedScope = scope
                            awaitingSecondConfirm = false
                        },
                        contentPadding = 10.dp,
                        modifier = Modifier.testTag("reset_scope_${scope.name}")
                    ) {
                        Text(
                            text = scope.label,
                            style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) colors.paper else colors.ink
                        )
                        Text(
                            text = scope.subtitle,
                            style = InkTheme.typography.caption,
                            color = if (isSelected) colors.paper.copy(alpha = 0.8f) else colors.inkMuted
                        )
                    }
                }
            }

            if (selectedScope == ResetScope.HABIT) {
                Text(
                    text = "ELIGE EL HÁBITO",
                    style = InkTheme.typography.sectionHeader,
                    color = colors.inkSecondary
                )
                if (habits.isEmpty()) {
                    Text(
                        text = "No hay hábitos disponibles para reiniciar.",
                        style = InkTheme.typography.caption,
                        color = colors.inkMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        habits.forEach { habit ->
                            val count = logs.count { it.habitId == habit.id }
                            val chosen = selectedHabitId == habit.id
                            InkFilterChip(
                                label = "${habit.title} ($count ses.)",
                                selected = chosen,
                                onClick = {
                                    selectedHabitId = habit.id
                                    awaitingSecondConfirm = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reset_pick_habit_${habit.id}")
                            )
                        }
                    }
                }
            }

            if (selectedScope == ResetScope.CHARACTER) {
                Text(
                    text = "ELIGE EL PERSONAJE",
                    style = InkTheme.typography.sectionHeader,
                    color = colors.inkSecondary
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    charactersForReset.forEach { ch ->
                        val cp = heroProgress.progressFor(ch)
                        val chosen = selectedCharacterKey == ch.storageKey
                        InkFilterChip(
                            label = "${ch.displayName} (${ch.universe.shortName}) · Nv. ${cp.level} · ${cp.totalXp} ${ch.universe.xpUnit}",
                            selected = chosen,
                            onClick = {
                                selectedCharacterKey = ch.storageKey
                                awaitingSecondConfirm = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_pick_char_${ch.id}")
                        )
                    }
                }
            }

            // Explicit preview & 2-step confirmation
            InkCard(emphasized = awaitingSecondConfirm, contentPadding = 12.dp) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Text(
                        text = summaryWarning,
                        style = InkTheme.typography.caption,
                        color = colors.ink
                    )
                }
            }

            if (!awaitingSecondConfirm) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InkOutlinedButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    InkPrimaryButton(
                        text = "Reiniciar",
                        icon = Icons.Rounded.RestartAlt,
                        enabled = canExecute,
                        onClick = { awaitingSecondConfirm = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reset_step1_button")
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(shapes.control())
                            .background(colors.error, shapes.control())
                            .clickable {
                                when (selectedScope) {
                                    ResetScope.HABIT -> selectedHabit?.let(onResetHabit)
                                    ResetScope.CHARACTER -> onResetCharacter(selectedCharacter)
                                    ResetScope.ALL_PROGRESS -> onResetAllProgress()
                                    ResetScope.TOTAL -> onResetEverything()
                                }
                                onDismiss()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("reset_confirm_execute_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteForever,
                            contentDescription = null,
                            tint = colors.paper,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sí, borrar ahora",
                            style = InkTheme.typography.button.copy(fontWeight = FontWeight.Bold),
                            color = colors.paper,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InkOutlinedButton(
                        text = "Volver atrás",
                        onClick = { awaitingSecondConfirm = false },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
