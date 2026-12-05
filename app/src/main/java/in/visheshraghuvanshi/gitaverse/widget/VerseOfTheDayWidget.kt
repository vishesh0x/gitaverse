package `in`.visheshraghuvanshi.gitaverse.widget

import android.content.Context
import android.text.Layout
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.size
import androidx.glance.ColorFilter
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.showAnotherVerseOfTheDay
import androidx.glance.layout.height
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.core.window.AppWindows
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.resolveVerseOfTheDay
import kotlinx.coroutines.flow.first
import `in`.visheshraghuvanshi.gitaverse.domain.model.UserSettings

private data class VerseOfTheDayData(val verse: Verse?, val languages: Set<VerseLanguage>, val look: WidgetLook)

/**
 * Today's verse on the home screen: the same verse as on Home (including a "Show another verse" pick), in the reader's
 * languages, drawn like a card of the reader's theme. Small shows the reference and the start of the Sanskrit; wider and
 * taller sizes add the whole verse, a translation and an "Another verse" button. Tapping opens the verse in the reader. Redrawn just after midnight and whenever the
 * pick or the settings change (see WidgetUpdater).
 */
class VerseOfTheDayWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(Small, Wide, Large, DpSize(Small.width, Large.height)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val c = container(context)
        val settings = widgetRead(UserSettings()) { c.userRepository.settings.first() }
        val verse = try {
            resolveVerseOfTheDay(c.contentRepository, c.userRepository)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        val data = VerseOfTheDayData(verse, settings.languages, settings.widgetLook())
        provideContent { GitaWidgetTheme(data.look) { Content(data) } }
    }

    @Composable
    private fun Content(d: VerseOfTheDayData) {
        val colors = GlanceTheme.colors
        val context = LocalContext.current
        val size = LocalSize.current
        val wide = size.width >= Wide.width
        val tall = size.height >= Large.height
        val frame = WidgetFrameStyle.of(d.look.theme)
        val padding = if (wide) 16.dp else 14.dp
        val inner = (size.width - frame.horizontalInset - padding * 2).coerceAtLeast(40.dp)
        val innerHeight = (size.height - frame.verticalInset - padding * 2).coerceAtLeast(40.dp)
        val verse = d.verse
        val title = when {
            verse == null -> context.getString(R.string.widget_votd_title)
            wide -> context.getString(R.string.widget_votd_title_with_ref, verse.id.toString())
            else -> context.getString(R.string.widget_votd_title_short, verse.id.toString())
        }
        val longTitle = if (verse == null) title else context.getString(R.string.widget_votd_title_with_ref, verse.id.toString())

        WidgetFrame(frame, colors.primaryContainer, padding, openAppAction(context, AppWindows.ACTION_VERSE_OF_THE_DAY), longTitle) {
            Column(GlanceModifier.fillMaxSize(), verticalAlignment = if (tall) Alignment.Top else Alignment.CenterVertically) {
                // "Another verse" sits beside the title where there is room.
                val another = verse != null && wide
                val titleWidth = if (another) inner - ButtonSize - 8.dp else inner
                val titleSize = if (wide) 13f else 12f
                val full = rememberWidgetText(title, titleSize, titleWidth, FontWeight.Bold)
                // When the title does not fit (large phone font, Hindi), the verse number matters more than the words.
                val ref = verse?.id?.toString()
                val shortest = rememberWidgetText(ref ?: title, titleSize, titleWidth, FontWeight.Bold)
                val titleText = if (full.ellipsized && ref != null) shortest else full
                Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    WidgetText(titleText, longTitle, colors.primary)
                    if (another) {
                        Spacer(GlanceModifier.defaultWeight())
                        AnotherVerseButton()
                    }
                }
                val headerHeight = maxOf(titleText.heightDp, if (another) ButtonSize.value else 0f)
                val gap = if (tall) 10.dp else 6.dp
                Spacer(GlanceModifier.height(gap))
                if (verse == null) {
                    WidgetText(context.getString(R.string.widget_votd_open_app), colors.onPrimaryContainer, 13f, inner, maxLines = 3)
                    return@Column
                }
                // Lay the verse out in the room that is really left, so nothing is cut off at the bottom edge,
                // whatever the size, the phone's font size or the theme's font.
                var room = innerHeight.value - headerHeight - gap.value
                val showSanskrit = VerseLanguage.Sanskrit in d.languages
                // A translation when there is room for it, or when it is all the reader reads.
                val translation = when {
                    VerseLanguage.English in d.languages && verse.english.isNotBlank() -> verse.english
                    VerseLanguage.Hindi in d.languages && verse.hindi.isNotBlank() -> verse.hindi
                    else -> null
                }
                val sanskritSize = if (wide) 16f else 14f
                val sanskritAlign = if (wide) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
                if (showSanskrit || translation == null) {
                    val lines = linesThatFit(room, sanskritSize, inner, FontWeight.SemiBold).coerceIn(1, 4)
                    val sanskrit = rememberWidgetText(verse.sanskritText, sanskritSize, inner, FontWeight.SemiBold, lines, sanskritAlign)
                    WidgetText(sanskrit, verse.sanskritText, colors.onPrimaryContainer)
                    room -= sanskrit.heightDp
                }
                if (translation != null) {
                    val spacer = if (showSanskrit) 10f else 0f
                    val lines = linesThatFit(room - spacer, 13f, inner).coerceAtMost(8)
                    // Beside the Sanskrit only when two lines or more fit; on its own, whatever fits.
                    if (lines >= (if (showSanskrit) 2 else 1)) {
                        if (showSanskrit) Spacer(GlanceModifier.height(spacer.dp))
                        WidgetText(translation, colors.onPrimaryContainer, 13f, inner, maxLines = lines)
                    }
                }
            }
        }
    }

    /** How many lines of text this size fit in [room] dp: the first line, then each further one. */
    @Composable
    private fun linesThatFit(room: Float, sizeSp: Float, width: androidx.compose.ui.unit.Dp, weight: FontWeight = FontWeight.Normal): Int {
        val one = rememberWidgetText("कA", sizeSp, width, weight).heightDp
        val two = rememberWidgetText("कA\nकA", sizeSp, width, weight, maxLines = 2).heightDp
        if (room < one) return 0
        return 1 + ((room - one) / (two - one).coerceAtLeast(1f)).toInt()
    }

    /** A small round button that swaps today's verse for another, here and on Home. */
    @Composable
    private fun AnotherVerseButton() {
        val colors = GlanceTheme.colors
        val label = LocalContext.current.getString(R.string.widget_votd_another)
        Box(
            GlanceModifier.size(ButtonSize).background(colors.primary).cornerRadius(ButtonSize / 2)
                .clickable(actionRunCallback<AnotherVerseAction>())
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_shuffle),
                contentDescription = label,
                colorFilter = ColorFilter.tint(colors.onPrimary),
                modifier = GlanceModifier.size(16.dp),
            )
        }
    }

    companion object {
        val Small = DpSize(110.dp, 110.dp)
        val Wide = DpSize(250.dp, 110.dp)
        val Large = DpSize(250.dp, 200.dp)
        private val ButtonSize = 28.dp
    }
}

/** "Another verse" on the widget: the same pick as Home's "Show another verse", so both stay on the same verse. */
class AnotherVerseAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val c = container(context)
        try {
            showAnotherVerseOfTheDay(c.contentRepository, c.userRepository)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("GitaVerse", "Another verse failed", e)
        }
        // The app's WidgetUpdater redraws too, but only while the app's process is alive: redraw every placed verse
        // widget now (they all show the same pick).
        VerseOfTheDayWidget().updateAll(context)
    }
}

class VerseOfTheDayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VerseOfTheDayWidget()
}
