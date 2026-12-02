package `in`.visheshraghuvanshi.gitaverse.core.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

/**
 * The Material 3 / Android window size classes, measured on the app's own window (not the device):
 *  Compact  < 600dp   phones, narrow desktop windows: floating bottom bar, content 440dp max
 *  Medium   600-839   foldables, portrait tablets, half a laptop screen: 104dp left rail, content 720dp max
 *  Expanded >= 840    landscape tablets, desktop windows: two-column layouts, content 1080dp max
 *
 * (Earlier versions switched at 720 and 1100dp, so an unfolded foldable or a laptop window of 1000dp got the phone
 * layout or a single stretched column.)
 */
enum class ScreenSize { Compact, Medium, Expanded }

val LocalScreenSize = compositionLocalOf { ScreenSize.Compact }

/** Reads the real window width, so it reacts to rotation, split screen and foldable posture changes. */
@Composable
fun rememberScreenSize(): ScreenSize {
    val widthPx = LocalWindowInfo.current.containerSize.width
    val widthDp = with(LocalDensity.current) { widthPx.toDp() }
    return when {
        widthDp >= 840.dp -> ScreenSize.Expanded
        widthDp >= 600.dp -> ScreenSize.Medium
        else -> ScreenSize.Compact
    }
}
