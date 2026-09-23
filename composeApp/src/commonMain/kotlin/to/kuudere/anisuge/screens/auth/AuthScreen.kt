package com.r3ap3redit.anisurgex.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnKey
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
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

/**
 * Netflix Design System Tokens for Anisurge Authentication.
 */
private object NetflixAuthTokens {
    val Red = Color(0xFFE50914)
    val RedHover = Color(0xFFF40612)
    val RedPressed = Color(0xFFB81D24)
    val CardBg = Color(0xEE000000)
    val CardBorder = Color.White.copy(alpha = 0.12f)
    val FieldBg = Color(0xFF161616)
    val FieldBorder = Color.White.copy(alpha = 0.20f)
    val FieldBorderFocus = Color.White
    val FieldError = Color(0xFFE50914)
    val TextPrimary = Color.White
    val TextSecondary = Color(0xFF8C8C8C)
    val TextMuted = Color(0xFF737373)
    val TextLink = Color(0xFFB3B3B3)
}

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
            .background(Color.Black)
    ) {
        if (isAndroidTvPlatform) {
            TvPasswordAuthLayout(state = state, viewModel = viewModel)
        } else {
            // ── Netflix Cinematic Poster Wallpaper & Dark Vignette Scrim ───────
            Box(modifier = Modifier.fillMaxSize()) {
                coil3.compose.AsyncImage(
                    model = "https://artworks.thetvdb.com/banners/v4/series/424536/posters/64e6a8b95dfad.jpg",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(10.dp)
                )

                // High-contrast Netflix Vignette Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.72f),
                                    Color.Black.copy(alpha = 0.52f),
                                    Color.Black.copy(alpha = 0.85f),
                                    Color.Black,
                                )
                            )
                        )
                )

                // Ambient Radial Vignette behind central card
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.90f),
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.width * 0.70f
                        )
                    )
                }
            }

            // ── Main Page Scroll Container ─────────────────────────────────────
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isMobile = maxWidth < 600.dp
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Netflix Top Navigation Bar
                    NetflixTopBar(
                        isMobile = isMobile,
                        state = state,
                        onSwitchDomain = viewModel::switchDomain
                    )

                    Spacer(Modifier.height(if (isMobile) 16.dp else 28.dp))

                    // Floating Netflix Auth Card
                    NetflixAuthCard(
                        isMobile = isMobile,
                        state = state,
                        viewModel = viewModel
                    )

                    Spacer(Modifier.height(if (isMobile) 36.dp else 56.dp))

                    // Netflix Web Page Footer
                    NetflixPageFooter(
                        state = state,
                        onSwitchDomain = viewModel::switchDomain
                    )

                    Spacer(Modifier.height(32.dp))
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
 * Netflix Top Navigation Header with Logo and Server Switcher.
 */
