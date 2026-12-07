package com.tickflow.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private val LocalTickFlowColors = staticCompositionLocalOf { DarkTickFlowColors }
private val LocalTickFlowTypography = staticCompositionLocalOf { TickFlowTextStyles }

/** Material 3 colour roles filled from the TickFlow palette, so stock M3 components match. */
private val TickFlowColorScheme =
    darkColorScheme(
        primary = Palette.AccentStart,
        onPrimary = Palette.Text1,
        secondary = Palette.AccentEnd,
        onSecondary = Palette.Text1,
        background = Palette.Bg,
        onBackground = Palette.Text1,
        surface = Palette.Bg,
        onSurface = Palette.Text1,
        surfaceVariant = Palette.Surface2,
        onSurfaceVariant = Palette.Text2,
        surfaceContainerLowest = Palette.Bg,
        surfaceContainerLow = Palette.Surface1,
        surfaceContainer = Palette.Surface1,
        surfaceContainerHigh = Palette.Surface2,
        surfaceContainerHighest = Palette.Surface3,
        outline = Palette.OutlineStrong,
        outlineVariant = Palette.Outline,
        error = Palette.Down,
        onError = Palette.OnSell,
    )

/**
 * The app theme. TickFlow is dark only (a light theme is a non-goal), so there is no
 * `darkTheme` parameter and dynamic colour is deliberately off: the brand palette always wins.
 */
@Composable
public fun TickFlowTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalTickFlowColors provides DarkTickFlowColors,
        LocalTickFlowTypography provides TickFlowTextStyles,
    ) {
        MaterialTheme(
            colorScheme = TickFlowColorScheme,
            typography = TickFlowMaterialTypography,
            shapes = TickFlowShapes,
            content = content,
        )
    }
}

/** Entry point for the tokens Material 3 has no slot for. */
public object TickFlowTheme {
    public val colors: TickFlowColors
        @Composable @ReadOnlyComposable
        get() = LocalTickFlowColors.current

    public val typography: TickFlowTypography
        @Composable @ReadOnlyComposable
        get() = LocalTickFlowTypography.current
}

@Preview(name = "Theme tokens")
@Composable
private fun ThemePreview() {
    TickFlowTheme {
        Column(
            modifier = Modifier.background(TickFlowTheme.colors.bg).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("MARKETS", style = TickFlowTheme.typography.overline, color = TickFlowTheme.colors.text3)
            Text("Watchlist", style = MaterialTheme.typography.headlineLarge, color = TickFlowTheme.colors.text1)
            Text("97,412.50", style = TickFlowTheme.typography.heroPrice, color = TickFlowTheme.colors.text1)
            Text("+2.41%", style = TickFlowTheme.typography.number, color = TickFlowTheme.colors.up)
            Text("-0.87%", style = TickFlowTheme.typography.number, color = TickFlowTheme.colors.down)
        }
    }
}
