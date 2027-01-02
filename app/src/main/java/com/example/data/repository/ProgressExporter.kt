package com.example.data.repository

import com.example.data.local.DateUtils
import com.example.data.local.ExerciseHabitEntity
import com.example.data.local.SessionLogEntity
import com.example.data.model.BodyZone
import com.example.data.model.CharacterQuotes
import com.example.data.model.EffortLevel
import com.example.data.model.EvaluatedAchievement
import com.example.data.model.HeroProgress
import com.example.data.model.UniverseCharacter
import com.example.data.model.UniverseTheme

/**
 * Exports all DOCHabits progress, habits, character levels, achievements, and journal entries
 * into clean, human-readable UTF-8 Markdown (.md) plain text.
 */
object ProgressExporter {

    fun buildPlainTextReport(
        universe: UniverseTheme,
        selectedCharacter: UniverseCharacter,
        heroProgress: HeroProgress,
        timeModePlan: TimeModePlan,
        habits: List<ExerciseHabitEntity>,
        logs: List<SessionLogEntity>,
        achievements: List<EvaluatedAchievement>
    ): String {
        val today = DateUtils.todayKey()
        val habitMap = habits.associateBy { it.id }
        val allCharactersByKey = UniverseTheme.entries
            .flatMap { it.characters }
            .associateBy { it.storageKey }

        return buildString {
            appendLine("# DOCHabits — Copia de progreso")
            appendLine()
            appendLine("- **Fecha de exportación:** ${DateUtils.formatDisplayFull(today)} ($today)")
            appendLine("- **Universo activo:** ${universe.displayName}")
            appendLine("- **Personaje activo:** ${selectedCharacter.displayName} (Nv. ${heroProgress.level}/${UniverseTheme.MAX_CHARACTER_LEVEL} · ${heroProgress.totalXp} ${universe.xpUnit})")
            if (timeModePlan.isTimeMode) {
                appendLine("- **Modo tiempo:** ${timeModePlan.targetDays} días (${timeModePlan.baseSessionXp} ${universe.xpUnit}/sesión · aprox. ${timeModePlan.estimatedDaysToMax} días hasta Nv. ${UniverseTheme.MAX_CHARACTER_LEVEL})")
            } else {
                appendLine("- **Modo tiempo:** Libre (25 ${universe.xpUnit} base/sesión)")
            }
            appendLine()

            appendLine("## Resumen general")
            appendLine()
            appendLine("- **Sesiones totales:** ${heroProgress.totalSessions}")
            appendLine("- **Experiencia global acumulada:** ${heroProgress.globalTotalXp} XP")
            appendLine("- **Racha actual:** ${heroProgress.currentStreak} días")
            appendLine("- **Mejor racha:** ${heroProgress.bestStreak} días")
            appendLine("- **Adherencia (30 días):** ${heroProgress.adherence30dPercent}%")
            appendLine("- **Sesiones con doble esfuerzo (×2):** ${heroProgress.doubleEffortSessions}")
            appendLine("- **Sesiones con comentario:** ${heroProgress.totalComments}")
            appendLine()

            appendLine("## Progreso por personaje")
            appendLine()
            val charactersWithXp = UniverseTheme.entries
                .flatMap { it.characters }
                .map { ch -> ch to heroProgress.progressFor(ch) }
                .filter { (ch, cp) -> cp.totalXp > 0 || ch.storageKey == selectedCharacter.storageKey }
                .sortedByDescending { it.second.totalXp }

            if (charactersWithXp.isEmpty()) {
                appendLine("_Sin progreso de personajes todavía._")
            } else {
                charactersWithXp.forEach { (ch, cp) ->
                    val status = if (cp.isMaxLevel) "NIVEL MÁXIMO" else "${cp.xpInCurrentLevel}/${cp.xpForNextLevel} ${ch.universe.xpUnit} para Nv. ${cp.level + 1}"
                    appendLine("- **${ch.displayName}** (${ch.universe.shortName}) — Nv. ${cp.level}/${UniverseTheme.MAX_CHARACTER_LEVEL} · ${cp.totalXp} ${ch.universe.xpUnit} · $status")
                    appendLine("  - Frase actual: «${CharacterQuotes.levelQuoteFor(ch, cp.level)}»")
                }
            }
            appendLine()

            appendLine("## Hábitos (${habits.size})")
            appendLine()
            if (habits.isEmpty()) {
                appendLine("_Sin hábitos registrados._")
            } else {
                val active = habits.filter { !it.isArchived }
                val archived = habits.filter { it.isArchived }
                if (active.isNotEmpty()) {
                    appendLine("### Activos (${active.size})")
                    appendLine()
                    active.forEach { habit ->
                        appendHabitBlock(habit, logs.count { it.habitId == habit.id })
                    }
                }
                if (archived.isNotEmpty()) {
                    appendLine("### Archivados (${archived.size})")
                    appendLine()
                    archived.forEach { habit ->
                        appendHabitBlock(habit, logs.count { it.habitId == habit.id })
                    }
                }
            }

            appendLine("## Logros")
            appendLine()
            if (achievements.isEmpty()) {
                appendLine("_Sin logros configurados._")
            } else {
                achievements.forEach { item ->
                    val mark = if (item.isUnlocked) "[x]" else "[ ]"
                    val state = if (!item.rule.isEnabled) " (desactivado)" else ""
                    appendLine("- $mark **${item.rule.title}** (${item.currentValue}/${item.rule.targetValue})$state — ${item.requirementText}")
                }
            }
            appendLine()

            appendLine("## Diario de sesiones (${logs.size})")
            appendLine()
            if (logs.isEmpty()) {
                appendLine("_Sin sesiones registradas._")
            } else {
                logs.forEach { log ->
                    val habit = habitMap[log.habitId]
                    val habitName = habit?.title ?: "Hábito #${log.habitId}"
                    val category = habit?.categoryName ?: "-"
                    val charName = allCharactersByKey[log.characterKey]?.displayName ?: selectedCharacter.displayName
                    val effort = EffortLevel.fromValue(log.effortLevel).label
                    val boost = if (log.isDoubleEffort) " · ×2" else ""
                    appendLine("- **${log.dateKey}** · $habitName ($category) · +${log.xpEarned} XP$boost · Esfuerzo: $effort · Personaje: $charName")
                    if (log.comment.isNotBlank()) {
                        appendLine("  > ${log.comment.replace("\n", "\n  > ")}")
                    }
                }
            }
        }
    }