@Composable
private fun NetflixTopBar(
    isMobile: Boolean,
    state: AuthUiState,
    onSwitchDomain: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (isMobile) 20.dp else 48.dp,
                vertical = if (isMobile) 18.dp else 28.dp,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Netflix-Style Brand Logo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (isMobile) 36.dp else 42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .padding(6.dp),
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
                contentDescription = "Anisurge",
                modifier = Modifier.height(if (isMobile) 30.dp else 36.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Secondary Server / Domain Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.55f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
                .clickable { onSwitchDomain() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (state.isCustomDomain) Color(0xFF38BDF8) else Color(0xFF22C55E))
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (state.isCustomDomain) "Backup Server" else "Primary Server",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Centered Floating Netflix Login Card with dark translucent glass & high contrast.
 */
@Composable
private fun NetflixAuthCard(
    isMobile: Boolean,
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    val cardShape = RoundedCornerShape(if (isMobile) 12.dp else 8.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (isMobile) 16.dp else 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 450.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 36.dp,
                    shape = cardShape,
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                )
                .clip(cardShape)
                .background(NetflixAuthTokens.CardBg)
                .border(1.dp, NetflixAuthTokens.CardBorder, cardShape)
                .padding(
                    horizontal = if (isMobile) 24.dp else 48.dp,
                    vertical = if (isMobile) 32.dp else 44.dp,
                )
        ) {
            // Title Header
            AnimatedContent(
                targetState = state.mode,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
                label = "netflix_auth_title",
            ) { mode ->
                Text(
                    text = when (mode) {
                        AuthMode.LOGIN -> "Sign In"
                        AuthMode.REGISTER -> "Sign Up"
                        AuthMode.FORGOT_PASSWORD -> "Forgot Password"
                        AuthMode.RESET_PASSWORD -> "Reset Password"
                        AuthMode.TOTP_CHALLENGE -> "Two-Factor Auth"
                    },
                    color = NetflixAuthTokens.TextPrimary,
                    fontSize = if (isMobile) 28.sp else 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                )
            }

            Spacer(Modifier.height(8.dp))

            // Subtitle Description (if applicable)
            AnimatedContent(
                targetState = state.mode,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                label = "netflix_auth_subtitle",
            ) { mode ->
                when (mode) {
                    AuthMode.REGISTER -> {
                        Text(
                            text = "Create your account to start streaming anime.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    AuthMode.FORGOT_PASSWORD -> {
                        Text(
                            text = "We will send a 6-digit password reset code to your registered email.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    AuthMode.RESET_PASSWORD -> {
                        Text(
                            text = "Enter the verification code sent to your email and choose a new password.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    AuthMode.TOTP_CHALLENGE -> {
                        Text(
                            text = "Enter the 6-digit code from your authenticator app.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    else -> {}
                }
            }

            Spacer(Modifier.height(24.dp))

            // Interactive Form Content
            AuthForm(state = state, viewModel = viewModel)
        }
    }
}

/**
 * The Interactive Form Fields & Netflix Action Button.
 */
@Composable
private fun AuthForm(
    state: AuthUiState,
    viewModel: AuthViewModel,
    tvMode: Boolean = false,
    externalIdentifierFocus: FocusRequester? = null,
) {
    val localIdFocus = remember { FocusRequester() }
    val identifierFocus = externalIdentifierFocus ?: localIdFocus
    val passwordFocus = remember { FocusRequester() }
    val otpFocus = remember { FocusRequester() }
    val submitFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var rememberMe by remember { mutableStateOf(true) }

    LaunchedEffect(state.mode) {
        if (!tvMode) focusManager.safeClearFocus(force = true)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Register: Username field
        if (state.mode == AuthMode.REGISTER) {
            NetflixTextField(
                value = state.displayName,
                onValueChange = viewModel::onDisplayNameChange,
                label = "Username",
                placeholder = "3–15 letters or numbers",
                leadingIcon = Icons.Outlined.Person,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            )
            Spacer(Modifier.height(16.dp))

            NetflixTextField(
                value = state.identifier,
                onValueChange = viewModel::onIdentifierChange,
                label = "Email Address",
                placeholder = "Enter your email address",
                leadingIcon = Icons.Outlined.Mail,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                onImeAction = { passwordFocus.safeRequestFocus() },
            )
            Spacer(Modifier.height(16.dp))
        }

        // Login & Forgot Password: Email / Username field
        if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.FORGOT_PASSWORD) {
            NetflixTextField(
                value = state.identifier,
                onValueChange = viewModel::onIdentifierChange,
                label = if (state.mode == AuthMode.LOGIN) "Email or username" else "Email Address",
                placeholder = if (state.mode == AuthMode.LOGIN) "Email or username" else "Enter your email address",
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
            Spacer(Modifier.height(16.dp))
        }

        // OTP Field for Reset Password / TOTP Challenge
        if (state.mode == AuthMode.RESET_PASSWORD || state.mode == AuthMode.TOTP_CHALLENGE) {
            NetflixTextField(
                value = state.otp,
                onValueChange = viewModel::onOtpChange,
                label = if (state.mode == AuthMode.TOTP_CHALLENGE) "Authenticator Code" else "Verification Code",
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
            Spacer(Modifier.height(16.dp))
        }

        // Password field
        if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.REGISTER || state.mode == AuthMode.RESET_PASSWORD) {
            NetflixTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = if (state.mode == AuthMode.RESET_PASSWORD) "New Password" else "Password",
                placeholder = "Password",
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
            Spacer(Modifier.height(16.dp))
        }

        // Confirm Password field
        if (state.mode == AuthMode.REGISTER || state.mode == AuthMode.RESET_PASSWORD) {
            NetflixTextField(
                value = state.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChange,
                label = "Confirm Password",
                placeholder = "Confirm password",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onImeAction = { viewModel.submit() },
            )
            Spacer(Modifier.height(16.dp))
        }

        // Primary Netflix Red Button
        NetflixButton(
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
            // Netflix Login Options: "OR" separator and TV Code button
            if (state.mode == AuthMode.LOGIN) {
                Spacer(Modifier.height(18.dp))

                NetflixOrDivider()

                Spacer(Modifier.height(18.dp))

                // Secondary Netflix Grey Capsule Button: Link TV / QR
                NetflixSecondaryButton(
                    text = "Link TV / Phone QR",
                    icon = Icons.Outlined.Tv,
                    onClick = {
                        focusManager.safeClearFocus()
                        viewModel.startTvPairing()
                    }
                )

                Spacer(Modifier.height(20.dp))

                // Remember me & Forgot Password Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NetflixCheckbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        label = "Remember me"
                    )

                    Text(
                        text = "Forgot password?",
                        color = NetflixAuthTokens.TextLink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier
                            .clickable {
                                focusManager.safeClearFocus()
                                viewModel.setMode(AuthMode.FORGOT_PASSWORD)
                            }
                            .padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Mode Switcher: "New to Anisurge? Sign up now."
            when (state.mode) {
                AuthMode.LOGIN -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "New to Anisurge? ",
                            color = NetflixAuthTokens.TextMuted,
                            fontSize = 14.5.sp,
                        )
                        Text(
                            text = "Sign up now.",
                            color = NetflixAuthTokens.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    focusManager.safeClearFocus()
                                    viewModel.setMode(AuthMode.REGISTER)
                                }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
                AuthMode.REGISTER -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "Already have an account? ",
                            color = NetflixAuthTokens.TextMuted,
                            fontSize = 14.5.sp,
                        )
                        Text(
                            text = "Sign in now.",
                            color = NetflixAuthTokens.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    focusManager.safeClearFocus()
                                    viewModel.setMode(AuthMode.LOGIN)
                                }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "Remember your password? ",
                            color = NetflixAuthTokens.TextMuted,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = "Sign in now.",
                            color = NetflixAuthTokens.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    focusManager.safeClearFocus()
                                    viewModel.setMode(AuthMode.LOGIN)
                                }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Google reCAPTCHA Disclaimer (Netflix standard)
            Text(
                text = "This page is protected by Google reCAPTCHA to ensure you're not a bot. Learn more.",
                color = NetflixAuthTokens.TextMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }
    }
}

/**
 * Netflix Characteristic Clean Input Field with dark slate fill & crisp focus highlight.
 */
@Composable
private fun NetflixTextField(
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
    val shape = RoundedCornerShape(6.dp)
    val fieldHeight = if (tvMode) 54.dp else 50.dp

    Column {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .then(fieldModifier),
            textStyle = TextStyle(
                color = NetflixAuthTokens.TextPrimary,
                fontSize = if (tvMode) 16.sp else 15.sp,
                fontWeight = FontWeight.Normal,
            ),
            singleLine = true,
            visualTransformation = if (isPassword && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            interactionSource = interactionSource,
            cursorBrush = SolidColor(Color.White),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(NetflixAuthTokens.FieldBg)
                        .border(
                            width = if (isFocused) 1.5.dp else 1.dp,
                            color = when {
                                isFocused -> NetflixAuthTokens.FieldBorderFocus
                                isHovered -> Color.White.copy(alpha = 0.40f)
                                else -> NetflixAuthTokens.FieldBorder
                            },
                            shape = shape,
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = if (isFocused) Color.White else NetflixAuthTokens.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = NetflixAuthTokens.TextSecondary,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Normal,
                            )
                        }
                        innerTextField()
                    }

                    if (isPassword) {
                        IconButton(
                            onClick = { showPassword = !showPassword },
                            modifier = Modifier
                                .size(32.dp)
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
                                tint = if (showPassword) Color.White else NetflixAuthTokens.TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        )
    }
}

/**
 * The Iconic Bold Netflix Red Button (#E50914).
 */
@Composable
private fun NetflixButton(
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
    val shape = RoundedCornerShape(6.dp)

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed && !isLoading -> 0.97f
            hovered && !isLoading -> 1.01f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMediumLow),
        label = "netflix_btn_scale"
    )

    val bgColor by animateColorAsState(
        targetValue = when {
            isLoading -> NetflixAuthTokens.Red.copy(alpha = 0.70f)
            hovered -> NetflixAuthTokens.RedHover
            isPressed -> NetflixAuthTokens.RedPressed
            else -> NetflixAuthTokens.Red
        },
        animationSpec = tween(120),
        label = "netflix_btn_bg"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bgColor)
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
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.5.dp,
            )
        } else {
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 0.3.sp,
            )
        }
    }
}

