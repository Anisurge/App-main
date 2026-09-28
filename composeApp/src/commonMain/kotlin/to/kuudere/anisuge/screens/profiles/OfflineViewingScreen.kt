package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.home.DownloadsTab
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.MizukiUi
import kotlinx.coroutines.launch

@Composable
fun OfflineViewingScreen(onWatchOffline: (String, Int, String, String) -> Unit, onExit: () -> Unit) {
    val strings = LocalAppStrings.current.viewing
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                strings.offlineViewing,
                Modifier.weight(1f),
                color = MizukiUi.LabelPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
            )
            Row(
                Modifier
                    .height(38.dp)
                    .mizukiGlass(shape = RoundedCornerShape(999.dp))
                    .clickable(enabled = !checking) {
                        checking = true
                        scope.launch {
                            try { AppComponent.viewingFeaturesService.refreshProfiles() }
                            finally { checking = false }
                        }
                    }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                if (checking) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = MizukiUi.Blue,
                    )
                }
                Text(
                    strings.retry,
                    color = MizukiUi.LabelPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Box(Modifier.weight(1f)) { DownloadsTab(onWatchOffline = onWatchOffline, onExit = onExit) }
    }
}
