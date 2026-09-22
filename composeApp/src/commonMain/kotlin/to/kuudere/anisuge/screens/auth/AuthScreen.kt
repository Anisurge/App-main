package com.r3ap3redit.anisurgex.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo
import anisurge.composeapp.generated.resources.logo_txt
import com.r3ap3redit.anisurgex.platform.TvPairingQrCode
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AppToastHost
import com.r3ap3redit.anisurgex.ui.AppToastKind
import com.r3ap3redit.anisurgex.ui.SafeRequestFocusEffect
import com.r3ap3redit.anisurgex.ui.TvTheme
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import com.r3ap3redit.anisurgex.ui.safeRequestFocus
import com.r3ap3redit.anisurgex.ui.showAppToast
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

// Liquid OS Tokens
private val LiquidAmberPrimary = Color(0xFFF59E0B)
private val LiquidAmberLight = Color(0xFFFBBF24)
private val LiquidTextMuted = Color(0xFF94A3B8)
private val LiquidTextDim = Color(0xFF64748B)

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            focusManager.safeClearFocus(force = true)
            delay(32)
            onLoginSuccess()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbar.showAppToast(message = it, kind = AppToastKind.Error, title = "Sign-in failed")
            viewModel.clearError()
        }
    }

    LaunchedEffect(state.infoMessage) {
        state.infoMessage?.let {
            snackbar.showAppToast(it)
            viewModel.clearInfo()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient)
    ) {
        if (isAndroidTvPlatform) {
            TvPasswordAuthLayout(state = state, viewModel = viewModel)
        } else {
            // Atmospheric Cinematic Backdrop with Deep Blur & Ambient Aura
            Box(modifier = Modifier.fillMaxSize()) {
                coil3.compose.AsyncImage(
                    model = "https://artworks.thetvdb.com/banners/v4/series/424536/posters/64e6a8b95dfad.jpg",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(36.dp)
                )

                // Ambient Radial Light Halo
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LiquidAmberPrimary.copy(alpha = 0.18f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.35f),
                            radius = size.width * 0.55f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF6366F1).copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.75f),
                            radius = size.width * 0.60f
                        )
                    )
                }

                // Dark contrast vignette scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.50f),
                                    Color.Black.copy(alpha = 0.72f),
                                    Color.Black.copy(alpha = 0.90f),
                                )
                            )
                        )
                )
            }

            // Centered Liquid Glass Portal
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                val cardShape = RoundedCornerShape(28.dp)

                // Background glow aura behind the card
                Canvas(
                    modifier = Modifier
                        .size(width = 480.dp, height = 620.dp)
                        .blur(56.dp)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LiquidAmberPrimary.copy(alpha = 0.22f),
                                Color(0xFF4F46E5).copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.width * 0.6f
                        )
                    )
                }

                // Main Floating Liquid Glass Card
                Box(
                    modifier = Modifier
                        .widthIn(max = 450.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 48.dp,
                            shape = cardShape,
                            ambientColor = Color.Black.copy(alpha = 0.95f),
                            spotColor = Color.Black.copy(alpha = 0.85f),
                            clip = false
                        )
                        .clip(cardShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xF0131728),
                                    Color(0xF80B0D18),
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.40f),
                                    Color.White.copy(alpha = 0.08f),
                                )
                            ),
                            cardShape
                        )
                        .padding(horizontal = 36.dp, vertical = 34.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Brand Seal Header
                        BrandSealHeader()

                        Spacer(Modifier.height(26.dp))

                        // Interactive Form Content
                        AuthForm(state = state, viewModel = viewModel, centered = true)
                    }
                }
            }
        }

        AppToastHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }
}

/**
 * Centered Mizuki Brand Seal with Ambient Glow.
 */
@Composable
private fun BrandSealHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            Image(
                painter = painterResource(Res.drawable.logo_txt),
                contentDescription = "Mizuki",
                modifier = Modifier.height(38.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Stream · Discover · Watch Together",
            color = LiquidTextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.8.sp
        )
    }
}

