package `in`.visheshraghuvanshi.gitaverse.core.icon

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import `in`.visheshraghuvanshi.gitaverse.R

/** The launcher icons on offer. Each is an activity-alias in the manifest; [alias] is its name. */
enum class AppIcon(val alias: String, @ColorRes val background: Int, @StringRes val label: Int) {
    Classic(".MainActivity", R.color.gv_icon_bg, R.string.icon_classic),
    Saffron(".IconSaffron", R.color.gv_icon_bg_saffron, R.string.icon_saffron),
    Lotus(".IconLotus", R.color.gv_icon_bg_lotus, R.string.icon_lotus),
    Sky(".IconSky", R.color.gv_icon_bg_sky, R.string.icon_sky),
    Leaf(".IconLeaf", R.color.gv_icon_bg_leaf, R.string.icon_leaf),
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
}