/**
 * Netflix Secondary Grey Capsule Button (e.g. "Use a Sign-in Code").
 */
@Composable
private fun NetflixSecondaryButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val isPressed by inter.collectIsPressedAsState()
    val shape = RoundedCornerShape(6.dp)

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMediumLow),
        label = "sec_btn_scale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (hovered) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.12f),
        animationSpec = tween(120),
        label = "sec_btn_bg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bgColor)
            .hoverable(inter)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(8.dp))
        }

        Text(
            text = text,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
    }
}

/**
 * Netflix "OR" Centered Thin Line Divider.
 */
@Composable
private fun NetflixOrDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.15f))
        )
        Text(
            text = "OR",
            color = NetflixAuthTokens.TextMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.15f))
        )
    }
}

/**
 * Custom Netflix Style Checkbox ("Remember me").
 */
@Composable
private fun NetflixCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (checked) Color.White else Color(0xFF161616))
                .border(
                    width = 1.dp,
                    color = if (checked) Color.White else NetflixAuthTokens.TextMuted,
                    shape = RoundedCornerShape(3.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(Modifier.width(9.dp))

        Text(
            text = label,
            color = NetflixAuthTokens.TextLink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
        )
    }
}

/**
 * Netflix Web Page Footer with Help, Terms & Server domain status.
 */
