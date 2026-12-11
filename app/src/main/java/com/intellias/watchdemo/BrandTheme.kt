package com.intellias.watchdemo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.colorResource
import androidx.wear.compose.material3.ColorScheme

/**
 * The Wear Material 3 colour scheme derived from the one brand colour, `R.color.brand` in
 * `res/values/colors.xml`. This is the only Kotlin code that knows the brand: change the colour
 * resource and buttons, cards, headers and the launcher icon background all follow.
 *
 * Neutral roles (background, onSurface, outline, error) keep the Wear defaults.
 */
@Composable
fun brandColorScheme(): ColorScheme {
    val brand = colorResource(R.color.brand)
    return remember(brand) { deriveColorScheme(brand) }
}

private fun deriveColorScheme(brand: Color): ColorScheme {
    val primary = brand
    val primaryDim = lerp(brand, Color.Black, 0.25f)
    val primaryContainer = lerp(brand, Color.Black, 0.6f)
    val onPrimary = readableOn(primary)
    val onPrimaryContainer = readableOn(primaryContainer)
    val defaults = ColorScheme()
    return ColorScheme(
        primary = primary,
        primaryDim = primaryDim,
        primaryContainer = primaryContainer,
        onPrimary = onPrimary,
        onPrimaryContainer = onPrimaryContainer,
        // Secondary and tertiary follow the primary family, so no default Wear hue can appear.
        secondary = primary,
        secondaryDim = primaryDim,
        secondaryContainer = primaryContainer,
        onSecondary = onPrimary,
        onSecondaryContainer = onPrimaryContainer,
        tertiary = primary,
        tertiaryDim = primaryDim,
        tertiaryContainer = primaryContainer,
        onTertiary = onPrimary,
        onTertiaryContainer = onPrimaryContainer,
        // Card and tonal button containers: the Wear default surfaces with a little of the brand
        // mixed in, so they keep story 1's brightness and stay visible with a dark brand colour.
        surfaceContainerLow = lerp(defaults.surfaceContainerLow, brand, 0.15f),
        surfaceContainer = lerp(defaults.surfaceContainer, brand, 0.15f),
        surfaceContainerHigh = lerp(defaults.surfaceContainerHigh, brand, 0.15f),
    )
}

/**
 * Black or white, whichever contrasts more with [background]. The crossover is at a relative
 * luminance of about 0.18, where both give the same WCAG contrast ratio.
 */
private fun readableOn(background: Color): Color =
    if (background.luminance() > 0.18f) Color.Black else Color.White
