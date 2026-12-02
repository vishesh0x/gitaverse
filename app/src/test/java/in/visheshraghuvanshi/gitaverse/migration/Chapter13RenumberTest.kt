package `in`.visheshraghuvanshi.gitaverse.migration

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import `in`.visheshraghuvanshi.gitaverse.data.migration.LegacyUserData
import `in`.visheshraghuvanshi.gitaverse.data.repository.DataStoreUserRepository
import `in`.visheshraghuvanshi.gitaverse.domain.model.SavedVerse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** 2.0.1 numbered chapter 13 from 1 to 35; the content now uses the standard 1 to 34, and the reader's data follows. */
class Chapter13RenumberTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun repo(): DataStoreUserRepository {
        val store = PreferenceDataStoreFactory.create(produceFile = { File(tmp.root, "user.preferences_pb") })
        return DataStoreUserRepository(store, Json { ignoreUnknownKeys = true; coerceInputValues = true })
    }

    /** A 2.0.1 reader: imported (nothing from 1.x), then saved, wrote notes and read in chapter 13. */
    private fun oldReader(): DataStoreUserRepository = repo().also { r ->
        runBlocking {
            r.importLegacy(LegacyUserData(favorites = emptyList()))
            r.restoreSaved(SavedVerse(VerseId(13, 35), 1_000))
            r.restoreSaved(SavedVerse(VerseId(13, 2), 2_000))
            r.restoreSaved(SavedVerse(VerseId(2, 47), 3_000))
            r.setNote(VerseId(13, 1), "the question")
            r.setNote(VerseId(13, 2), "the answer")
            r.setNote(VerseId(13, 14), "fourteen")
            r.setNote(VerseId(12, 1), "untouched")
            r.markVerseRead(VerseId(13, 35))
        }
    }

    @Test fun savedVersesNotesAndProgressMoveDownByOne() = runBlocking {
        val r = oldReader()
        r.renumberChapter13IfNeeded()

        assertEquals(setOf(VerseId(13, 34), VerseId(13, 1), VerseId(2, 47)), r.saved.first().map { it.id }.toSet())
        val notes = r.notes.first()
        assertEquals("the question\n\nthe answer", notes[VerseId(13, 1)])
        assertEquals("fourteen", notes[VerseId(13, 13)])
        assertEquals("untouched", notes[VerseId(12, 1)])
        assertEquals(VerseId(13, 34), r.progress.first().lastRead)
    }

    @Test fun itRunsOnlyOnce() = runBlocking {
        val r = oldReader()
        r.renumberChapter13IfNeeded()
        r.renumberChapter13IfNeeded()
        assertEquals("fourteen", r.notes.first()[VerseId(13, 13)])
    }

    @Test fun itWaitsForTheOneDotXImport() = runBlocking {
        val r = repo()
        r.restoreSaved(SavedVerse(VerseId(13, 5), 1_000))
        r.renumberChapter13IfNeeded() // 1.x data not in yet: nothing moves, and it is not marked as done
        assertEquals(VerseId(13, 5), r.saved.first().single { it.id.chapter == 13 }.id)
        r.importLegacy(LegacyUserData(favorites = emptyList()))
        r.renumberChapter13IfNeeded()
        assertEquals(VerseId(13, 4), r.saved.first().single { it.id.chapter == 13 }.id)
    }
}
