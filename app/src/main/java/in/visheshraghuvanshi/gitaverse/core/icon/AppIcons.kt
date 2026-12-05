package `in`.visheshraghuvanshi.gitaverse.core.icon

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import `in`.visheshraghuvanshi.gitaverse.R

/** The launcher icons on offer. Each is an activity-alias in the manifest; [alias] is its name. */
enum class AppIcon(
    val alias: String,
    @param:ColorRes val background: Int,
    @param:DrawableRes val foreground: Int,
    @param:StringRes val label: Int,
) {
    Classic(".MainActivity", R.color.gv_icon_bg, R.mipmap.ic_launcher_foreground, R.string.icon_classic),
    Om(".IconOm", R.color.gv_icon_bg_om, R.drawable.ic_launcher_om_foreground, R.string.icon_om),
    Lotus(".IconLotus", R.color.gv_icon_bg_lotus, R.drawable.ic_launcher_lotus_foreground, R.string.icon_lotus),
    Diya(".IconDiya", R.color.gv_icon_bg_diya, R.drawable.ic_launcher_diya_foreground, R.string.icon_diya),
    Chakra(".IconChakra", R.color.gv_icon_bg_chakra, R.drawable.ic_launcher_chakra_foreground, R.string.icon_chakra),
    Feather(".IconFeather", R.color.gv_icon_bg_feather, R.drawable.ic_launcher_feather_foreground, R.string.icon_feather),
    Monogram(".IconMonogram", R.color.gv_icon_bg_monogram, R.drawable.ic_launcher_monogram_foreground, R.string.icon_monogram),
}

/**
 * Switches the launcher icon by enabling one alias and disabling the rest. The package manager remembers the
 * choice, so there is nothing else to store. The launcher may take a moment to redraw, and some launchers drop the
 * old icon from the home screen, so it may need adding again.
 */
object AppIcons {
    private fun component(context: Context, icon: AppIcon) = ComponentName(context.packageName, context.packageName + icon.alias)

    fun current(context: Context): AppIcon {
        val pm = context.packageManager
        return AppIcon.entries.firstOrNull { icon ->
            when (pm.getComponentEnabledSetting(component(context, icon))) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> icon == AppIcon.Classic // as the manifest says
                else -> false
            }
        } ?: AppIcon.Classic
    }

    fun set(context: Context, icon: AppIcon) {
        val pm = context.packageManager
        // Enable the new one first, so there is never a moment with no launcher entry at all.
        pm.setComponentEnabledSetting(component(context, icon), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        AppIcon.entries.filter { it != icon }.forEach {
            pm.setComponentEnabledSetting(component(context, it), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        }
    }

    /**
     * Makes sure the app has a launcher entry. Test builds of 2.3 had other aliases (since removed) and could leave
     * .MainActivity off with none of today's aliases on; then the app would have no icon at all, so bring back Classic.
     */
    fun ensureOne(context: Context) {
        val pm = context.packageManager
        val anyOn = AppIcon.entries.any { icon ->
            when (pm.getComponentEnabledSetting(component(context, icon))) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> icon == AppIcon.Classic
                else -> false
            }
        }
        if (!anyOn) set(context, AppIcon.Classic)
    }
}
