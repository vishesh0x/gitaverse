package `in`.visheshraghuvanshi.gitaverse

import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import `in`.visheshraghuvanshi.gitaverse.core.icon.AppIcon
import `in`.visheshraghuvanshi.gitaverse.core.icon.AppIcons
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Exactly one launcher alias is on at a time, and the classic one is on until the reader picks another. */
@RunWith(RobolectricTestRunner::class)
class AppIconsTest {
    private val context = ApplicationProvider.getApplicationContext<android.app.Application>()

    private fun enabledAliases() = AppIcon.entries.filter {
        val state = context.packageManager.getComponentEnabledSetting(ComponentName(context, context.packageName + it.alias))
        state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
            (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && it == AppIcon.Classic)
    }

    @Test fun classicUntilChanged() {
        assertEquals(AppIcon.Classic, AppIcons.current(context))
    }

    @Test fun switchingLeavesExactlyOneLauncherEntry() {
        AppIcons.set(context, AppIcon.Lotus)
        assertEquals(AppIcon.Lotus, AppIcons.current(context))
        assertEquals(listOf(AppIcon.Lotus), enabledAliases())
        AppIcons.set(context, AppIcon.Classic)
        assertEquals(listOf(AppIcon.Classic), enabledAliases())
    }

    @Test fun everyAliasIsInTheManifestAndOpensTheApp() {
        AppIcon.entries.forEach {
            val info = context.packageManager.getActivityInfo(ComponentName(context, context.packageName + it.alias), PackageManager.MATCH_DISABLED_COMPONENTS)
            assertEquals(GitaActivity::class.java.name, info.targetActivity)
        }
    }
}