// ── Shared Form Content ───────────────────────────────────────────────────────
@Composable
private fun AuthForm(
    state: AuthUiState,
    viewModel: AuthViewModel,
    centered: Boolean,
    tvMode: Boolean = false,
    externalIdentifierFocus: FocusRequester? = null,
) {
    val localIdFocus = remember { FocusRequester() }
    val identifierFocus = externalIdentifierFocus ?: localIdFocus
    val passwordFocus = remember { FocusRequester() }
    val otpFocus = remember { FocusRequester() }
    val submitFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.mode) {
        if (!tvMode) focusManager.safeClearFocus(force = true)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        if (!tvMode) {
            // Mode Title & Subtitle
            AnimatedContent(
                targetState = state.mode,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
                label = "auth_title",
            ) { mode ->
                Text(
                    text = when (mode) {
                        AuthMode.LOGIN -> "Welcome back"
                        AuthMode.REGISTER -> "Create account"
                        AuthMode.FORGOT_PASSWORD -> "Forgot password"
                        AuthMode.RESET_PASSWORD -> "Reset password"
                        AuthMode.TOTP_CHALLENGE -> "Two-factor authentication"
                    },
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(4.dp))

            AnimatedContent(
                targetState = state.mode,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
                label = "auth_subtitle",
            ) { mode ->
                Text(
                    text = when (mode) {
                        AuthMode.LOGIN -> "Sign in to continue watching"
                        AuthMode.REGISTER -> "Create your Anisurge account"
                        AuthMode.FORGOT_PASSWORD -> "We'll email a secure reset code to your account"
                        AuthMode.RESET_PASSWORD -> "Enter the code from your email and set a new password"
                        AuthMode.TOTP_CHALLENGE -> "Enter the code from your authenticator app"
                    },
                    color = LiquidTextMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Segmented Switcher for Login / Register
            if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.REGISTER) {
                Spacer(Modifier.height(20.dp))
                LiquidAuthSegmentedSwitch(
                    currentMode = state.mode,
                    onSelectMode = { mode ->
                        focusManager.safeClearFocus()
                        viewModel.setMode(mode)
                    }
                )
            }

            Spacer(Modifier.height(22.dp))
        }

        // Register: username
        if (state.mode == AuthMode.REGISTER) {
            LiquidAuthTextField(
                value = state.displayName,
                onValueChange = viewModel::onDisplayNameChange,
                label = "Username",
                placeholder = "3–15 letters or numbers",
                leadingIcon = Icons.Outlined.Person,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            )
            Spacer(Modifier.height(15.dp))

            LiquidAuthTextField(
                value = state.identifier,
                onValueChange = viewModel::onIdentifierChange,
                label = "Email Address",
                placeholder = "Enter your email address",
                leadingIcon = Icons.Outlined.Mail,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                onImeAction = { passwordFocus.safeRequestFocus() },
            )
            Spacer(Modifier.height(15.dp))
        }

        // Identifier field (email or username) — LOGIN & FORGOT_PASSWORD
        if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.FORGOT_PASSWORD) {
            LiquidAuthTextField(
                value = state.identifier,
                onValueChange = viewModel::onIdentifierChange,
                label = if (state.mode == AuthMode.LOGIN) "Email or Username" else "Email Address",
                placeholder = if (state.mode == AuthMode.LOGIN) "Enter your email or username" else "Enter your email address",
                leadingIcon = if (state.mode == AuthMode.LOGIN) Icons.Outlined.Person else Icons.Outlined.Mail,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                onImeAction = {
                    if (state.mode == AuthMode.FORGOT_PASSWORD) viewModel.submit()
                    else passwordFocus.safeRequestFocus()
                },
                focusRequester = identifierFocus,
                fieldModifier = if (state.mode == AuthMode.LOGIN) {
                    Modifier.focusProperties { down = passwordFocus; next = passwordFocus }
                } else Modifier,
                tvMode = tvMode,
            )
            Spacer(Modifier.height(if (tvMode) 18.dp else 15.dp))
        }

        // RESET_PASSWORD / TOTP_CHALLENGE — OTP field
        if (state.mode == AuthMode.RESET_PASSWORD || state.mode == AuthMode.TOTP_CHALLENGE) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
            ) {
                Column {
                    Text(
                        if (state.mode == AuthMode.TOTP_CHALLENGE) "Authenticator Code" else "Verification Code",
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (state.mode == AuthMode.TOTP_CHALLENGE) {
                            "Open your authenticator app for ${state.identifier.ifBlank { "your account" }}."
                        } else {
                            "Check ${state.identifier.ifBlank { "your email" }} for a 6-digit reset code."
                        },
                        color = LiquidTextMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
            }
            Spacer(Modifier.height(15.dp))

            LiquidAuthTextField(
                value = state.otp,
                onValueChange = viewModel::onOtpChange,
                label = "Verification Code",
                placeholder = if (state.mode == AuthMode.TOTP_CHALLENGE) "6-digit code or backup code" else "6-digit email code",
                leadingIcon = Icons.Outlined.VpnKey,
                keyboardType = if (state.mode == AuthMode.TOTP_CHALLENGE) KeyboardType.Text else KeyboardType.Number,
                imeAction = if (state.mode == AuthMode.TOTP_CHALLENGE) ImeAction.Done else ImeAction.Next,
                onImeAction = {
                    if (state.mode == AuthMode.TOTP_CHALLENGE) viewModel.submit()
                    else passwordFocus.safeRequestFocus()
                },
                focusRequester = otpFocus,
            )
            SafeRequestFocusEffect(
                key = state.mode,
                enabled = true,
                delayMs = 100,
                requester = otpFocus,
            )
            Spacer(Modifier.height(15.dp))
        }

        // Password field
        if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.REGISTER || state.mode == AuthMode.RESET_PASSWORD) {
            LiquidAuthTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = if (state.mode == AuthMode.RESET_PASSWORD) "New Password" else "Password",
                placeholder = "Enter your password",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = when (state.mode) {
                    AuthMode.RESET_PASSWORD, AuthMode.REGISTER -> ImeAction.Next
                    else -> ImeAction.Done
                },
                onImeAction = {
                    when (state.mode) {
                        AuthMode.LOGIN -> viewModel.submit()
                        else -> {}
                    }
                },
                focusRequester = passwordFocus,
                fieldModifier = if (state.mode == AuthMode.LOGIN) {
                    Modifier.focusProperties { up = identifierFocus; down = submitFocus; next = submitFocus }
                } else Modifier,
                tvMode = tvMode,
            )
            Spacer(Modifier.height(if (tvMode) 18.dp else 15.dp))
        }

        // Confirm Password field
        if (state.mode == AuthMode.REGISTER || state.mode == AuthMode.RESET_PASSWORD) {
            LiquidAuthTextField(
                value = state.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChange,
                label = "Confirm Password",
                placeholder = if (state.mode == AuthMode.REGISTER) "Confirm your password" else "Confirm your new password",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onImeAction = { viewModel.submit() },
            )
            Spacer(Modifier.height(15.dp))
        }

        // Forgot password link
        if (state.mode == AuthMode.LOGIN) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Forgot password?",
                    color = LiquidAmberLight,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            focusManager.safeClearFocus()
                            viewModel.setMode(AuthMode.FORGOT_PASSWORD)
                        }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        Spacer(Modifier.height(if (tvMode) 12.dp else 6.dp))

        // Primary Action Button (Liquid Glow)
        LiquidAuthButton(
            text = when (state.mode) {
                AuthMode.LOGIN -> "Sign In"
                AuthMode.REGISTER -> "Create Account"
                AuthMode.FORGOT_PASSWORD -> "Send Reset Code"
                AuthMode.RESET_PASSWORD -> "Reset Password"
                AuthMode.TOTP_CHALLENGE -> "Verify & Continue"
            },
            isLoading = state.isLoading,
            onClick = { viewModel.submit() },
            focusRequester = submitFocus,
            tvMode = tvMode,
            passwordFocus = if (state.mode == AuthMode.LOGIN) passwordFocus else null,
        )

        if (!tvMode) {
            Spacer(Modifier.height(16.dp))
            DomainSwitchRow(state = state, viewModel = viewModel)
            Spacer(Modifier.height(12.dp))

            // Toggle back to sign-in / sign-up
            if (state.mode != AuthMode.LOGIN && state.mode != AuthMode.REGISTER) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Back to sign in",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                focusManager.safeClearFocus()
                                viewModel.setMode(AuthMode.LOGIN)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

/**
 * Liquid OS Segmented Switcher for Login vs Register.
 */
@Composable
private fun LiquidAuthSegmentedSwitch(
    currentMode: AuthMode,
    onSelectMode: (AuthMode) -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.75.dp, Color.White.copy(alpha = 0.12f), shape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf(
            AuthMode.LOGIN to "Sign In",
            AuthMode.REGISTER to "Sign Up"
        ).forEach { (mode, label) ->
            val isSelected = currentMode == mode
            val itemShape = RoundedCornerShape(11.dp)

            val animatedBg by animateColorAsState(
                targetValue = if (isSelected) Color.White else Color.Transparent,
                animationSpec = tween(180),
                label = "seg_bg"
            )
            val animatedFg by animateColorAsState(
                targetValue = if (isSelected) Color.Black else LiquidTextMuted,
                animationSpec = tween(180),
                label = "seg_fg"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .then(
                        if (isSelected) {
                            Modifier.shadow(4.dp, itemShape, ambientColor = Color.Black.copy(0.4f))
                        } else Modifier
                    )
                    .clip(itemShape)
                    .background(animatedBg)
                    .clickable { onSelectMode(mode) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = animatedFg,
                    fontSize = 13.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

/**
 * High-End Frosted Glass Input Field.
 */
@Composable
private fun LiquidAuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    focusRequester: FocusRequester? = null,
    fieldModifier: Modifier = Modifier,
    tvMode: Boolean = false,
) {
    var showPassword by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val fieldShape = RoundedCornerShape(if (tvMode) 14.dp else 14.dp)
    val fieldHeight = if (tvMode) 56.dp else 50.dp

    Column {
        Text(
            text = label.uppercase(),
            fontSize = if (tvMode) 13.5.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = if (isFocused) LiquidAmberLight else Color.White.copy(alpha = 0.85f),
            modifier = Modifier.padding(bottom = 6.dp),
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .then(fieldModifier),
            textStyle = TextStyle(
                color = Color.White,
                fontSize = if (tvMode) 16.sp else 15.sp,
                fontWeight = FontWeight.Normal,
            ),
            singleLine = true,
            visualTransformation = if (isPassword && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            interactionSource = interactionSource,
            cursorBrush = SolidColor(LiquidAmberPrimary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(fieldShape)
                        .background(
                            if (isFocused) Color(0x88181D2E)
                            else if (isHovered) Color(0x66181D2E)
                            else Color(0x44181D2E)
                        )
                        .border(
                            width = if (isFocused) 1.5.dp else 0.8.dp,
                            brush = if (isFocused) {
                                Brush.horizontalGradient(
                                    listOf(
                                        LiquidAmberPrimary,
                                        LiquidAmberLight
                                    )
                                )
                            } else if (isHovered) {
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.32f),
                                        Color.White.copy(alpha = 0.14f),
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.16f),
                                        Color.White.copy(alpha = 0.06f),
                                    )
                                )
                            },
                            shape = fieldShape,
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIcon != null) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isFocused) LiquidAmberPrimary.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = leadingIcon,
                                contentDescription = null,
                                tint = if (isFocused) LiquidAmberLight else LiquidTextDim,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = LiquidTextDim,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                            )
                        }
                        innerTextField()
                    }

                    if (isPassword) {
                        IconButton(
                            onClick = { showPassword = !showPassword },
                            modifier = Modifier
                                .size(28.dp)
                                .then(
                                    if (tvMode) {
                                        Modifier.focusProperties { canFocus = false }
                                    } else {
                                        Modifier
                                    }
                                ),
                        ) {
                            Icon(
                                imageVector = if (showPassword) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = if (showPassword) LiquidAmberLight else LiquidTextDim,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        )
    }
}

/**
 * Liquid Spotlight Action Button.
 */
@Composable
private fun LiquidAuthButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    tvMode: Boolean = false,
    passwordFocus: FocusRequester? = null,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val isPressed by inter.collectIsPressedAsState()
    val shape = RoundedCornerShape(14.dp)

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed && !isLoading -> 0.94f
            hovered && !isLoading -> 1.025f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (hovered && !isLoading) {
                    Modifier.shadow(
                        elevation = 12.dp,
                        shape = shape,
                        ambientColor = Color.White.copy(0.3f),
                        spotColor = Color.White.copy(0.2f),
                    )
                } else Modifier
            )
            .clip(shape)
            .background(if (isLoading) Color.White.copy(alpha = 0.65f) else Color.White)
            .border(
                1.dp,
                Color.White.copy(alpha = 0.85f),
                shape
            )
            .hoverable(inter)
            .tvFocusableClick(
                enabled = !isLoading,
                shape = shape,
                interactionSource = inter,
                focusRequester = focusRequester,
                focusProps = {
                    if (passwordFocus != null) up = passwordFocus
                },
                scaleOnFocus = 1.04f,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.Black,
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text = text,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 0.4.sp,
            )
        }
    }
}

