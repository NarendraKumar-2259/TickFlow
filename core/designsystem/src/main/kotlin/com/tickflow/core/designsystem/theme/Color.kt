package com.tickflow.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Raw palette, taken from the design (spec section 9). TickFlow is dark only.
internal object Palette {
    val Bg = Color(0xFF08090B)
    val Surface1 = Color(0xFF111318)
    val Surface2 = Color(0xFF171A21)
    val Surface3 = Color(0xFF1F232C)
    val Outline = Color.White.copy(alpha = 0.07f)
    val OutlineStrong = Color.White.copy(alpha = 0.09f)

    val Text1 = Color(0xFFF4F5F7)
    val Text2 = Color(0xFF9BA1AE)
    val Text3 = Color(0xFF6B7280)

    val Up = Color(0xFF2FE6A0)
    val Down = Color(0xFFFF5D73)
    val Warn = Color(0xFFF5B544)
    const val TINT_ALPHA = 0.12f

    val AccentStart = Color(0xFF8B5CF6)
    val AccentEnd = Color(0xFF3B82F6)

    val BuyStart = Color(0xFF4BF2B0)
    val BuyEnd = Color(0xFF14C989)
    val OnBuy = Color(0xFF04130C)
    val SellStart = Color(0xFFFF7A8C)
    val SellEnd = Color(0xFFE5394F)
    val OnSell = Color.White
}

/**
 * Colours that Material 3's [androidx.compose.material3.ColorScheme] has no slot for:
 * the three surface levels, the three text levels, market up/down/warn and the gradients.
 *
 * Read them through `TickFlowTheme.colors`.
 */
@Immutable
public data class TickFlowColors(
    val bg: Color,
    val surface1: Color,
    val surface2: Color,
    val surface3: Color,
    val outline: Color,
    val outlineStrong: Color,
    val text1: Color,
    val text2: Color,
    val text3: Color,
    val up: Color,
    val upBg: Color,
    val down: Color,
    val downBg: Color,
    val warn: Color,
    val warnBg: Color,
    val accent: Brush,
    val buy: Brush,
    val onBuy: Color,
    val sell: Brush,
    val onSell: Color,
)

internal val DarkTickFlowColors =
    TickFlowColors(
        bg = Palette.Bg,
        surface1 = Palette.Surface1,
        surface2 = Palette.Surface2,
        surface3 = Palette.Surface3,
        outline = Palette.Outline,
        outlineStrong = Palette.OutlineStrong,
        text1 = Palette.Text1,
        text2 = Palette.Text2,
        text3 = Palette.Text3,
        up = Palette.Up,
        upBg = Palette.Up.copy(alpha = Palette.TINT_ALPHA),
        down = Palette.Down,
        downBg = Palette.Down.copy(alpha = Palette.TINT_ALPHA),
        warn = Palette.Warn,
        warnBg = Palette.Warn.copy(alpha = Palette.TINT_ALPHA),
        accent = Brush.linearGradient(listOf(Palette.AccentStart, Palette.AccentEnd)),
        buy = Brush.linearGradient(listOf(Palette.BuyStart, Palette.BuyEnd)),
        onBuy = Palette.OnBuy,
        sell = Brush.linearGradient(listOf(Palette.SellStart, Palette.SellEnd)),
        onSell = Palette.OnSell,
    )
