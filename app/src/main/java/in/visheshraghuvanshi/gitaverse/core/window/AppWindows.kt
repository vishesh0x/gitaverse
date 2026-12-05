package `in`.visheshraghuvanshi.gitaverse.core.window

import android.content.Context
import android.content.Intent
import android.util.Log
import `in`.visheshraghuvanshi.gitaverse.GitaActivity
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.domain.repository.ContentRepository
import `in`.visheshraghuvanshi.gitaverse.domain.repository.UserRepository
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.resolveVerseOfTheDay
import kotlinx.coroutines.flow.first

/** Where a window opens: a chapter (or one verse of it), or the search screen. */
sealed interface DeepLink {
    data class Chapter(val chapter: Int, val verse: Int? = null) : DeepLink
    data object Search : DeepLink
}

/**
 * What an intent asks for before it is turned into a [DeepLink]. "Continue reading" and "Verse of the day" (the
 * launcher shortcuts) depend on the reader's data, so they are worked out when the window opens.
 */
/** A place to open, with an id so the same place asked for twice (two widget taps) is opened twice. */
data class LinkRequest(val id: Long, val link: DeepLink)

sealed interface LaunchRequest {
    data class Open(val link: DeepLink) : LaunchRequest
    data object ContinueReading : LaunchRequest
    data object VerseOfTheDay : LaunchRequest

    suspend fun resolve(content: ContentRepository, user: UserRepository): DeepLink? = when (this) {
        // A verse past the end of its chapter (a mistyped or made-up link) opens the chapter instead of guessing a
        // verse, which the reader would then count as read.
        is Open -> (link as? DeepLink.Chapter)?.takeIf { it.verse != null && it.verse > (content.chapter(it.chapter)?.verseCount ?: 0) }
            ?.let { DeepLink.Chapter(it.chapter, null) } ?: link
        ContinueReading -> (user.progress.first().lastRead ?: VerseId(1, 1)).let { DeepLink.Chapter(it.chapter, it.verse) }
        VerseOfTheDay -> resolveVerseOfTheDay(content, user)?.id?.let { DeepLink.Chapter(it.chapter, it.verse) }
    }
}

/**
 * Opening GitaVerse in more than one window, and reading what a window or launcher shortcut was opened for. On a
 * desktop (Googlebook, ChromeOS, a connected display) or in split screen a new window opens beside this one; on a phone
 * held normally Android simply opens it on top, and Back or the recents screen returns to the first one.
 */
object AppWindows {
    private const val EXTRA_CHAPTER = "in.visheshraghuvanshi.gitaverse.extra.CHAPTER"
    private const val EXTRA_VERSE = "in.visheshraghuvanshi.gitaverse.extra.VERSE"

    /** Actions of the launcher shortcuts (res/xml/shortcuts.xml). */
    const val ACTION_CONTINUE_READING = "in.visheshraghuvanshi.gitaverse.action.CONTINUE_READING"
    const val ACTION_VERSE_OF_THE_DAY = "in.visheshraghuvanshi.gitaverse.action.VERSE_OF_THE_DAY"
    const val ACTION_SEARCH = "in.visheshraghuvanshi.gitaverse.action.SEARCH"

    fun open(context: Context, link: DeepLink? = null) {
        val intent = Intent(context, GitaActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
            when (link) {
                is DeepLink.Chapter -> {
                    putExtra(EXTRA_CHAPTER, link.chapter)
                    link.verse?.let { putExtra(EXTRA_VERSE, it) }
                }
                DeepLink.Search -> action = ACTION_SEARCH
                null -> Unit
            }
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.w("GitaVerse", "Could not open a new window", e)
        }
    }

    /** What [intent] asks the window to show, if anything. A chapter out of range is ignored. */
    fun requestFrom(intent: Intent?): LaunchRequest? {
        intent ?: return null
        when (intent.action) {
            ACTION_CONTINUE_READING -> return LaunchRequest.ContinueReading
            ACTION_VERSE_OF_THE_DAY -> return LaunchRequest.VerseOfTheDay
            ACTION_SEARCH -> return LaunchRequest.Open(DeepLink.Search)
        }
        // The activity is exported, so any app can start it with any extras. Reading them unpacks the whole bundle,
        // which throws on classes this app does not have: such a request just opens the app as normal.
        val (chapter, verse) = try {
            intent.getIntExtra(EXTRA_CHAPTER, 0) to intent.getIntExtra(EXTRA_VERSE, 0)
        } catch (_: RuntimeException) {
            return null
        }
        if (chapter !in 1..18) return null
        return LaunchRequest.Open(DeepLink.Chapter(chapter, verse.takeIf { it >= 1 }))
    }
}
