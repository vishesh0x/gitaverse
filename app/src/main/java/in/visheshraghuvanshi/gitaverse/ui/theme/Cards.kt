package `in`.visheshraghuvanshi.gitaverse.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The line round a container in the theme's [CardStyle], or null for none. [neutral] is a plain surface card (the
 * Soft style gives it the hairline [softColor]); coloured containers such as the verse card pass false.
 */
@Composable
@ReadOnlyComposable
fun cardBorder(
    neutral: Boolean = true,
    softColor: Color = MaterialTheme.colorScheme.outlineVariant,
    softWidth: Dp = 1.dp,
): BorderStroke? = when (LocalCardStyle.current) {
    CardStyle.Soft -> if (neutral) BorderStroke(softWidth, softColor) else null
    CardStyle.Outlined -> if (neutral) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)) else null
    CardStyle.Flat -> null
    CardStyle.Sticker -> BorderStroke(StickerLine, MaterialTheme.colorScheme.outline)
}

/** Sticker cards: the hard shadow of a container with this [shape], down and to the right. Nothing in other styles. */
@Composable
fun Modifier.cardShadow(shape: Shape): Modifier {
    if (LocalCardStyle.current != CardStyle.Sticker) return this
    val color = MaterialTheme.colorScheme.outline
    return drawBehind {
        val offset = StickerShadow.toPx()
        translate(offset, offset) { drawOutline(shape.createOutline(size, layoutDirection, this), color) }
    }
}

/** Width of a sticker's outline and how far its shadow falls. */
val StickerLine = 2.dp
val StickerShadow = 4.dp
