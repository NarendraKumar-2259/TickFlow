package com.tickflow.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Corner radii from the design: cards 18 to 26 dp, bottom sheet top 30 dp,
 * pills and buttons fully rounded (use [androidx.compose.foundation.shape.CircleShape]).
 */
internal val TickFlowShapes =
    Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(22.dp),
        extraLarge = RoundedCornerShape(26.dp),
    )

/** Top corners of the order ticket bottom sheet. */
public val SheetShape: RoundedCornerShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
