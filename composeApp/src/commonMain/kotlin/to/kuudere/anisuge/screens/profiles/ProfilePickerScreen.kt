package com.r3ap3redit.anisurgex.screens.profiles

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ViewingProfile
import com.r3ap3redit.anisurgex.data.services.ViewingContextState
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.MizukiUi
import com.r3ap3redit.anisurgex.ui.SafeRequestFocusEffect
import com.r3ap3redit.anisurgex.ui.directionalNavigation
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import kotlinx.coroutines.launch

@Composable
fun ProfilePickerScreen(
    context: ViewingContextState,
    onProfileSelected: () -> Unit,
    onManage: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    service: ViewingFeaturesService = AppComponent.viewingFeaturesService,
) {
    val strings = LocalAppStrings.current.viewing
    val scope = rememberCoroutineScope()
    var pinProfile by remember(context.accountId, context.sessionId, context.apiOrigin) { mutableStateOf<ViewingProfile?>(null) }
    var pin by remember(pinProfile?.id) { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var managing by remember { mutableStateOf(false) }
    val currentOnSelected by rememberUpdatedState(onProfileSelected)
    val currentOnManage by rememberUpdatedState(onManage)

    fun select(profile: ViewingProfile, value: String? = null) {
        if (busy) return
        busy = true
        error = null
        val accountId = context.accountId
        val sessionId = context.sessionId
        val origin = context.apiOrigin
        scope.launch {
            try {
                val result = service.selectProfile(profile.id, value)
                val current = ViewingProfileContext.state.value
                if (current.accountId != accountId || current.sessionId != sessionId || current.apiOrigin != origin) return@launch
                result.fold(
                    onSuccess = {
                        if (!current.locked && current.profileId == profile.id && current.error == null) {
                            pin = ""
                            pinProfile = null
                            if (managing) currentOnManage() else currentOnSelected()
                        }
                    },
                    onFailure = { error = it.message ?: strings.viewingError },
                )
            } finally {
                busy = false
            }
        }
    }

    fun choose(profile: ViewingProfile, forManagement: Boolean = false) {
        if (busy) return
        managing = forManagement
        error = null
        if (forManagement && context.isPrimary && !context.locked && context.profileId == profile.id) {
            currentOnManage()
        } else if (profile.hasPin || (profile.isPrimary && context.familyEnabled == true)) {
            pinProfile = profile
        } else {
            select(profile)
        }
    }

    fun back() {
        if (busy) return
        if (pinProfile != null) {
            pinProfile = null
            pin = ""
            error = null
            managing = false
        } else onDismiss?.invoke()
    }

    PlatformBackHandler(enabled = pinProfile != null || onDismiss != null) { back() }
    ProfilePickerContent(
        context = context,
        pinProfile = pinProfile,
        pin = pin,
        busy = busy,
        error = error,
        onProfileClick = { choose(it) },
        onPinChange = { pin = it.filter { digit -> digit in '0'..'9' }.take(8); error = null },
        onUnlock = { pinProfile?.let { if (isValidProfilePin(pin)) select(it, pin) } },
        onBack = if (pinProfile != null || onDismiss != null) ({ back() }) else null,
        onManage = {
            context.profiles.firstOrNull { it.isPrimary }?.let { choose(it, forManagement = true) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfilePickerContent(
    context: ViewingContextState,
    pinProfile: ViewingProfile?,
    pin: String,
    busy: Boolean,
    error: String?,
    onProfileClick: (ViewingProfile) -> Unit,
    onPinChange: (String) -> Unit,
    onUnlock: () -> Unit,
    onBack: (() -> Unit)?,
    onManage: () -> Unit,
) {
    val strings = LocalAppStrings.current.viewing
    val firstProfileFocus = remember { FocusRequester() }
    val pinFocus = remember { FocusRequester() }
    SafeRequestFocusEffect(
        key = pinProfile?.id ?: context.profiles.firstOrNull()?.id,
        enabled = !busy && context.profiles.isNotEmpty(),
        requester = if (pinProfile == null) firstProfileFocus else pinFocus,
    )
    BoxWithConstraints(
        Modifier.fillMaxSize().background(MizukiUi.Black).testTag("profile-picker").directionalNavigation(),
    ) {
        val compact = maxWidth < 600.dp
        val tileSize = when {
            maxWidth < 380.dp -> 108.dp
            compact -> 128.dp
            maxWidth < 1000.dp -> 144.dp
            else -> 160.dp
        }
        val accent = MizukiUi.Blue
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.34f),
                radius = size.maxDimension * 0.62f,
            ))
            drawRect(Brush.radialGradient(
                colors = listOf(Color(0xFF6366F1).copy(alpha = 0.10f), Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.88f),
                radius = size.maxDimension * 0.55f,
            ))
        }
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = if (compact) 20.dp else 40.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(Res.drawable.logo_txt),
                        contentDescription = "Mizuki",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(20.dp),
                    )
                }
                if (onBack != null) {
                    Box(
                        Modifier.size(48.dp)
                            .mizukiGlass(shape = CircleShape)
                            .clickable(enabled = !busy, onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (pinProfile == null) Icons.Outlined.Close else Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = if (pinProfile == null) strings.close else strings.back,
                            tint = MizukiUi.LabelPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else Spacer(Modifier.height(48.dp))
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (pinProfile == null) {
                    Text(
                        strings.whoIsWatching,
                        Modifier.semantics { heading() },
                        color = MizukiUi.LabelPrimary,
                        fontSize = if (compact) 32.sp else 48.sp,
                        lineHeight = if (compact) 38.sp else 56.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1.2).sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(strings.profilePickerDescription, color = MizukiUi.LabelSecondary, fontSize = 16.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(if (compact) 32.dp else 44.dp))
                    FlowRow(
                        Modifier.widthIn(max = 1120.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 16.dp else 24.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        maxItemsInEachRow = 6,
                    ) {
                        context.profiles.forEachIndexed { index, profile ->
                            ProfileTile(
                                profile = profile,
                                tileSize = tileSize,
                                active = profile.id == context.profileId && !context.locked,
                                protected = profile.hasPin || (profile.isPrimary && context.familyEnabled == true),
                                enabled = !busy,
                                focusRequester = if (index == 0) firstProfileFocus else null,
                                onClick = { onProfileClick(profile) },
                            )
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                    if (busy) {
                        CircularProgressIndicator(Modifier.size(26.dp), color = MizukiUi.Blue, strokeWidth = 2.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(strings.loading, color = MizukiUi.LabelSecondary)
                    } else {
                        Row(
                            Modifier.heightIn(min = 48.dp)
                                .mizukiGlass(shape = MizukiUi.CornerPill)
                                .tvFocusableClick(shape = MizukiUi.CornerPill, onClick = onManage)
                                .padding(horizontal = 22.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp), tint = MizukiUi.Blue)
                            Text(strings.manageProfiles, color = MizukiUi.LabelPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Column(
                        Modifier.widthIn(max = 380.dp).fillMaxWidth()
                            .mizukiGlass(shape = MizukiUi.CornerContainer)
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ProfilePortrait(pinProfile, Modifier.size(96.dp))
                        Spacer(Modifier.height(24.dp))
                        Text(
                            strings.profileEnterPin(pinProfile.name),
                            Modifier.semantics { heading() },
                            color = MizukiUi.LabelPrimary,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(strings.profilePinHint, color = MizukiUi.LabelSecondary, fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(24.dp))
                        OutlinedTextField(
                            value = pin,
                            onValueChange = onPinChange,
                            modifier = Modifier.fillMaxWidth().focusRequester(pinFocus).testTag("profile-unlock-pin"),
                            label = { Text(strings.profilePin) },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { if (!busy && isValidProfilePin(pin)) onUnlock() }),
                            singleLine = true,
                            enabled = !busy,
                            isError = error != null,
                            shape = MizukiUi.CornerInput,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onUnlock,
                            enabled = !busy && isValidProfilePin(pin),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = MizukiUi.CornerPill,
                            colors = ButtonDefaults.buttonColors(containerColor = MizukiUi.Blue, contentColor = AppColors.onAccent),
                        ) {
                            if (busy) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(if (busy) strings.loading else strings.switchProfile, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                error?.let {
                    Spacer(Modifier.height(16.dp))
                    Text(it, Modifier.widthIn(max = 420.dp), color = AppColors.error, textAlign = TextAlign.Center)
                }
            }
            Text(
                strings.profilePickerPrivacy,
                Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 24.dp, vertical = 20.dp),
                color = MizukiUi.LabelSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ProfileTile(
    profile: ViewingProfile,
    tileSize: Dp,
    active: Boolean,
    protected: Boolean,
    enabled: Boolean,
    focusRequester: FocusRequester?,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current.viewing
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (hovered && enabled) 1.035f else 1f, tween(160), label = "profile-hover")
    val profileState = listOfNotNull(
        if (active) strings.profileCurrent else null,
        if (protected) strings.profilePinProtected else null,
        if (profile.isChild) strings.childProfile else if (profile.isPrimary) strings.primaryProfile else null,
    ).joinToString(". ")
    Column(
        Modifier.width(tileSize).scale(scale)
            .onFocusChanged { focused = it.hasFocus }
            .hoverable(interaction, enabled)
            .testTag("profile-${profile.id}")
            .semantics { role = Role.Button; stateDescription = profileState }
            .tvFocusableClick(
                enabled = enabled,
                shape = MizukiUi.CornerContainer,
                focusColor = MizukiUi.Blue,
                glowColor = MizukiUi.Blue.copy(alpha = 0.12f),
                scaleOnFocus = 1.035f,
                focusRequester = focusRequester,
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.mizukiGlass(shape = MizukiUi.CornerCard, selected = active || focused || hovered).padding(3.dp)
        ) {
            ProfilePortrait(
                profile,
                Modifier.fillMaxWidth().aspectRatio(1f)
                    .border(if (hovered || focused) 2.dp else 0.dp, if (hovered || focused) MizukiUi.LabelPrimary else Color.Transparent, MizukiUi.CornerCard),
            )
            if (active) {
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(8.dp).size(26.dp).clip(CircleShape).background(MizukiUi.Blue),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Check, contentDescription = null, tint = AppColors.onAccent, modifier = Modifier.size(17.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(profile.name, color = MizukiUi.LabelPrimary, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        Row(
            Modifier.padding(top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (protected) Icon(Icons.Outlined.Lock, null, Modifier.size(13.dp), tint = MizukiUi.LabelSecondary)
            Text(
                if (profile.isChild) strings.childProfile else if (profile.isPrimary) strings.primaryProfile else strings.profileStandard,
                color = MizukiUi.LabelSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun ProfilePortrait(profile: ViewingProfile, modifier: Modifier = Modifier) {
    val colors = listOf(Color(0xFF237F92), Color(0xFFB97A36), Color(0xFF8750A7), Color(0xFF3C739F), Color(0xFFA45463), Color(0xFF4D8469))
    val color = colors[(profile.id.hashCode() and Int.MAX_VALUE) % colors.size]
    Box(modifier.clip(MizukiUi.CornerCard).background(Brush.linearGradient(listOf(color, color.copy(red = color.red * 0.6f, green = color.green * 0.6f, blue = color.blue * 0.6f))))) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.07f), radius = size.width * 0.65f, center = Offset(size.width * 0.1f, 0f))
            val eyeY = size.height * 0.43f
            val ink = Color.White.copy(alpha = 0.94f)
            drawCircle(ink, size.width * 0.032f, Offset(size.width * 0.34f, eyeY))
            drawCircle(ink, size.width * 0.032f, Offset(size.width * 0.66f, eyeY))
            drawArc(
                color = ink,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(size.width * 0.32f, size.height * 0.46f),
                size = Size(size.width * 0.36f, size.height * 0.24f),
                style = Stroke(width = size.width * 0.025f, cap = StrokeCap.Round),
            )
        }
        profile.avatarUrl?.takeIf { it.startsWith("https://") || it.startsWith("http://") }?.let { url ->
            AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}
