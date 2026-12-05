package `in`.visheshraghuvanshi.gitaverse.widget

import `in`.visheshraghuvanshi.gitaverse.ui.theme.AppFonts
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalHindiFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import androidx.compose.runtime.CompositionLocalProvider
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.look
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalUiFont
import `in`.visheshraghuvanshi.gitaverse.ui.theme.fontWith
import `in`.visheshraghuvanshi.gitaverse.ui.theme.staticScheme
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.unit.ColorProvider
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.ui.theme.CardStyle
import `in`.visheshraghuvanshi.gitaverse.ui.theme.StickerLine
import `in`.visheshraghuvanshi.gitaverse.ui.theme.StickerShadow
import androidx.glance.LocalContext
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.color.ColorProviders
import androidx.glance.material3.ColorProviders
import `in`.visheshraghuvanshi.gitaverse.GitaVerseApp
import `in`.visheshraghuvanshi.gitaverse.GitaActivity
import `in`.visheshraghuvanshi.gitaverse.core.di.AppContainer
import `in`.visheshraghuvanshi.gitaverse.domain.model.ThemeMode
import `in`.visheshraghuvanshi.gitaverse.domain.model.UserSettings

/** Reads what a widget shows; if the app's data cannot be read just now, the widget shows [fallback] instead of an error. */
internal suspend fun <T> widgetRead(fallback: T, read: suspend () -> T): T = try {
    read()
} catch (e: kotlinx.coroutines.CancellationException) {
    throw e
} catch (e: Exception) {
    android.util.Log.w("GitaVerse", "Widget data unreadable", e)
    fallback
}

internal fun container(context: Context): AppContainer = (context.applicationContext as GitaVerseApp).container

/** The settings that decide how a widget looks. */
data class WidgetLook(
    val mode: ThemeMode,
    val theme: AppTheme = AppTheme.GitaVerse,
    val font: AppFont = AppFont.Theme,
    val hindiFont: HindiFont = HindiFont.NotoSans,
    val importedFont: String = "",
    val importedHindiFont: String = "",
)

fun UserSettings.widgetLook() = WidgetLook(themeMode, theme, font, hindiFont, importedFont, importedHindiFont)

/**
 * Widgets wear the app's theme: its colours, its fonts (see WidgetText) and its card style (see [WidgetFrame]), in
 * the app's light or dark choice. The Material You theme takes the wallpaper's colours (Android 12+). "Follow the
 * phone" gives Glance both schemes so the widget switches with the phone's dark mode. (AMOLED black is for the app.)
 */
@Composable
fun GitaWidgetTheme(look: WidgetLook, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colors = remember(look) { widgetColors(context, look) }
    AppFonts.useImported(context, look.importedFont, look.importedHindiFont)
    CompositionLocalProvider(LocalUiFont provides look.theme.fontWith(look.font), LocalHindiFont provides look.hindiFont) {
        GlanceTheme(colors = colors, content = content)
    }
}

private fun widgetColors(context: Context, look: WidgetLook): ColorProviders {
    val light: ColorScheme
    val dark: ColorScheme
    if (look.theme == AppTheme.MaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        light = dynamicLightColorScheme(context)
        dark = dynamicDarkColorScheme(context)
    } else {
        light = staticScheme(look.theme, dark = false)
        dark = staticScheme(look.theme, dark = true)
    }
    return when (look.mode) {
        ThemeMode.Light -> ColorProviders(light = light, dark = light)
        ThemeMode.Dark -> ColorProviders(light = dark, dark = dark)
        ThemeMode.System -> ColorProviders(light = light, dark = dark)
    }
}

/**
 * Opens the app with [action] (one of AppWindows' actions). An app that is already open comes forward and goes there
 * (GitaActivity.onNewIntent), keeping the reader's place and anything half-typed.
 */
internal fun openAppAction(context: Context, action: String) = actionStartActivity(
    Intent(context, GitaActivity::class.java)
        .setAction(action)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
)

/**
 * How the theme draws a widget's card, from its [ThemeLook]: the corner radius scales like the app's corners (square
 * for Ink, crisp for Timetable and Palm Leaf, very round for Festival), Outlined themes get a ruled line round the
 * card, Sticker an ink outline and a hard shadow, and themes with the hero circle get it in the top corner.
 */
internal class WidgetFrameStyle(val corner: Dp, val cards: CardStyle, val blob: Boolean) {
    /** Room the outline and shadow take on each side (start, top, end, bottom), so content can size itself. */
    val insetStart: Dp get() = when (cards) { CardStyle.Sticker -> StickerLine; CardStyle.Outlined -> OutlineWidth; else -> 0.dp }
    val insetEnd: Dp get() = when (cards) { CardStyle.Sticker -> StickerLine + StickerShadow; CardStyle.Outlined -> OutlineWidth; else -> 0.dp }
    val horizontalInset: Dp get() = insetStart + insetEnd
    /** The same above and below: the shadow falls down as far as it falls right. */
    val verticalInset: Dp get() = horizontalInset

    companion object {
        val OutlineWidth = 1.5.dp
        private val BaseCorner = 28.dp

        fun of(theme: AppTheme): WidgetFrameStyle {
            val look = theme.look
            return WidgetFrameStyle(BaseCorner * look.corners, look.cards, look.heroBlob)
        }
    }
}

/**
 * The widget's card in the theme's style, filled with [fill], with [content] inside [padding]. The whole card is the
 * widget's background (so launchers can animate and round it) and runs [onClick].
 */
@Composable
internal fun WidgetFrame(
    style: WidgetFrameStyle,
    fill: ColorProvider,
    padding: Dp,
    onClick: Action,
    description: String,
    content: @Composable () -> Unit,
) {
    val colors = GlanceTheme.colors
    val outer = GlanceModifier.fillMaxSize().appWidgetBackground().clickable(onClick)
        .semantics { contentDescription = description }
    val innerCorner = (style.corner - StickerLine).coerceAtLeast(0.dp)

    @Composable fun Card(modifier: GlanceModifier, corner: Dp) {
        Box(modifier.fillMaxSize().background(fill).cornerRadius(corner)) {
            if (style.blob) {
                Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                    Image(
                        provider = ImageProvider(R.drawable.widget_blob),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(colors.primary),
                        modifier = GlanceModifier.size(96.dp),
                    )
                }
            }
            Box(GlanceModifier.fillMaxSize().padding(padding)) { content() }
        }
    }

    when (style.cards) {
        CardStyle.Sticker -> Box(outer) {
            // The hard shadow, down and to the right, then the card with its ink outline on top.
            Box(GlanceModifier.fillMaxSize().padding(start = StickerShadow, top = StickerShadow)) {
                Box(GlanceModifier.fillMaxSize().background(colors.outline).cornerRadius(style.corner)) {}
            }
            Box(GlanceModifier.fillMaxSize().padding(end = StickerShadow, bottom = StickerShadow)) {
                Box(GlanceModifier.fillMaxSize().background(colors.outline).cornerRadius(style.corner).padding(StickerLine)) {
                    Card(GlanceModifier, innerCorner)
                }
            }
        }
        CardStyle.Outlined -> Box(outer.background(colors.outline).cornerRadius(style.corner).padding(WidgetFrameStyle.OutlineWidth)) {
            Card(GlanceModifier, (style.corner - WidgetFrameStyle.OutlineWidth).coerceAtLeast(0.dp))
        }
        else -> Box(outer.cornerRadius(style.corner)) { Card(GlanceModifier, style.corner) }
    }
}