    private fun StringBuilder.appendHabitBlock(habit: ExerciseHabitEntity, sessionCount: Int) {
        val days = DateUtils.dayLabelsShort
            .filterIndexed { idx, _ -> (habit.scheduledDaysMask and (1 shl idx)) != 0 }
            .joinToString(" ")
        val zone = BodyZone.fromKey(habit.bodyZone)
        val zoneText = if (habit.categoryName.equals("Ejercicio", ignoreCase = true) && zone != BodyZone.GENERAL) {
            " · ${zone.shortLabel}"
        } else ""
        val archivedInfo = habit.archivedAtMillis?.let {
            " · Archivado el ${DateUtils.formatDateKey(it)}"
        } ?: ""

        appendLine("#### ${habit.title}")
        appendLine("- Categoría: ${habit.categoryName}$zoneText · Días: $days · Sesiones: $sessionCount$archivedInfo")
        if (habit.sermefUrl.isNotBlank()) {
            appendLine("- Enlace SERMEF: ${habit.sermefUrl}")
        }
        if (habit.imagePath.isNotBlank()) {
            appendLine("- Imagen explicativa adjunta: Sí")
        }
        if (habit.notes.isNotBlank()) {
            appendLine("- Explicación / pasos:")
            habit.notes.lines().forEach { rawLine ->
                val trimmed = rawLine.trim()
                if (trimmed.isNotEmpty()) {
                    appendLine("  $trimmed")
                }
            }
        }
        appendLine()
    }
}
