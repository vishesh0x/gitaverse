package `in`.visheshraghuvanshi.gitaverse.ui.theme

import `in`.visheshraghuvanshi.gitaverse.ui.theme.corners

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * How round the style's corners are: 1 is the GitaVerse design, below 1 sharper, above 1 softer. Every rounded
 * corner in the app goes through [corners], so a style changes all of them at once. Circles stay circles.
 */
val LocalCornerScale = staticCompositionLocalOf { 1f }

/** A rounded shape whose radius follows the style. Use instead of RoundedCornerShape(… .dp). */
@Composable
@ReadOnlyComposable
fun corners(all: Dp): Shape = RoundedCornerShape(all * LocalCornerScale.current)

@Composable
@ReadOnlyComposable
fun corners(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): Shape {
    val k = LocalCornerScale.current
    return RoundedCornerShape(topStart * k, topEnd * k, bottomEnd * k, bottomStart * k)
}

/** Three shape tiers, scaled for the style. */
fun gitaShapes(scale: Float) = Shapes(
    extraSmall = RoundedCornerShape(8.dp * scale),
    small = RoundedCornerShape(16.dp * scale),   // badges, numbers, icons
    medium = RoundedCornerShape(24.dp * scale),
    large = RoundedCornerShape(32.dp * scale),   // containers: cards, groups
    extraLarge = RoundedCornerShape(48.dp * scale),
)

/** Only the verse hero card gets this asymmetric corner (48 / 48 / 48 / 16). */
val VerseHeroShape: Shape
    @Composable @ReadOnlyComposable get() = corners(topStart = 48.dp, topEnd = 48.dp, bottomEnd = 48.dp, bottomStart = 16.dp)