// ── TV Cloud QR & Password Auth ───────────────────────────────────────────────
@Composable
private fun TvPasswordAuthLayout(state: AuthUiState, viewModel: AuthViewModel) {
    val focusManager = LocalFocusManager.current
    val identifierFocus = remember { FocusRequester() }
    val qrRefreshFocus = remember { FocusRequester() }

    LaunchedEffect(state.mode) {
        if (state.mode != AuthMode.LOGIN && state.mode != AuthMode.TOTP_CHALLENGE) {
            focusManager.safeClearFocus(force = true)
            viewModel.setMode(AuthMode.LOGIN)
        }
    }

    LaunchedEffect(Unit) {
        if (!state.tvUsePasswordLogin) {
            viewModel.startTvPairing()
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stopTvPairing() }
    }

    LaunchedEffect(state.tvUsePasswordLogin, state.mode) {
        delay(140)
        if (state.tvUsePasswordLogin) {
            runCatching { identifierFocus.requestFocus() }
        } else {
            runCatching { qrRefreshFocus.requestFocus() }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        coil3.compose.AsyncImage(
            model = "https://artworks.thetvdb.com/banners/v4/series/424536/posters/64e6a8b95dfad.jpg",
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Black.copy(alpha = 0.88f),
                        0.5f to Color.Black.copy(alpha = 0.72f),
                        1f to Color.Black.copy(alpha = 0.55f),
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.35f),
                        0.55f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.75f),
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = TvTheme.overscanH,
                    end = TvTheme.overscanH,
                    top = TvTheme.overscanV,
                    bottom = TvTheme.overscanV,
                ),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left — branding
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.logo),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                            )
                        }
                        Image(
                            painter = painterResource(Res.drawable.logo_txt),
                            contentDescription = "Mizuki",
                            modifier = Modifier.height(44.dp).widthIn(max = 280.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Text(
                        text = "Stream, Discover &\nWatch Together",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 44.sp,
                        letterSpacing = (-1).sp,
                    )
                    Text(
                        text = "Sign in with your phone — scan the QR or enter the code. Works on any network.",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        modifier = Modifier.widthIn(max = 440.dp),
                    )
                }

                Text(
                    "Remote · ↑↓ move · OK select",
                    color = Color.White.copy(alpha = 0.35f),
                    fontSize = 13.sp,
                )
            }

            // Right — glass sign-in card
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .widthIn(max = 480.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 36.dp, vertical = 32.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    if (state.tvUsePasswordLogin) "Sign in" else "Link this TV",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (state.tvUsePasswordLogin) {
                        "Welcome back to Anisurge"
                    } else {
                        "Open Anisurge on your phone → Settings → Sessions → Link TV"
                    },
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(24.dp))

                if (state.tvUsePasswordLogin) {
                    AuthForm(
                        state = state,
                        viewModel = viewModel,
                        centered = false,
                        tvMode = true,
                        externalIdentifierFocus = identifierFocus,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Use phone QR instead",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .tvFocusableClick(onClick = { viewModel.setTvUsePasswordLogin(false) })
                            .padding(vertical = 10.dp),
                    )
                } else {
                    TvCloudQrPanel(
                        state = state,
                        onRefresh = { viewModel.startTvPairing() },
                        onPassword = { viewModel.setTvUsePasswordLogin(true) },
                        refreshFocus = qrRefreshFocus,
                    )
                }
            }
        }
    }
}

