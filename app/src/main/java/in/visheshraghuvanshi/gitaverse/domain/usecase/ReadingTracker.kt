package `in`.visheshraghuvanshi.gitaverse.domain.usecase

import `in`.visheshraghuvanshi.gitaverse.domain.model.ReadingLog
import `in`.visheshraghuvanshi.gitaverse.domain.model.ReadingProgress
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import kotlin.math.max

/**
 * Records that a verse was read on [today] (an epoch day).
 *  - the chapter's read count is the number of different verses read in it, so jumping straight to verse 66
 *    (verse of the day, a search result) counts one verse, not 66
 *  - the verse becomes the "continue here" position
 *  - the streak grows by one on the first read of a new consecutive day, and restarts after a gap
 *  - today's verse set counts each verse once, however often it is reopened
 */
fun ReadingLog.recordRead(id: VerseId, today: Long): ReadingLog {
    val read = (readVerses[id.chapter] ?: (1..(versesRead[id.chapter] ?: 0)).toSet()) + id.verse
    // A last day after today means the clock went back (flying west, a corrected clock): it counts as today, so
    // the streak is kept rather than restarted.
    val streak = when {
        lastActiveDay != null && lastActiveDay >= today -> max(streakDays, 1)
        lastActiveDay == today - 1 -> streakDays + 1
        else -> 1
    }
    return copy(
        versesRead = versesRead + (id.chapter to read.size),
        readVerses = readVerses + (id.chapter to read),
        lastRead = id,
        streakDays = streak,
        lastActiveDay = if (lastActiveDay != null && lastActiveDay > today) lastActiveDay else today,
        todayDay = if (todayDay != null && todayDay > today) todayDay else today,
        todayVerses = if (todayDay != null && todayDay >= today) todayVerses + id else setOf(id),
    )
}

/** The reader's progress as seen on [today]: an expired streak shows 0 and yesterday's count is cleared. */
fun ReadingLog.toProgress(today: Long): ReadingProgress {
    val streakAlive = lastActiveDay != null && lastActiveDay >= today - 1
    return ReadingProgress(
        versesRead = versesRead,
        lastRead = lastRead,
        streakDays = if (streakAlive) streakDays else 0,
        versesToday = if (todayDay != null && todayDay >= today) todayVerses.size else 0,
    )
}
