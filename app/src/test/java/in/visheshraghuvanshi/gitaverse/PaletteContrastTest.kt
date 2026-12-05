package `in`.visheshraghuvanshi.gitaverse

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import `in`.visheshraghuvanshi.gitaverse.domain.model.ColorPalette
import `in`.visheshraghuvanshi.gitaverse.ui.theme.staticScheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.turned
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/** Every fixed palette keeps readable text (WCAG AA, 4.5:1) on each of the colours the app puts text on. */
class PaletteContrastTest {
    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance() + 0.05
        val lb = b.luminance() + 0.05
        return (max(la, lb) / min(la, lb)).toDouble()
    }

    @Test fun textStaysReadableInEveryPalette() {
        for (palette in ColorPalette.entries - ColorPalette.MaterialYou) for (dark in listOf(false, true)) {
            val s = staticScheme(palette, dark)
            val pairs = mapOf(
                "primary" to (s.onPrimary to s.primary),
                "primaryContainer" to (s.onPrimaryContainer to s.primaryContainer),
                "secondaryContainer" to (s.onSecondaryContainer to s.secondaryContainer),
                "tertiaryContainer" to (s.onTertiaryContainer to s.tertiaryContainer),
                "surface" to (s.onSurface to s.surface),
                "surfaceVariant" to (s.onSurfaceVariant to s.surfaceContainerHigh),
                "primary on surface" to (s.primary to s.surface),
            )
            println("$palette dark=$dark primary=${hex(s.primary)} container=${hex(s.primaryContainer)} secondary=${hex(s.secondaryContainer)} surface=${hex(s.surface)}")
            pairs.forEach { (name, pair) ->
                val ratio = contrast(pair.first, pair.second)
                assertTrue("$palette dark=$dark $name contrast $ratio", ratio >= 4.5)
            }
        }
    }

    @Test fun turningByZeroKeepsTheColour() {
        val c = Color(0xFF9B4A00)
        assertEquals(c.toArgb(), c.turned(0f).toArgb())
    }

    private fun hex(c: Color) = "#%06X".format(c.toArgb() and 0xFFFFFF)
}
