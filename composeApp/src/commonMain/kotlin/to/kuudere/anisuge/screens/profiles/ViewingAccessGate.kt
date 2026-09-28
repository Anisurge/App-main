package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.theme.AppColors
import kotlinx.coroutines.launch

@Composable
fun ViewingAccessGate(
    primaryOnly: Boolean = false,
    onProfiles: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val strings = LocalAppStrings.current.viewing
    val context by ViewingProfileContext.state.collectAsState()
    val scope = rememberCoroutineScope()
    when {
        context.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        context.locked || context.profileId == null || context.error != null -> {
            Column(
                Modifier.fillMaxSize().background(AppColors.background).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                Text(if (context.error == null) strings.profileLocked else strings.profileUnavailableDescription)
                Button(onClick = {
                    if (context.error == null) onProfiles()
                    else scope.launch { AppComponent.viewingFeaturesService.refreshProfiles() }
                }) { Text(if (context.error == null) strings.chooseProfile else strings.retry) }
            }
        }
        primaryOnly && !context.isPrimary -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Text(strings.primaryOnly)
            Button(onClick = onProfiles) { Text(strings.switchProfile) }
        }
        else -> content()
    }
}

@Composable
fun ProfileContentGate(animeId: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    val strings = LocalAppStrings.current.viewing
    val context by ViewingProfileContext.state.collectAsState()
    val expected = remember(context.generation) { ViewingProfileContext.snapshotExpectation() }
    var allowed by remember(animeId, context.generation) { mutableStateOf(expected?.isChild == false) }
    var loading by remember(animeId, context.generation) { mutableStateOf(expected?.isChild == true) }
    var error by remember(animeId, context.generation) { mutableStateOf<String?>(null) }
    LaunchedEffect(animeId, expected) {
        if (expected?.isChild != true) return@LaunchedEffect
        val result = AppComponent.viewingFeaturesService.checkContent(animeId, expected)
        if (!ViewingProfileContext.isCurrent(expected)) return@LaunchedEffect
        allowed = result.getOrNull()?.allowed == true
        error = result.getOrNull()?.reason ?: result.exceptionOrNull()?.message
        loading = false
    }
    when {
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        !allowed -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Text(strings.contentRestricted)
            error?.let { Text(it, color = AppColors.textMuted) }
            Button(onClick = onBack) { Text(strings.back) }
        }
        else -> content()
    }
}
