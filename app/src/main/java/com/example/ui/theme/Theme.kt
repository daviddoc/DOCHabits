package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.UniverseTheme
import com.example.designsystem.InkDesignTheme
import com.example.designsystem.InkShapeStyle

val LocalCharacterCardColors = staticCompositionLocalOf {
    CharacterCardPalettes.forTheme(UniverseTheme.LOTR, isDark = false)
}

val LocalCalendarColors = staticCompositionLocalOf {
    CalendarPalettes.forMode(isDark = false)
}

@Composable
fun SermefHabitosTheme(
    universe: UniverseTheme = UniverseTheme.LOTR,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val characterColors = remember(universe, darkTheme) {
        CharacterCardPalettes.forTheme(universe, darkTheme)
    }
    val calendarColors = remember(darkTheme) {
        CalendarPalettes.forMode(darkTheme)
    }

    InkDesignTheme(
        darkTheme = darkTheme,
        fontFamily = PublicSansFontFamily,
        baseFontSizeSp = 16.5f,
        shapeStyle = InkShapeStyle.ROUNDED
    ) {
        CompositionLocalProvider(
            LocalCharacterCardColors provides characterColors,
            LocalCalendarColors provides calendarColors,
            content = content
        )
    }
}
