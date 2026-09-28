package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.MizukiUi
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
        context.loading -> Box(Modifier.fillMaxSize().background(MizukiUi.Black), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MizukiUi.Blue)
        }
        context.locked || context.profileId == null || context.error != null -> {
            val unavailable = context.error != null
            ViewingGateCard(
                icon = if (unavailable) Icons.Outlined.CloudOff else Icons.Outlined.Lock,
                title = if (unavailable) strings.profileUnavailable else strings.profileLocked,
                message = if (unavailable) strings.profileUnavailableDescription else null,
                buttonLabel = if (unavailable) strings.retry else strings.chooseProfile,
                onClick = {
                    if (unavailable) scope.launch { AppComponent.viewingFeaturesService.refreshProfiles() }
                    else onProfiles()
                },
            )
        }
        primaryOnly && !context.isPrimary -> ViewingGateCard(
            icon = Icons.Outlined.Person,
            title = strings.primaryOnly,
            message = null,
            buttonLabel = strings.switchProfile,
            onClick = onProfiles,
        )
        else -> content()
    }
}

@Composable
private fun ViewingGateCard(
    icon: ImageVector,
    title: String,
    message: String?,
    buttonLabel: String,
    onClick: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(MizukiUi.Black), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .widthIn(max = 380.dp)
                .padding(24.dp)
                .mizukiGlass(shape = MizukiUi.CornerContainer)
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(58.dp).clip(CircleShape).background(MizukiUi.Blue.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MizukiUi.Blue, modifier = Modifier.size(26.dp))
            }
            Text(
                title,
                color = MizukiUi.LabelPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            message?.let {
                Text(
                    it,
                    color = MizukiUi.LabelSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Button(
                onClick = onClick,
                shape = MizukiUi.CornerPill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MizukiUi.Blue,
                    contentColor = AppColors.onAccent,
                ),
            ) {
                Text(buttonLabel, fontWeight = FontWeight.SemiBold)
            }
        }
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
        loading -> Box(Modifier.fillMaxSize().background(MizukiUi.Black), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MizukiUi.Blue)
        }
        !allowed -> ViewingGateCard(
            icon = Icons.Outlined.Shield,
            title = strings.contentRestricted,
            message = error,
            buttonLabel = strings.back,
            onClick = onBack,
        )
        else -> content()
    }
}
