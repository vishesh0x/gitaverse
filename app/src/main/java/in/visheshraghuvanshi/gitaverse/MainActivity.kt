package `in`.visheshraghuvanshi.gitaverse

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import `in`.visheshraghuvanshi.gitaverse.core.input.AppShortcut
import `in`.visheshraghuvanshi.gitaverse.core.window.AppWindows
import `in`.visheshraghuvanshi.gitaverse.ui.components.DefaultTextScale
import `in`.visheshraghuvanshi.gitaverse.ui.components.biggerTextScale
import `in`.visheshraghuvanshi.gitaverse.ui.components.smallerTextScale
import `in`.visheshraghuvanshi.gitaverse.domain.model.ThemeMode
import androidx.compose.ui.graphics.toArgb
import android.content.Context
import `in`.visheshraghuvanshi.gitaverse.core.input.KeyShortcuts
import `in`.visheshraghuvanshi.gitaverse.core.input.LocalKeyShortcuts
import `in`.visheshraghuvanshi.gitaverse.core.input.ShortcutKeys
import `in`.visheshraghuvanshi.gitaverse.core.locale.LocalAppLanguage
import `in`.visheshraghuvanshi.gitaverse.core.locale.ActivityAppLanguage
import androidx.compose.runtime.CompositionLocalProvider
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import `in`.visheshraghuvanshi.gitaverse.ui.navigation.AppRoot
import `in`.visheshraghuvanshi.gitaverse.ui.theme.DarkColors
import `in`.visheshraghuvanshi.gitaverse.ui.theme.GitaVerseTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LightColors
import `in`.visheshraghuvanshi.gitaverse.ui.theme.isDarkTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val container get() = (application as GitaVerseApp).container
    private val appLanguage by lazy { ActivityAppLanguage(this) }
    private val keyShortcuts = KeyShortcuts()
    private var fullScreen = false

    /** Applies the language the reader chose in the app (on phones older than Android 13; newer ones do it themselves). */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(ActivityAppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must come before super.onCreate. The splash stays up until the saved settings are read, so the app never
        // flashes the welcome tour (or the wrong theme) for a moment before showing the right screen.
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Edge-to-edge from the very first frame; the effect below then matches bar icons to the chosen theme.
        enableEdgeToEdge()

        // Shortcuts that work on every screen and need the activity or the saved settings. Screens register first
        // with a higher priority (the reader shows the new text size, for example), so this is only the fallback.
        keyShortcuts.register(KeyShortcuts.APP) { shortcut ->
            when (shortcut) {
                AppShortcut.TextBigger, AppShortcut.TextSmaller, AppShortcut.TextDefault -> {
                    lifecycleScope.launch {
                        val current = container.userRepository.settings.first().textScale
                        container.userRepository.setTextScale(
                            when (shortcut) {
                                AppShortcut.TextBigger -> biggerTextScale(current)
                                AppShortcut.TextSmaller -> smallerTextScale(current)
                                else -> DefaultTextScale
                            },
                        )
                    }
                    true
                }
                AppShortcut.NewWindow -> { AppWindows.open(this); true }
                AppShortcut.FullScreen -> { setFullScreen(!fullScreen); true }
                else -> false
            }
        }
        // A new window or a launcher shortcut says where to open; a restored window is already where it was.
        val launchRequest = if (savedInstanceState == null) AppWindows.requestFrom(intent) else null

        var ready = false
        splash.setKeepOnScreenCondition { !ready }
        splash.setOnExitAnimationListener { provider ->
            // The splash must always go, or it can stay over the app after a long time in the background. The fade-out
            // removes it when it ends, but an animation can be cancelled (window replaced, animations off, view
            // detached) and then its end action never runs. So it is also removed shortly after the fade should end.
            var removed = false
            val remove = {
                if (!removed) {
                    removed = true
                    try { provider.remove() } catch (_: Exception) {}
                }
            }
            window.decorView.postDelayed({ remove() }, SPLASH_FADE_MS + 200)
            // The system can hand over a splash with no icon (e.g. when the app is restored after Android killed it).
            // Reading iconView then throws a NullPointerException, which used to crash the app. The zoom is only
            // decoration, so skip it if it fails.
            try {
                provider.iconView.animate().scaleX(1.25f).scaleY(1.25f).setDuration(SPLASH_FADE_MS).start()
            } catch (_: Exception) {
            }
            try {
                provider.view.animate().alpha(0f).setDuration(SPLASH_FADE_MS).withEndAction { remove() }.start()
            } catch (_: Exception) {
                remove()
            }
        }

        lifecycleScope.launch {
            container.legacyMigrationJob.join() // returning 1.x readers: their data is in before anything is shown
            val first = container.userRepository.settings.first()
            val deepLink = try {
                launchRequest?.resolve(container.contentRepository, container.userRepository)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("GitaVerse", "Could not open $launchRequest", e)
                null
            }
            // Colour the window for the reader's own theme before the first frame, not the phone's: a phone in
            // light mode with the app set to dark would otherwise show a light flash behind the first screen.
            val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val firstDark = when (first.themeMode) { ThemeMode.Dark -> true; ThemeMode.Light -> false; ThemeMode.System -> systemDark }
            window.setBackgroundDrawable(ColorDrawable(windowBackground(firstDark, first.amoled)))
            setContent {
                // The theme follows the reader's choices (System / Light / Dark and the colour palette) live.
                val settings by container.userRepository.settings.collectAsStateWithLifecycle(initialValue = first)
                val dark = isDarkTheme(settings.themeMode)

                // Status and navigation bar icons must match the app's theme, not just the phone's.
                val amoled = dark && settings.amoled
                DisposableEffect(dark, amoled) {
                    // The window colour shows behind screen transitions, so it follows the AMOLED switch too.
                    window.setBackgroundDrawable(ColorDrawable(windowBackground(dark, amoled)))
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                        navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    )
                    onDispose {}
                }

                CompositionLocalProvider(LocalAppLanguage provides appLanguage, LocalKeyShortcuts provides keyShortcuts) {
                    GitaVerseTheme(mode = settings.themeMode, palette = settings.palette, amoled = settings.amoled) {
                        AppRoot(onboardingDone = settings.onboardingDone, deepLink = deepLink)
                    }
                }
            }
            ready = true
        }
    }

    /**
     * Keyboard shortcuts. This only sees keys that nothing on screen used: a focused text field keeps its letters, and
     * a focused button keeps Enter and Space, so shortcuts never get in the way of typing or of pressing a control.
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        // Esc leaves full screen before it does anything else, as in a browser.
        if (keyCode == KeyEvent.KEYCODE_ESCAPE && fullScreen) {
            setFullScreen(false)
            return true
        }
        if (event.repeatCount == 0) {
            val shortcut = ShortcutKeys.forKey(keyCode, event.isCtrlPressed, event.isShiftPressed, event.isAltPressed, event.isMetaPressed)
            if (shortcut != null && keyShortcuts.dispatch(shortcut)) return true
        }
        return super.onKeyDown(keyCode, event)
    }

    /**
     * Full screen. In a desktop or split-screen window Android 14+ can make the window itself fill the display
     * (and put it back afterwards); otherwise the status and navigation bars are hidden until a swipe brings them back.
     */
    private fun setFullScreen(on: Boolean) {
        if (on == fullScreen) return
        fullScreen = on
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && isInMultiWindowMode) {
            requestFullscreenMode(
                if (on) android.app.Activity.FULLSCREEN_MODE_REQUEST_ENTER else android.app.Activity.FULLSCREEN_MODE_REQUEST_EXIT,
                null,
            )
        } else {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (on) {
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // The reader may have changed the notification permission in system settings while we were away.
        lifecycleScope.launch {
            try {
                container.reminderCoordinator.refresh()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.w("GitaVerse", "Reminder refresh failed", e)
            }
        }
    }
}

private const val SPLASH_FADE_MS = 280L

/** The colour behind every screen: the theme's background, or pure black for AMOLED. */
private fun windowBackground(dark: Boolean, amoled: Boolean): Int = when {
    dark && amoled -> Color.BLACK
    dark -> DarkColors.background.toArgb()
    else -> LightColors.background.toArgb()
}