@Composable
private fun NetflixPageFooter(
    state: AuthUiState,
    onSwitchDomain: () -> Unit,
) {
    Column(
        modifier = Modifier
            .widthIn(max = 950.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.12f))
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Questions? Contact support.",
            color = NetflixAuthTokens.TextMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FAQ",
                color = NetflixAuthTokens.TextMuted,
                fontSize = 12.sp,
            )
            Text(
                text = "Privacy",
                color = NetflixAuthTokens.TextMuted,
                fontSize = 12.sp,
            )
            Text(
                text = "Terms of Use",
                color = NetflixAuthTokens.TextMuted,
                fontSize = 12.sp,
            )
            Text(
                text = if (state.isCustomDomain) "Switch back to Primary" else "Switch to Backup Server",
                color = NetflixAuthTokens.TextSecondary,
                fontSize = 12.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onSwitchDomain() }
            )
        }
    }
}

// ── TV Cloud QR & Password Auth Layout (Netflix TV Style) ─────────────────────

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
            modifier = Modifier.fillMaxSize().blur(8.dp),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Black.copy(alpha = 0.92f),
                        0.5f to Color.Black.copy(alpha = 0.80f),
                        1f to Color.Black.copy(alpha = 0.65f),
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.45f),
                        0.55f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.85f),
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
            horizontalArrangement = Arrangement.spacedBy(44.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left — Netflix TV Branding & Headline
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(12.dp))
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
                            contentDescription = "Anisurge",
                            modifier = Modifier.height(44.dp).widthIn(max = 280.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }

                    Text(
                        text = "Unlimited anime,\nmovies, and more.",
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 46.sp,
                        letterSpacing = (-1).sp,
                    )

                    Text(
                        text = "Sign in with your phone in seconds — scan the QR or enter the code. Works seamlessly across all your devices.",
                        color = Color.White.copy(alpha = 0.72f),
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

            // Right — Netflix TV Sign-In Card
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .widthIn(max = 480.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NetflixAuthTokens.CardBg)
                    .border(1.dp, NetflixAuthTokens.CardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 40.dp, vertical = 36.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    if (state.tvUsePasswordLogin) "Sign In" else "Link This TV",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (state.tvUsePasswordLogin) {
                        "Enter your credentials to continue"
                    } else {
                        "Open Anisurge on your phone → Settings → Sessions → Link TV"
                    },
                    color = NetflixAuthTokens.TextSecondary,
                    fontSize = 14.5.sp,
                )
                Spacer(Modifier.height(24.dp))

                if (state.tvUsePasswordLogin) {
                    AuthForm(
                        state = state,
                        viewModel = viewModel,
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
                color = NetflixAuthTokens.Red,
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
                    .clip(RoundedCornerShape(12.dp))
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
                color = NetflixAuthTokens.TextSecondary,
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
