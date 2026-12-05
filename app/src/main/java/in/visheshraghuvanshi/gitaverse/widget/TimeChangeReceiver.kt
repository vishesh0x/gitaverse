package `in`.visheshraghuvanshi.gitaverse.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import `in`.visheshraghuvanshi.gitaverse.GitaVerseApp
import kotlinx.coroutines.launch

/**
 * The clock or the time zone changed (travel, or the reader set the time by hand). The midnight refresh and the daily
 * reminder were booked as a delay from the old clock, so book both again from the new one, and redraw the widgets in
 * case the day itself changed.
 */
class TimeChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED) return
        val app = context.applicationContext as? GitaVerseApp ?: return
        val pending = goAsync()
        app.container.appScope.launch {
            try {
                MidnightWidgetRefresh.schedule(app, ExistingWorkPolicy.REPLACE)
                app.container.reminderCoordinator.rebook()
                refreshAllWidgets(app)
            } catch (e: Exception) {
                // Nothing to lose: the hourly widget update and the next app start put things right.
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        val HANDLED = setOf(Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_TIME_CHANGED)
    }
}
