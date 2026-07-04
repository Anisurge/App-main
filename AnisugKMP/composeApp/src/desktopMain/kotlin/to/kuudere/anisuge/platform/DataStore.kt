package to.kuudere.anisuge.platform

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

actual fun createDataStore(): DataStore<Preferences> {
    val homeDir = System.getProperty("user.home") ?: "."
    val pathStr = "$homeDir/.local/share/anisuge/session.preferences_pb"
    val file = java.io.File(pathStr)
    file.parentFile?.mkdirs()
    return PreferenceDataStoreFactory.createWithPath(
        corruptionHandler = ReplaceFileCorruptionHandler {
            file.delete()
            androidx.datastore.preferences.core.emptyPreferences()
        },
        produceFile = { pathStr.toPath() }
    )
}
