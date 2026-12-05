package `in`.visheshraghuvanshi.gitaverse

import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import android.app.Application
import androidx.work.Configuration
import `in`.visheshraghuvanshi.gitaverse.core.icon.AppIcons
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
        // Imported fonts are files in the app's storage: follow the settings that name them.
        container.appScope.launch {
            container.userRepository.settings.map { it.importedFont to it.importedHindiFont }.distinctUntilChanged()
                .collect { (latin, devanagari) -> AppFonts.useImported(this@GitaVerseApp, latin, devanagari) }
        }
        AppIcons.ensureOne(this) // never leave the app without a launcher icon
    }
}
