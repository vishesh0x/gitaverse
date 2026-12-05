package `in`.visheshraghuvanshi.gitaverse.data.local

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore

/**
 * The single on-device preferences file. Nothing here ever leaves the phone.
 *
 * A damaged file (the phone ran out of space mid-write, a bad restore) is replaced with an empty one: the app then
 * starts like a fresh install instead of crashing on every launch, which would leave clearing its data as the only way
 * out. The reader's own backups (Me > Backup) bring their notes back.
 */
val Context.userDataStore by preferencesDataStore(
    name = "gitaverse_user",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
