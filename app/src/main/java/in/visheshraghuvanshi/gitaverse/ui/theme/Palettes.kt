package `in`.visheshraghuvanshi.gitaverse.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import `in`.visheshraghuvanshi.gitaverse.domain.model.ColorPalette
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * The extra palettes are the GitaVerse palette turned round the colour wheel in OKLCH. OKLCH keeps a colour's
 * perceived lightness while its hue changes, so every text/background pair keeps the contrast the hand-tuned
 * GitaVerse palette was designed with (PaletteContrastTest checks it). Hues are in degrees; [chroma] scales
 * colourfulness (Graphite turns it almost off). Error colours are never changed.
 */
private data class PaletteRecipe(val primaryHue: Float, val secondaryHue: Float, val tertiaryHue: Float, val chroma: Float = 1f)

private val recipes = mapOf(
    ColorPalette.Ocean to PaletteRecipe(primaryHue = 245f, secondaryHue = 195f, tertiaryHue = 150f),
    ColorPalette.Forest to PaletteRecipe(primaryHue = 145f, secondaryHue = 75f, tertiaryHue = 200f),
    ColorPalette.Lotus to PaletteRecipe(primaryHue = 355f, secondaryHue = 300f, tertiaryHue = 150f),
    ColorPalette.Graphite to PaletteRecipe(primaryHue = 250f, secondaryHue = 250f, tertiaryHue = 150f, chroma = 0.12f),
)

/** The fixed (not wallpaper) scheme for [palette]. Material You is handled by the caller. */
internal fun staticScheme(palette: ColorPalette, dark: Boolean): ColorScheme {
    val base = if (dark) DarkColors else LightColors
    val r = recipes[palette] ?: return base
    // Each role group turns by the angle that takes the GitaVerse light primary/secondary/tertiary to the new hue.
    val p = r.primaryHue - LightColors.primary.oklch()[2].toFloat()
    val s = r.secondaryHue - LightColors.secondary.oklch()[2].toFloat()
    val t = r.tertiaryHue - LightColors.tertiary.oklch()[2].toFloat()
    fun Color.pr() = turned(p, r.chroma)
    fun Color.se() = turned(s, r.chroma)
    fun Color.te() = turned(t, r.chroma)
    return with(base) {
        copy(
            primary = primary.pr(), onPrimary = onPrimary.pr(),
            primaryContainer = primaryContainer.pr(), onPrimaryContainer = onPrimaryContainer.pr(),
            inversePrimary = inversePrimary.pr(), surfaceTint = surfaceTint.pr(),
            secondary = secondary.se(), onSecondary = onSecondary.se(),
            secondaryContainer = secondaryContainer.se(), onSecondaryContainer = onSecondaryContainer.se(),
            tertiary = tertiary.te(), onTertiary = onTertiary.te(),
            tertiaryContainer = tertiaryContainer.te(), onTertiaryContainer = onTertiaryContainer.te(),
            // The warm neutrals carry a hint of the primary hue; they follow it.
            background = background.pr(), onBackground = onBackground.pr(),
            surface = surface.pr(), onSurface = onSurface.pr(),
            surfaceVariant = surfaceVariant.pr(), onSurfaceVariant = onSurfaceVariant.pr(),
            inverseSurface = inverseSurface.pr(), inverseOnSurface = inverseOnSurface.pr(),
            outline = outline.pr(), outlineVariant = outlineVariant.pr(),
            surfaceBright = surfaceBright.pr(), surfaceDim = surfaceDim.pr(),
            surfaceContainerLowest = surfaceContainerLowest.pr(), surfaceContainerLow = surfaceContainerLow.pr(),
            surfaceContainer = surfaceContainer.pr(), surfaceContainerHigh = surfaceContainerHigh.pr(),
            surfaceContainerHighest = surfaceContainerHighest.pr(),
        )
    }
}

/** This colour with its OKLCH hue turned by [degrees] and its chroma scaled, pulled back into sRGB if needed. */
internal fun Color.turned(degrees: Float, chroma: Float = 1f): Color {
    val (l, c, h) = oklch()
    val hue = Math.toRadians((h + degrees).toDouble())
    // Lower the chroma until the colour fits sRGB; lightness and hue stay as they are.
    var lo = 0.0
    var hi = c * chroma
    var best = fromOklab(l, 0.0, 0.0)!!
    fromOklab(l, hi * cos(hue), hi * sin(hue))?.let { return it.copy(alpha = alpha) }
    repeat(20) {
        val mid = (lo + hi) / 2
        val fit = fromOklab(l, mid * cos(hue), mid * sin(hue))
        if (fit != null) { best = fit; lo = mid } else hi = mid
    }
    return best.copy(alpha = alpha)
}

/** OKLCH as [L, C, hue in degrees]. */
internal fun Color.oklch(): DoubleArray {
    fun lin(v: Float) = if (v <= 0.04045f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    val r = lin(red); val g = lin(green); val b = lin(blue)
    val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
    val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
    val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
    val bigL = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
    val a = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
    val bb = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
    return doubleArrayOf(bigL, hypot(a, bb), (Math.toDegrees(atan2(bb, a)) + 360) % 360)
}

/** An sRGB colour from OKLab, or null when it falls outside sRGB. */
private fun fromOklab(lightness: Double, a: Double, b: Double): Color? {
    val l = (lightness + 0.3963377774 * a + 0.2158037573 * b).pow(3)
    val m = (lightness - 0.1055613458 * a - 0.0638541728 * b).pow(3)
    val s = (lightness - 0.0894841775 * a - 1.2914855480 * b).pow(3)
    val rgb = doubleArrayOf(
        4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
        -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
        -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s,
    )
    if (rgb.any { it < -1e-4 || it > 1 + 1e-4 }) return null
    fun gamma(v: Double) = v.coerceIn(0.0, 1.0).let { if (it <= 0.0031308) 12.92 * it else 1.055 * it.pow(1 / 2.4) - 0.055 }.toFloat()
    return Color(gamma(rgb[0]), gamma(rgb[1]), gamma(rgb[2]))
}
