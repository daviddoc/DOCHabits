package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.UniverseTheme

/**
 * Accent palette reserved EXCLUSIVELY for character / universe cards
 * (the user-approved color exception alongside the calendar heatmap).
 * Tuned for high contrast on both Ink Light (#FFFFFF) and Ink Dark (#000000) paper.
 */
@Immutable
data class CharacterCardColors(
    val accent: Color,
    val secondary: Color,
    val badgeBg: Color,
    val badgeFg: Color,
    val cardTint: Color,
    val spriteFrameBg: Color,
    val xpTrack: Color
)

/**
 * Semantic color scale reserved EXCLUSIVELY for the calendar heatmap, today marker,
 * and streak / double-effort indicators in ProgressScreen.
 */
@Immutable
data class CalendarHeatmapColors(
    val emptyBg: Color,
    val lowBg: Color,
    val lowFg: Color,
    val midBg: Color,
    val midFg: Color,
    val fullBg: Color,
    val fullFg: Color,
    val streakAccent: Color,
    val streakBadgeBg: Color,
    val streakBadgeFg: Color,
    val todayAccent: Color,
    val doubleEffortAccent: Color
)

object CalendarPalettes {
    fun forMode(isDark: Boolean): CalendarHeatmapColors = if (isDark) {
        CalendarHeatmapColors(
            emptyBg = Color(0xFF000000),
            lowBg = Color(0xFF14532D),
            lowFg = Color(0xFFDCFCE7),
            midBg = Color(0xFF15803D),
            midFg = Color(0xFFFFFFFF),
            fullBg = Color(0xFF22C55E),
            fullFg = Color(0xFF052E16),
            streakAccent = Color(0xFFF59E0B),
            streakBadgeBg = Color(0xFF78350F),
            streakBadgeFg = Color(0xFFFEF3C7),
            todayAccent = Color(0xFF38BDF8),
            doubleEffortAccent = Color(0xFFC084FC)
        )
    } else {
        CalendarHeatmapColors(
            emptyBg = Color(0xFFFFFFFF),
            lowBg = Color(0xFFBBF7D0),
            lowFg = Color(0xFF14532D),
            midBg = Color(0xFF4ADE80),
            midFg = Color(0xFF052E16),
            fullBg = Color(0xFF15803D),
            fullFg = Color(0xFFFFFFFF),
            streakAccent = Color(0xFFD97706),
            streakBadgeBg = Color(0xFFFEF3C7),
            streakBadgeFg = Color(0xFF92400E),
            todayAccent = Color(0xFF2563EB),
            doubleEffortAccent = Color(0xFF7C3AED)
        )
    }
}

object CharacterCardPalettes {
    fun forTheme(theme: UniverseTheme, isDark: Boolean): CharacterCardColors = when (theme) {
        UniverseTheme.LOTR -> if (isDark) {
            CharacterCardColors(
                accent = Color(0xFFF5B700),
                secondary = Color(0xFF34D399),
                badgeBg = Color(0xFFF5B700),
                badgeFg = Color(0xFF140F00),
                cardTint = Color(0xFF101D16),
                spriteFrameBg = Color(0xFF07100B),
                xpTrack = Color(0xFF1F3328)
            )
        } else {
            CharacterCardColors(
                accent = Color(0xFF1B5E20),
                secondary = Color(0xFFB45309),
                badgeBg = Color(0xFF1B5E20),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFFF2FAF4),
                spriteFrameBg = Color(0xFFE4F4E8),
                xpTrack = Color(0xFFD4E8D8)
            )
        }

