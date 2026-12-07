package com.tickflow.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Inter is bundled in Phase 1. Until then the platform sans-serif stands in, so the scale,
// weights and tabular figures are already right and only the family changes later.
internal val TickFlowFontFamily: FontFamily = FontFamily.SansSerif

/** Tabular figures: every digit has the same width, so ticking prices do not jitter sideways. */
private const val TABULAR_NUMS = "tnum"

/**
 * Text styles the design uses that Material 3's [Typography] has no slot for.
 * Read them through `TickFlowTheme.typography`.
 */
@Immutable
public data class TickFlowTypography(
    /** Hero price on Symbol detail: 42/48 SemiBold, tight tracking, tabular. */
    val heroPrice: TextStyle,
    /** Prices and numbers in rows and cards: tabular figures. */
    val number: TextStyle,
    /** Small uppercase labels above sections: 11.5 SemiBold, +0.08em tracking. */
    val overline: TextStyle,
)

internal val TickFlowTextStyles =
    TickFlowTypography(
        heroPrice =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 42.sp,
                lineHeight = 48.sp,
                letterSpacing = (-1.6).sp,
                fontFeatureSettings = TABULAR_NUMS,
            ),
        number =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontFeatureSettings = TABULAR_NUMS,
            ),
        overline =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.08.em,
            ),
    )

/** Material 3 slots mapped onto the design's scale. */
internal val TickFlowMaterialTypography =
    Typography(
        // Screen title: 30 Bold.
        headlineLarge =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
            ),
        // Section title: 22 Bold.
        titleLarge =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            ),
        // Body: 15 to 16.
        bodyLarge =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 20.sp,
            ),
        // Caption: 12 to 13.
        bodySmall =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = TickFlowFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            ),
    )
