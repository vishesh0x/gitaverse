package `in`.visheshraghuvanshi.gitaverse.core.locale

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.content.edit
import java.util.Locale

/** The languages the interface is translated into, as language tags. */
object AppLanguages {
    const val ENGLISH = "en"
    const val HINDI = "hi"
    val all = listOf(ENGLISH, HINDI)

    /** "hi" when the resources are in Hindi, otherwise "en" (English is the fallback for every other language). */
    fun of(configuration: Configuration): String = if (configuration.locales[0].language == HINDI) HINDI else ENGLISH
}

/** What the screens use to read and change the interface language. A fake can stand in for it in tests. */
interface AppLanguageController {
    /** "en" or "hi". */
    val current: String
    fun set(tag: String)
}

/** Used when nothing is provided (previews, tests): it remembers the choice but changes nothing. */
class InMemoryAppLanguage(override var current: String = AppLanguages.ENGLISH) : AppLanguageController {
    override fun set(tag: String) { current = tag }
}

val LocalAppLanguage = staticCompositionLocalOf<AppLanguageController> { InMemoryAppLanguage() }

/**
 * The real switch. On Android 13+ the system keeps the app's language (the same setting as Settings > Apps > GitaVerse >
 * Language) and restarts the screen by itself; if a screen ever misses that restart, the next tap restarts it here.
 * Older phones have no such setting, so the choice is saved here; the screen is restarted to pick it up. Either way
 * [wrap] applies the saved language when the activity starts.
 */
class ActivityAppLanguage(private val activity: Activity) : AppLanguageController {
    override val current: String get() = AppLanguages.of(activity.resources.configuration)

    override fun set(tag: String) {
        if (tag == current || tag !in AppLanguages.all) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = activity.getSystemService(LocaleManager::class.java)
            val requested = LocaleList.forLanguageTags(tag)
            if (localeManager.applicationLocales == requested) {
                // The system already has this language saved, but this screen is still showing the other one: it missed
                // the restart (for example the change arrived while the app sat in the background). Setting the same
                // value again would do nothing, which is how the language button used to seem stuck. Restart it now;
                // [wrap] makes sure the new screen uses the saved language.
                activity.recreate()
            } else {
                localeManager.applicationLocales = requested
            }
        } else {
            prefs(activity).edit { putString(KEY, tag) }
            activity.recreate()
        }
    }

    companion object {
        private const val FILE = "gitaverse_language"
        private const val KEY = "language"

        private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

        /**
         * Use from `attachBaseContext`. Gives the screen the language the reader chose: on Android 13+ the one the
         * system keeps for the app (normally already applied, this only covers a screen that started with a stale
         * configuration), on older phones the one saved here.
         */
        fun wrap(base: Context): Context {
            val tag = savedTag(base) ?: return base
            if (base.resources.configuration.locales[0].language == tag) return base
            val configuration = Configuration(base.resources.configuration)
            configuration.setLocale(Locale.forLanguageTag(tag))
            return base.createConfigurationContext(configuration)
        }

        private fun savedTag(context: Context): String? {
            val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.getSystemService(LocaleManager::class.java)?.applicationLocales
                    ?.takeIf { !it.isEmpty }?.get(0)?.language
            } else {
                prefs(context).getString(KEY, null)
            }
            return tag?.takeIf { it in AppLanguages.all }
        }
    }
}

/** True when the interface is in Hindi, so content with a Hindi version (chapter intros, study aids) shows it. */
@Composable
fun isHindiInterface(): Boolean = AppLanguages.of(LocalConfiguration.current) == AppLanguages.HINDI
