package `in`.visheshraghuvanshi.gitaverse.core.window

import android.content.Context
import android.content.Intent
import android.util.Log
import `in`.visheshraghuvanshi.gitaverse.MainActivity

/** Where a new window should open: a chapter, or one verse of it. */
data class DeepLink(val chapter: Int, val verse: Int? = null)

/**
 * Opening GitaVerse in more than one window. On a desktop (Googlebook, ChromeOS, a connected display) or in split
 * screen the new window opens beside this one; on a phone held normally Android simply opens it on top, and Back or
 * the recents screen returns to the first one.
 */
object AppWindows {
    private const val EXTRA_CHAPTER = "in.visheshraghuvanshi.gitaverse.extra.CHAPTER"
    private const val EXTRA_VERSE = "in.visheshraghuvanshi.gitaverse.extra.VERSE"

    fun open(context: Context, link: DeepLink? = null) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
            link?.let { putExtra(EXTRA_CHAPTER, it.chapter) }
            link?.verse?.let { putExtra(EXTRA_VERSE, it) }
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.w("GitaVerse", "Could not open a new window", e)
        }
    }

    /** The chapter or verse a window was opened for, if any. Anything out of range is ignored. */
    fun linkFrom(intent: Intent?): DeepLink? {
        val chapter = intent?.getIntExtra(EXTRA_CHAPTER, 0) ?: return null
        if (chapter !in 1..18) return null
        val verse = intent.getIntExtra(EXTRA_VERSE, 0).takeIf { it >= 1 }
        return DeepLink(chapter, verse)
    }
}