@Composable
private fun TvCloudQrPanel(
    state: AuthUiState,
    onRefresh: () -> Unit,
    onPassword: () -> Unit,
    refreshFocus: FocusRequester,
) {
    val payload = state.tvPairingPayload
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (payload.isNullOrBlank()) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                state.tvPairingStatus,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 15.sp,
            )
        } else {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                TvPairingQrCode(
                    payload = payload,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Or enter this code on your phone",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                state.tvUserCode.orEmpty().ifBlank { "————" },
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                state.tvPairingStatus,
                color = if (state.tvPairingConnected) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.65f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Spacer(Modifier.height(22.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "New code",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .focusRequester(refreshFocus)
                    .tvFocusableClick(onClick = onRefresh)
                    .padding(vertical = 10.dp, horizontal = 4.dp),
            )
            Text(
                "Sign in with password",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .tvFocusableClick(onClick = onPassword)
                    .padding(vertical = 10.dp, horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun DomainSwitchRow(state: AuthUiState, viewModel: AuthViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state.isCustomDomain) {
            Text(
                "Server: ${state.customDomainLabel.removePrefix("https://")}",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.5.sp,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Switch back",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = LiquidAmberLight,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { viewModel.switchDomain() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        } else {
            Text(
                text = "Switch to backup domain",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.60f),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { viewModel.switchDomain() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
