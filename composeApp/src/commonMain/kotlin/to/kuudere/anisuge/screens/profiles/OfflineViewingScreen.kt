package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.home.DownloadsTab
import kotlinx.coroutines.launch

@Composable
fun OfflineViewingScreen(onWatchOffline: (String, Int, String, String) -> Unit, onExit: () -> Unit) {
    val strings = LocalAppStrings.current.viewing
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(strings.offlineViewing, Modifier.weight(1f))
            Button(onClick = {
                checking = true
                scope.launch {
                    try { AppComponent.viewingFeaturesService.refreshProfiles() }
                    finally { checking = false }
                }
            }, enabled = !checking) { Text(strings.retry) }
        }
        Box(Modifier.weight(1f)) { DownloadsTab(onWatchOffline = onWatchOffline, onExit = onExit) }
    }
}
