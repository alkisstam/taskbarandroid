package com.alkisstam.taskbar.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Blur views need raw radii, so these feed both Shapes and GlassBackdrop.
object Radius {
    val extraSmall = 8.dp
    val small = 12.dp
    val medium = 16.dp
    val large = 22.dp
    val largeIncreased = 24.dp
    val extraLarge = 28.dp
    val extraLargeIncreased = 34.dp
    val extraExtraLarge = 48.dp
}

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.extraSmall),
    small = RoundedCornerShape(Radius.small),
    medium = RoundedCornerShape(Radius.medium),
    large = RoundedCornerShape(Radius.large),
    extraLarge = RoundedCornerShape(Radius.extraLarge),
    largeIncreased = RoundedCornerShape(Radius.largeIncreased),
    extraLargeIncreased = RoundedCornerShape(Radius.extraLargeIncreased),
    extraExtraLarge = RoundedCornerShape(Radius.extraExtraLarge)
)

object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
}

// Solid mode only: glass surfaces separate by rim and blur instead of elevation.
object Elevation {
    val raised = 3.dp
    val panel = 8.dp
    val floating = 16.dp
}
