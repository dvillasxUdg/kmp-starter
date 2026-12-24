package com.dvx.kmpstarter.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertTrue

class ContrastTest {
    @Test
    fun lightColorsMeetWcagAa() = assertReadable(LightColors)

    @Test
    fun darkColorsMeetWcagAa() = assertReadable(DarkColors)

    private fun assertReadable(colors: ColorScheme) {
        val pairs =
            mapOf(
                "primary" to (colors.onPrimary to colors.primary),
                "primaryContainer" to (colors.onPrimaryContainer to colors.primaryContainer),
                "secondary" to (colors.onSecondary to colors.secondary),
                "secondaryContainer" to (colors.onSecondaryContainer to colors.secondaryContainer),
                "tertiary" to (colors.onTertiary to colors.tertiary),
                "surface" to (colors.onSurface to colors.surface),
                "surfaceVariant" to (colors.onSurfaceVariant to colors.surfaceVariant),
                "texto secundario" to (colors.onSurfaceVariant to colors.surface),
                "título de sección" to (colors.primary to colors.surface),
                "error" to (colors.onError to colors.error),
            )
        pairs.forEach { (name, pair) ->
            val ratio = contrast(pair.first, pair.second)
            assertTrue(ratio >= MIN_RATIO, "$name tiene contraste $ratio")
        }
    }

    private fun contrast(
        a: Color,
        b: Color,
    ): Float = (max(a.luminance(), b.luminance()) + 0.05f) / (min(a.luminance(), b.luminance()) + 0.05f)

    private companion object {
        const val MIN_RATIO = 4.5f
    }
}
