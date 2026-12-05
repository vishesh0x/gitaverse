package `in`.visheshraghuvanshi.gitaverse.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import `in`.visheshraghuvanshi.gitaverse.domain.model.ReadingProgress
import `in`.visheshraghuvanshi.gitaverse.domain.model.UserSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/**
 * Keeps the home-screen widgets current: whenever the reader's settings, progress or verse-of-the-day pick change,
 * the widgets that are actually placed are redrawn. Nothing runs when none is on a home screen.
 */
class WidgetUpdater(
    private val context: Context,
    private val settings: Flow<UserSettings>,
    private val progress: Flow<ReadingProgress>,
    /** The verse picked with "Show another verse", so the Verse of the day widget follows it. */
    private val verseOfTheDayPick: Flow<Any?>,
) {
    @OptIn(FlowPreview::class)
    fun start(scope: CoroutineScope) {
        scope.launch {
            combine(settings, progress, verseOfTheDayPick) { s, p, v -> Triple(s, p, v) }
                .distinctUntilChanged() // a note or a search changes nothing a widget shows
                .drop(1) // what the widgets already show; they were drawn with it
                .debounce(600) // a burst of changes (reading a verse changes progress twice) redraws once
                .collect { refreshAllWidgets(context) }
        }
    }

}

/** Redraws the widgets that are actually placed on a home screen. */
suspend fun refreshAllWidgets(context: Context) {
    val manager = GlanceAppWidgetManager(context)
    suspend fun <W : GlanceAppWidget> update(widget: W) {
        // A redraw can fail when the launcher or the device is not ready (screen just turned on, locked storage).
        // The widget is a nicety: skip this redraw rather than crash the app.
        try {
            if (manager.getGlanceIds(widget.javaClass).isNotEmpty()) widget.updateAll(context)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.w("GitaVerse", "Widget redraw skipped", e)
        }
    }
    update(StreakGoalWidget())
    update(VerseOfTheDayWidget())
}
