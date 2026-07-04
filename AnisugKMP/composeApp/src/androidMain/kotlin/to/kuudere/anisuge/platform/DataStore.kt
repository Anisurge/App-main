package to.kuudere.anisuge.platform

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

lateinit var androidAppContext: Context

actual fun createDataStore(): DataStore<Preferences> {
    val file = androidAppContext.filesDir.resolve("session.preferences_pb")
    return PreferenceDataStoreFactory.createWithPath(
        corruptionHandler = ReplaceFileCorruptionHandler {
            Log.e("DataStore", "Corrupted session preferences, deleting")
            file.delete()
            androidx.datastore.preferences.core.emptyPreferences()
        },
        produceFile = { file.absolutePath.toPath() }
    )
}
