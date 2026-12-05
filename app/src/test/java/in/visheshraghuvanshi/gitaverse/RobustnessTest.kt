package `in`.visheshraghuvanshi.gitaverse

import android.os.Looper
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import `in`.visheshraghuvanshi.gitaverse.data.repository.DataStoreUserRepository
import `in`.visheshraghuvanshi.gitaverse.domain.model.SavedVerse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.BackupData
import `in`.visheshraghuvanshi.gitaverse.feature.me.MeViewModel
import `in`.visheshraghuvanshi.gitaverse.testing.FakeContentRepository
import `in`.visheshraghuvanshi.gitaverse.testing.FakeUserRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** Damaged or made-up data: the app keeps going and never quietly loses the reader's own data. */
@RunWith(RobolectricTestRunner::class)
class RobustnessTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun aDamagedSavedListIsKeptAsideBeforeTheNextSave() = runBlocking {
        val store = PreferenceDataStoreFactory.create(produceFile = { File(tmp.root, "user.preferences_pb") })
        val repo = DataStoreUserRepository(store, Json { ignoreUnknownKeys = true })
        store.edit { it[stringPreferencesKey("saved")] = "[{broken" }
        assertEquals(emptyList<SavedVerse>(), repo.saved.first()) // shown as empty, not a crash
        repo.toggleSaved(VerseId(2, 47))
        assertEquals(listOf(VerseId(2, 47)), repo.saved.first().map { it.id })
        assertEquals("[{broken", store.data.first()[stringPreferencesKey("saved_unreadable")])
    }

    @Test fun readableValuesAreNotCopied() = runBlocking {
        val store = PreferenceDataStoreFactory.create(produceFile = { File(tmp.root, "user.preferences_pb") })
        val repo = DataStoreUserRepository(store, Json { ignoreUnknownKeys = true })
        repo.toggleSaved(VerseId(2, 47))
        repo.setNote(VerseId(2, 47), "first")
        repo.setNote(VerseId(2, 47), "second")
        assertNull(store.data.first()[stringPreferencesKey("notes_unreadable")])
        assertNull(store.data.first()[stringPreferencesKey("saved_unreadable")])
    }

    @Test fun outOfRangeStoredSettingsAreClamped() = runBlocking {
        val store = PreferenceDataStoreFactory.create(produceFile = { File(tmp.root, "user.preferences_pb") })
        val repo = DataStoreUserRepository(store, Json { ignoreUnknownKeys = true })
        store.edit {
            it[floatPreferencesKey("text_scale")] = Float.NaN
            it[intPreferencesKey("daily_goal")] = 0
            it[intPreferencesKey("reminder_minutes")] = 99_999
            it[stringPreferencesKey("app_theme")] = "SomeFutureTheme"
        }
        val s = repo.settings.first()
        assertEquals(1f, s.textScale)
        assertEquals(1, s.dailyGoal)
        assertEquals(24 * 60 - 1, s.reminderMinutes)
        assertEquals(`in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme.GitaVerse, s.theme)
    }

    @Test fun aBackupCannotAddVersesThatDoNotExist() {
        val user = FakeUserRepository()
        val vm = MeViewModel(FakeContentRepository(), user)
        val backup = BackupData(
            saved = listOf(SavedVerse(VerseId(1, 1), 1L), SavedVerse(VerseId(1, 999), 2L), SavedVerse(VerseId(19, 1), 3L)),
            notes = mapOf(VerseId(1, 2) to "kept", VerseId(2, 99) to "ghost"),
        )
        var done = false
        vm.restoreBackup(backup) { done = true }
        repeat(20) { if (!done) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(20) } }
        val saved = runBlocking { user.saved.first() }.map { it.id }
        val notes = runBlocking { user.notes.first() }
        assertEquals(true, VerseId(1, 1) in saved)
        assertEquals(false, VerseId(1, 999) in saved || VerseId(19, 1) in saved)
        assertEquals("kept", notes[VerseId(1, 2)])
        assertNull(notes[VerseId(2, 99)])
    }
}