        UniverseTheme.DC -> if (isDark) {
            CharacterCardColors(
                accent = Color(0xFFFFD60A),
                secondary = Color(0xFF3B82F6),
                badgeBg = Color(0xFFFFD60A),
                badgeFg = Color(0xFF141100),
                cardTint = Color(0xFF0E1526),
                spriteFrameBg = Color(0xFF070C18),
                xpTrack = Color(0xFF1D2942)
            )
        } else {
            CharacterCardColors(
                accent = Color(0xFF1D4ED8),
                secondary = Color(0xFFD97706),
                badgeBg = Color(0xFF1D4ED8),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFFEFF6FF),
                spriteFrameBg = Color(0xFFDBEAFE),
                xpTrack = Color(0xFFBFDBFE)
            )
        }

        UniverseTheme.HARRY_POTTER -> if (isDark) {
            CharacterCardColors(
                accent = Color(0xFFFBBF24),
                secondary = Color(0xFFF43F5E),
                badgeBg = Color(0xFFFBBF24),
                badgeFg = Color(0xFF1C1300),
                cardTint = Color(0xFF1C1124),
                spriteFrameBg = Color(0xFF100816),
                xpTrack = Color(0xFF321E3D)
            )
        } else {
            CharacterCardColors(
                accent = Color(0xFF9F1239),
                secondary = Color(0xFFB45309),
                badgeBg = Color(0xFF9F1239),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFFFFF1F2),
                spriteFrameBg = Color(0xFFFFE4E6),
                xpTrack = Color(0xFFFECDD3)
            )
        }

        UniverseTheme.DOCTOR_WHO -> if (isDark) {
            CharacterCardColors(
                accent = Color(0xFF38BDF8),
                secondary = Color(0xFF4ADE80),
                badgeBg = Color(0xFF38BDF8),
                badgeFg = Color(0xFF001C2B),
                cardTint = Color(0xFF0A1830),
                spriteFrameBg = Color(0xFF050E1E),
                xpTrack = Color(0xFF18315A)
            )
        } else {
            CharacterCardColors(
                accent = Color(0xFF003B6F),
                secondary = Color(0xFF0284C7),
                badgeBg = Color(0xFF003B6F),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFFF0F9FF),
                spriteFrameBg = Color(0xFFE0F2FE),
                xpTrack = Color(0xFFBAE6FD)
            )
        }

        UniverseTheme.DRAGON_BALL -> if (isDark) {
            CharacterCardColors(
                accent = Color(0xFFFF7A00),
                secondary = Color(0xFFFFE600),
                badgeBg = Color(0xFFFF7A00),
                badgeFg = Color(0xFF1C0C00),
                cardTint = Color(0xFF21130A),
                spriteFrameBg = Color(0xFF140B05),
                xpTrack = Color(0xFF3B2414)
            )
        } else {
            CharacterCardColors(
                accent = Color(0xFFC2410C),
                secondary = Color(0xFFD97706),
                badgeBg = Color(0xFFC2410C),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFFFFF7ED),
                spriteFrameBg = Color(0xFFFFEDD5),
                xpTrack = Color(0xFFFED7AA)
            )
        }

        UniverseTheme.STAR_TREK -> if (isDark) {
            CharacterCardColors(
                accent = Color(0xFFFACC15),
                secondary = Color(0xFF38BDF8),
                badgeBg = Color(0xFFFACC15),
                badgeFg = Color(0xFF1A1400),
                cardTint = Color(0xFF0C1524),
                spriteFrameBg = Color(0xFF060B14),
                xpTrack = Color(0xFF1D2B44)
            )
        } else {
            CharacterCardColors(
                accent = Color(0xFFB45309),
                secondary = Color(0xFF0369A1),
                badgeBg = Color(0xFFB45309),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFFFFFBEB),
                spriteFrameBg = Color(0xFFFEF3C7),
                xpTrack = Color(0xFFFDE68A)
            )
        }

        UniverseTheme.BUD_TERENCE -> if (isDark) {
            CharacterCardColors(
                accent = Color(0xFFFB923C),
                secondary = Color(0xFF60A5FA),
                badgeBg = Color(0xFFFB923C),
                badgeFg = Color(0xFF1E0D00),
                cardTint = Color(0xFF20140D),
                spriteFrameBg = Color(0xFF130B07),
                xpTrack = Color(0xFF3D2719)
            )
        } else {
            CharacterCardColors(
                accent = Color(0xFF9A3412),
                secondary = Color(0xFF1D4ED8),
                badgeBg = Color(0xFF9A3412),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFFFFF7ED),
                spriteFrameBg = Color(0xFFFFEDD5),
                xpTrack = Color(0xFFFED7AA)
            )
        }

        UniverseTheme.STREET_FIGHTER -> if (isDark) {
            CharacterCardColors(
                accent = Color(0xFFEF4444),
                secondary = Color(0xFFFACC15),
                badgeBg = Color(0xFFEF4444),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFF220E10),
                spriteFrameBg = Color(0xFF140708),
                xpTrack = Color(0xFF3F1A1D)
            )
        } else {
            CharacterCardColors(
                accent = Color(0xFFB91C1C),
                secondary = Color(0xFFCA8A04),
                badgeBg = Color(0xFFB91C1C),
                badgeFg = Color(0xFFFFFFFF),
                cardTint = Color(0xFFFEF2F2),
                spriteFrameBg = Color(0xFFFEE2E2),
                xpTrack = Color(0xFFFECACA)
            )
        }
    }
}
