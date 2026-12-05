package `in`.visheshraghuvanshi.gitaverse.widget

import android.content.Context
import android.content.Intent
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
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import `in`.visheshraghuvanshi.gitaverse.GitaActivity
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.core.window.AppWindows
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.resolveVerseOfTheDay
import kotlinx.coroutines.flow.first

private data class VerseOfTheDayData(val verse: Verse?, val languages: Set<VerseLanguage>, val look: WidgetLook)

/**
 * Today's verse on the home screen: the same verse as on Home (including a "Show another verse" pick), in the reader's
 * languages and widget theme. Small shows the reference and the start of the Sanskrit; wider and taller sizes add the
 * whole verse and a translation. Tapping opens the verse in the reader. Redrawn just after midnight and whenever the
 * pick or the settings change (see WidgetUpdater).
 */
class VerseOfTheDayWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(Small, Wide, Large))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val c = container(context)
        val settings = c.userRepository.settings.first()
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
        val padding = if (wide) 18.dp else 14.dp
        val inner = size.width - padding * 2

        val open = Intent(context, GitaActivity::class.java)
            .setAction(AppWindows.ACTION_VERSE_OF_THE_DAY)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        val box = GlanceModifier.fillMaxSize().appWidgetBackground()
            .background(colors.primaryContainer).cornerRadius(32.dp).padding(padding).clickable(actionStartActivity(open))

        Column(box, verticalAlignment = if (tall) Alignment.Top else Alignment.CenterVertically) {
            val verse = d.verse
            WidgetText(
                if (verse == null) context.getString(R.string.widget_votd_title)
                else context.getString(R.string.widget_votd_title_with_ref, verse.id),
                colors.primary, if (wide) 13f else 12f, inner, weight = FontWeight.Bold,
            )
            Spacer(GlanceModifier.height(if (tall) 10.dp else 6.dp))
            if (verse == null) {
                WidgetText(context.getString(R.string.widget_votd_open_app), colors.onPrimaryContainer, 13f, inner, maxLines = 3)
                return@Column
            }
            val showSanskrit = VerseLanguage.Sanskrit in d.languages
            if (showSanskrit) {
                WidgetText(
                    verse.sanskritText, colors.onPrimaryContainer, if (wide) 16f else 14f, inner,
                    weight = FontWeight.SemiBold, maxLines = if (tall) 4 else if (wide) 2 else 3,
                    align = if (wide) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL,
                )
            }
            // A translation when there is room for it, or when it is all the reader reads.
            val translation = when {
                VerseLanguage.English in d.languages && verse.english.isNotBlank() -> verse.english
                VerseLanguage.Hindi in d.languages && verse.hindi.isNotBlank() -> verse.hindi
                else -> null
            }
            if (translation != null && (tall || !showSanskrit)) {
                Spacer(GlanceModifier.height(10.dp))
                WidgetText(translation, colors.onPrimaryContainer, 13f, inner, maxLines = if (tall) 5 else 3)
            }
        }
    }

    companion object {
        val Small = DpSize(110.dp, 110.dp)
        val Wide = DpSize(250.dp, 110.dp)
        val Large = DpSize(250.dp, 200.dp)
    }
}

class VerseOfTheDayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VerseOfTheDayWidget()
}
