package `in`.visheshraghuvanshi.gitaverse

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import `in`.visheshraghuvanshi.gitaverse.data.repository.DataStoreUserRepository
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Opening one late verse (verse of the day, a search hit) must not mark the whole chapter as read. */
class ReadingProgressStorageTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun readVersesSurviveStorageAndCountOnce() = runBlocking {
        val store = PreferenceDataStoreFactory.create(produceFile = { File(tmp.root, "user.preferences_pb") })
        val repo = DataStoreUserRepository(store, Json { ignoreUnknownKeys = true })
        repo.markVerseRead(VerseId(18, 66))
        repo.markVerseRead(VerseId(18, 1))
        repo.markVerseRead(VerseId(18, 66))
        assertEquals(2, repo.progress.first().versesRead[18])
    }
}
