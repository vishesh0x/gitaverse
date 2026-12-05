package `in`.visheshraghuvanshi.gitaverse

import android.app.Application
import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.work.Configuration
import `in`.visheshraghuvanshi.gitaverse.core.di.AppContainer
import `in`.visheshraghuvanshi.gitaverse.core.reminder.NotificationHelper
import `in`.visheshraghuvanshi.gitaverse.ui.theme.AppFonts
import `in`.visheshraghuvanshi.gitaverse.widget.MidnightWidgetRefresh

/**
 * Also gives WorkManager its configuration, so it starts on first use instead of from a startup provider. That keeps
 * cold start a little lighter and means WorkManager is always ready when [onCreate] schedules the midnight refresh.
 */
class GitaVerseApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        AppFonts.init(this)
        container = AppContainer(this)
        container.legacyMigrationJob.start() // bring over what the 1.x app stored, once
        NotificationHelper.ensureChannel(this)
        container.reminderCoordinator.start(container.appScope)
        container.widgetUpdater.start(container.appScope)
        MidnightWidgetRefresh.ensureScheduled(this) // the verse of the day and the streak change at midnight
        restoreLauncherEntry()
    }

    /**
     * Test builds of 2.3 could switch the launcher icon by turning the .MainActivity alias off and another alias on.
     * Those other icons are gone, so turn .MainActivity back on (as the manifest has it) or the app has no icon.
     */
    private fun restoreLauncherEntry() {
        val entry = ComponentName(this, "$packageName.MainActivity")
        runCatching {
            if (packageManager.getComponentEnabledSetting(entry) == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                packageManager.setComponentEnabledSetting(entry, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP)
            }
        }
    }
}
