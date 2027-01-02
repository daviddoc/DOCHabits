package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.DateUtils
import com.example.data.model.BodyZone
import com.example.data.model.DailyActivityCell
import com.example.data.model.EffortLevel
import com.example.data.model.WeeklyEffortPoint
import com.example.designsystem.InkBadge
import com.example.designsystem.InkCard
import com.example.designsystem.InkFilterChip
import com.example.designsystem.InkHairlineDivider
import com.example.designsystem.InkOutlinedButton
import com.example.designsystem.InkPageHeader
import com.example.designsystem.InkSectionHeader
import com.example.designsystem.InkTheme
import com.example.ui.theme.LocalCalendarColors
import com.example.ui.viewmodel.JournalEntry
import com.example.ui.viewmodel.MainUiState

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    onSelectHabitFilter: (Long?) -> Unit,
    onToggleHeatmapDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = InkTheme.colors
    val spacing = InkTheme.spacing
    val progress = uiState.heroProgress

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
    ) {
        InkPageHeader(title = stringResource(R.string.progress_title))
        Text(
            text = "Calendario de actividad, rachas, adherencia y evolución del esfuerzo",
            style = InkTheme.typography.subtitle,
            color = colors.inkMuted,
            modifier = Modifier.padding(horizontal = spacing.screenHorizontal)
        )
        Spacer(modifier = Modifier.height(8.dp))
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
            if (uiState.habits.isNotEmpty()) {
                item(key = "habit_filter_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InkFilterChip(
                            label = stringResource(R.string.progress_all_habits),
                            selected = uiState.selectedStatsHabitId == null,
                            onClick = { onSelectHabitFilter(null) },
                            modifier = Modifier.testTag("stats_filter_all")
                        )
                        uiState.habits.forEach { habit ->
                            InkFilterChip(
                                label = if (habit.isArchived) "${habit.title} (Arch.)" else habit.title,
                                selected = uiState.selectedStatsHabitId == habit.id,
                                onClick = { onSelectHabitFilter(habit.id) }
                            )
                        }
                    }
                }
            }

            // 2x2 Key Metrics Grid (Monochrome Ink)
            item(key = "metrics_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricStatCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            label = stringResource(R.string.stat_streak),
                            value = "${progress.currentStreak}d",
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatCard(
                            icon = Icons.Rounded.EmojiEvents,
                            label = stringResource(R.string.stat_best_streak),
                            value = "${progress.bestStreak}d",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricStatCard(
                            icon = Icons.Rounded.ShowChart,
                            label = stringResource(R.string.stat_adherence),
                            value = "${progress.adherence30dPercent}%",
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatCard(
                            icon = Icons.Rounded.CheckCircle,
                            label = stringResource(R.string.stat_sessions),
                            value = "${progress.totalSessions}",
                            footnote = if (progress.doubleEffortSessions > 0) "${progress.doubleEffortSessions} con ×2" else null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Color exception #2: Calendar Heatmap, Today Marker, Streaks & ×2 Boosts
            item(key = "heatmap_card") {
                ActivityHeatmapCard(
                    cells = uiState.heatmapCells,
                    todayKey = uiState.todayKey,
                    currentStreak = progress.currentStreak,
                    selectedDateKey = uiState.selectedHeatmapDateKey,
                    onSelectDate = onToggleHeatmapDate
                )
            }

            // 4-Week Effort Evolution Chart (Monochrome Ink)
            item(key = "effort_chart") {
                EffortEvolutionCard(points = uiState.weeklyEffort)
            }

            item(key = "journal_header") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InkSectionHeader(
                        title = stringResource(R.string.progress_journal_title),
                        horizontalPadding = 0.dp
                    )
                    if (uiState.selectedHeatmapDateKey != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val prefix = if (uiState.selectedHeatmapDateKey == uiState.todayKey) "Hoy · " else "Día: "
                            Text(
                                text = "$prefix${DateUtils.formatDisplayFull(uiState.selectedHeatmapDateKey)}",
                                style = InkTheme.typography.subtitle.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.ink,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            InkOutlinedButton(
                                text = "Ver todos",
                                onClick = { onToggleHeatmapDate(uiState.selectedHeatmapDateKey) }
                            )
                        }
                    }
                }
            }

            if (uiState.journalEntries.isEmpty()) {
                item(key = "journal_empty") {
                    InkCard(contentPadding = 16.dp) {
                        Text(
                            text = if (uiState.selectedHeatmapDateKey != null) {
                                "No hay sesiones registradas en este día."
                            } else {
                                "Cuando completes tus hábitos y escribas comentarios, aparecerán aquí ordenados cronológicamente."
                            },
                            style = InkTheme.typography.subtitle,
                            color = colors.inkMuted
                        )
                    }
                }
            } else {
                items(
                    items = uiState.journalEntries,
                    key = { it.log.id }
                ) { entry ->
                    JournalEntryCard(entry = entry, xpUnit = uiState.universe.xpUnit)
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    footnote: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = InkTheme.colors
    InkCard(
        contentPadding = 14.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.inkSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label.uppercase(),
                style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                color = colors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = value,
                style = InkTheme.typography.display,
                color = colors.ink
            )
            if (!footnote.isNullOrBlank()) {
                Text(
                    text = footnote,
                    style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                    color = colors.inkMuted,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun ActivityHeatmapCard(
    cells: List<DailyActivityCell>,
    todayKey: String,
    currentStreak: Int,
    selectedDateKey: String?,
    onSelectDate: (String) -> Unit
) {
    val colors = InkTheme.colors
    val calColors = LocalCalendarColors.current
    val shapes = InkTheme.shapes

    // Identify cells belonging to any consecutive streak of 2+ active days
    val streakDateKeys = remember(cells) {
        val result = mutableSetOf<String>()
        var runStart = -1
        for (i in cells.indices) {
            if (cells[i].completedCount > 0) {
                if (runStart == -1) runStart = i
            } else {
                if (runStart != -1 && i - runStart >= 2) {
                    for (j in runStart until i) result.add(cells[j].dateKey)
                }
                runStart = -1
            }
        }
        if (runStart != -1 && cells.size - runStart >= 2) {
            for (j in runStart until cells.size) result.add(cells[j].dateKey)
        }
        result
    }

    InkCard(emphasized = true, contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.progress_heatmap_title),
                            style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                            color = colors.ink
                        )
                        Text(
                            text = "Hoy: ${DateUtils.formatDisplayShort(todayKey)} · Toca un día para filtrar",
                            style = InkTheme.typography.caption,
                            color = colors.inkMuted
                        )
                    }
                }

                if (currentStreak > 0) {
                    Row(
                        modifier = Modifier
                            .clip(shapes.badge())
                            .background(calColors.streakBadgeBg, shapes.badge())
                            .border(InkTheme.spacing.strokeDefault, calColors.streakAccent, shapes.badge())
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = calColors.streakAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${currentStreak}d",
                            style = InkTheme.typography.badge,
                            color = calColors.streakBadgeFg
                        )
                    }
                }
            }

            // 4 rows x 7 columns with semantic intensity colors, special TODAY highlight, streak & ×2 markers
            val rows = cells.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { weekRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekRow.forEach { cell ->
                            val isSelected = selectedDateKey == cell.dateKey
                            val isInStreak = cell.dateKey in streakDateKeys
                            val hasDouble = cell.doubleEffortCount > 0
                            val (bgColor, fgColor) = when {
                                cell.completedCount == 0 && cell.isToday -> calColors.todayAccent.copy(alpha = 0.16f) to calColors.todayAccent
                                cell.completedCount == 0 -> calColors.emptyBg to colors.inkMuted
                                cell.completionRatio < 0.45f -> calColors.lowBg to calColors.lowFg
                                cell.completionRatio < 0.85f -> calColors.midBg to calColors.midFg
                                else -> calColors.fullBg to calColors.fullFg
                            }
                            val borderColor = when {
                                isSelected -> colors.ink
                                cell.isToday -> calColors.todayAccent
                                isInStreak -> calColors.streakAccent
                                cell.completedCount > 0 -> bgColor
                                else -> colors.hairline
                            }
                            val borderWidth = when {
                                isSelected -> 2.5.dp
                                cell.isToday -> 2.5.dp
                                isInStreak -> 1.5.dp
                                else -> 0.75.dp
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgColor)
                                    .border(borderWidth, borderColor, RoundedCornerShape(8.dp))
                                    .clickable { onSelectDate(cell.dateKey) }
                                    .testTag(if (cell.isToday) "heatmap_day_today" else "heatmap_day_${cell.dateKey}"),
                                contentAlignment = Alignment.Center
                            ) {
                                // Top bar strip for Today so it pops unmistakably
                                if (cell.isToday) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .background(calColors.todayAccent)
                                    )
                                }

                                // Double-effort (×2) indicator dot on top-left
                                if (hasDouble) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 4.dp, top = if (cell.isToday) 6.dp else 4.dp)
                                            .size(6.dp)
                                            .background(calColors.doubleEffortAccent, CircleShape)
                                    )
                                }

                                // Streak indicator dot on top-right
                                if (isInStreak) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(end = 4.dp, top = if (cell.isToday) 6.dp else 4.dp)
                                            .size(6.dp)
                                            .background(calColors.streakAccent, CircleShape)
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(top = if (cell.isToday) 3.dp else 0.dp)
                                ) {
                                    Text(
                                        text = cell.dayOfMonth.toString(),
                                        style = InkTheme.typography.caption.copy(
                                            fontWeight = if (cell.isToday) FontWeight.ExtraBold else FontWeight.Bold
                                        ),
                                        color = fgColor
                                    )
                                    when {
                                        cell.isToday -> Text(
                                            text = if (cell.completedCount > 0) "HOY·${cell.completedCount}" else "HOY",
                                            style = InkTheme.typography.caption.copy(
                                                fontSize = 8.sp,
                                                lineHeight = 9.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = if (cell.completedCount > 0) fgColor else calColors.todayAccent,
                                            maxLines = 1
                                        )
                                        cell.completedCount > 0 -> Text(
                                            text = "×${cell.completedCount}",
                                            style = InkTheme.typography.caption,
                                            color = fgColor.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Color legend for calendar intensity, Today, Streaks & Double Effort ×2
            InkHairlineDivider()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendSwatch(color = calColors.emptyBg, border = colors.hairline, label = "0")
                    LegendSwatch(color = calColors.lowBg, border = calColors.lowBg, label = "Bajo")
                    LegendSwatch(color = calColors.midBg, border = calColors.midBg, label = "Medio")
                    LegendSwatch(color = calColors.fullBg, border = calColors.fullBg, label = "100%")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(calColors.todayAccent.copy(alpha = 0.18f))
                                .border(2.dp, calColors.todayAccent, RoundedCornerShape(3.dp))
                        )
                        Text(
                            text = "Hoy",
                            style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.inkSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(calColors.streakAccent, CircleShape)
                        )
                        Text(
                            text = "Racha",
                            style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.inkSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(calColors.doubleEffortAccent, CircleShape)
                        )
                        Text(
                            text = "Doble ×2",
                            style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.inkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendSwatch(
    color: Color,
    border: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .border(0.75.dp, border, RoundedCornerShape(3.dp))
        )
        Text(
            text = label,
            style = InkTheme.typography.caption,
            color = InkTheme.colors.inkMuted
        )
    }
}

@Composable
private fun EffortEvolutionCard(
    points: List<WeeklyEffortPoint>
) {
    val colors = InkTheme.colors

    InkCard(contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.progress_effort_title),
                    style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink
                )
                Text(
                    text = "1 Suave · 3 Intenso",
                    style = InkTheme.typography.caption,
                    color = colors.inkMuted
                )
            }

            if (points.all { it.sessionCount == 0 }) {
                Text(
                    text = "Registra tus primeras sesiones para visualizar la tendencia semanal de esfuerzo y volumen.",
                    style = InkTheme.typography.subtitle,
                    color = colors.inkMuted
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                ) {
                    val leftPad = 14.dp.toPx()
                    val rightPad = 14.dp.toPx()
                    val topPad = 14.dp.toPx()
                    val bottomPad = 12.dp.toPx()
                    val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                    for (lvl in 1..3) {
                        val y = topPad + chartH * (1f - (lvl / 3f))
                        drawLine(
                            color = colors.hairline,
                            start = Offset(leftPad, y),
                            end = Offset(size.width - rightPad, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val maxSessions = (points.maxOfOrNull { it.sessionCount } ?: 1).coerceAtLeast(1)
                    val stepX = if (points.size > 1) chartW / (points.size - 1) else 0f
                    val barW = 20.dp.toPx()

                    val linePoints = mutableListOf<Offset>()
                    points.forEachIndexed { idx, pt ->
                        val cx = leftPad + idx * stepX
                        val barRatio = pt.sessionCount.toFloat() / maxSessions.toFloat()
                        val barH = chartH * 0.65f * barRatio
                        if (barH > 0f) {
                            drawRoundRect(
                                color = colors.ink.copy(alpha = 0.14f),
                                topLeft = Offset(cx - barW / 2f, topPad + chartH - barH),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                        val effortY = if (pt.avgEffort <= 0f) {
                            topPad + chartH
                        } else {
                            topPad + chartH * (1f - (pt.avgEffort.coerceIn(0f, 3f) / 3f))
                        }
                        linePoints += Offset(cx, effortY)
                    }

                    if (linePoints.size >= 2) {
                        val strokePath = Path().apply {
                            moveTo(linePoints.first().x, linePoints.first().y)
                            linePoints.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = strokePath,
                            color = colors.ink,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    linePoints.forEach { pt ->
                        drawCircle(
                            color = colors.paper,
                            radius = 6.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = colors.ink,
                            radius = 4.dp.toPx(),
                            center = pt
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    points.forEach { pt ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = pt.weekLabel,
                                style = InkTheme.typography.caption,
                                color = colors.inkMuted,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${pt.sessionCount} ses.",
                                style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                                color = colors.ink
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntry,
    xpUnit: String
) {
    val colors = InkTheme.colors
    val effort = EffortLevel.fromValue(entry.log.effortLevel)
    InkCard(contentPadding = 14.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = DateUtils.formatDisplayShort(entry.log.dateKey).uppercase(),
                    style = InkTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
                    color = colors.inkSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (entry.isArchivedHabit) {
                        InkBadge(text = "Archivado", inverted = false)
                    }
                    if (entry.log.isDoubleEffort) {
                        InkBadge(text = "×2", inverted = true)
                    }
                    InkBadge(text = effort.label, inverted = false)
                    InkBadge(text = "+${entry.log.xpEarned} $xpUnit", inverted = true)
                }
            }
            val zoneSuffix = if (entry.categoryName.equals("Ejercicio", ignoreCase = true) && entry.bodyZone != BodyZone.GENERAL) {
                " · ${entry.bodyZone.shortLabel}"
            } else {
                ""
            }
            Text(
                text = "${entry.habitTitle} · ${entry.categoryName}$zoneSuffix",
                style = InkTheme.typography.title.copy(fontWeight = FontWeight.Bold),
                color = colors.ink
            )
            Text(
                text = entry.log.comment.ifBlank { "Sesión completada sin comentario." },
                style = InkTheme.typography.subtitle,
                color = if (entry.log.comment.isNotBlank()) colors.ink else colors.inkMuted
            )
        }
    }
}
