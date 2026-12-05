package `in`.visheshraghuvanshi.gitaverse

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.staticScheme
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/** Every theme keeps readable text (WCAG AA, 4.5:1) on each of the colours the app puts text on, light and dark. */
class ThemeContrastTest {
    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance() + 0.05
        val lb = b.luminance() + 0.05
        return (max(la, lb) / min(la, lb)).toDouble()
    }

    private val themes = AppTheme.entries - AppTheme.MaterialYou // its colours come from the wallpaper

    @Test fun textStaysReadableInEveryTheme() {
        for (theme in themes) for (dark in listOf(false, true)) {
            val s = staticScheme(theme, dark)
            val pairs = mapOf(
                "primary" to (s.onPrimary to s.primary),
                "primaryContainer" to (s.onPrimaryContainer to s.primaryContainer),
                "secondary" to (s.onSecondary to s.secondary),
                "secondaryContainer" to (s.onSecondaryContainer to s.secondaryContainer),
                "tertiaryContainer" to (s.onTertiaryContainer to s.tertiaryContainer),
                "errorContainer" to (s.onErrorContainer to s.errorContainer),
                "surface" to (s.onSurface to s.surface),
                "card" to (s.onSurface to s.surfaceContainer),
                "surfaceVariant" to (s.onSurfaceVariant to s.surfaceContainerHigh),
                "surfaceVariant on card" to (s.onSurfaceVariant to s.surfaceContainer),
                "primary on surface" to (s.primary to s.surface),
                "primary on card" to (s.primary to s.surfaceContainer),
                "inverse" to (s.inverseOnSurface to s.inverseSurface),
            )
            pairs.forEach { (name, pair) ->
                val ratio = contrast(pair.first, pair.second)
                assertTrue("$theme dark=$dark $name contrast %.2f".format(ratio), ratio >= 4.5)
            }
        }
    }

    /** The verse card and the "done" tick must stand out from the page they sit on. */
    @Test fun containersStandOutFromThePage() {
        for (theme in themes) for (dark in listOf(false, true)) {
            val s = staticScheme(theme, dark)
            assertNotEquals("$theme dark=$dark primaryContainer", s.surface.toArgb(), s.primaryContainer.toArgb())
            assertNotEquals("$theme dark=$dark secondaryContainer", s.surface.toArgb(), s.secondaryContainer.toArgb())
            assertNotEquals("$theme dark=$dark tertiaryContainer", s.surface.toArgb(), s.tertiaryContainer.toArgb())
        }
    }

    @Test fun everyThemeLooksDifferent() {
        val pages = themes.map { staticScheme(it, dark = false).let { s -> s.background.toArgb() to s.primaryContainer.toArgb() } }
        assertTrue(pages.toSet().size == themes.size)
    }
}
