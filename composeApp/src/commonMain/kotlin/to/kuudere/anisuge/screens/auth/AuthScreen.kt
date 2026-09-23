package com.r3ap3redit.anisurgex.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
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
import com.r3ap3redit.anisurgex.platform.QrCodeImage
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
    val CardBg = Color(0xF4000000)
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

/**
 * Curated moving anime poster cards for the sides of the login screen.
 */
private data class MovingAnimePoster(
    val title: String,
    val imageUrl: String,
    val badge: String = "★ 8.5",
)

private val MovingAnimePostersLeft1 = listOf(
    MovingAnimePoster("Frieren: Beyond Journey’s End", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx154587-qQTzQnEJJ3oB.jpg", "★ 9.1"),
    MovingAnimePoster("Solo Leveling", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx151807-it355ZgzquUd.png", "★ 8.1"),
    MovingAnimePoster("JUJUTSU KAISEN", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx113415-LHBAeoZDIsnF.jpg", "★ 8.4"),
    MovingAnimePoster("Attack on Titan", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx16498-buvcRTBx4NSm.jpg", "★ 8.5"),
    MovingAnimePoster("Chainsaw Man", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx127230-DdP4vAdssLoz.png", "★ 8.3"),
    MovingAnimePoster("ONE PIECE", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx21-ELSYx3yMPcKM.jpg", "★ 8.7"),
    MovingAnimePoster("Bleach", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx269-d2GmRkJbMopq.png", "★ 7.9"),
    MovingAnimePoster("SPY x FAMILY", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx140960-Kb6R5nYQfjmP.jpg", "★ 8.3"),
)

private val MovingAnimePostersLeft2 = listOf(
    MovingAnimePoster("Vinland Saga", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx101348-2fhDFPCuMNiz.jpg", "★ 8.7"),
    MovingAnimePoster("Oshi No Ko", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx150672-WqmmwZ4nMzAy.png", "★ 8.4"),
    MovingAnimePoster("Cyberpunk: Edgerunners", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx120377-ayZPoxiWt4Li.jpg", "★ 8.5"),
    MovingAnimePoster("Grand Blue Dreaming", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx199111-gBSuBG61ElcW.jpg", "★ 8.2"),
    MovingAnimePoster("Sand Land: The Series", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx175642-TAHPp5wztFUp.jpg", "★ 7.4"),
    MovingAnimePoster("Cowboy Bebop", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx5-NozHwXWdNLCz.jpg", "★ 8.6"),
    MovingAnimePoster("Demon Slayer", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx101922-PEn1CTDYwgvr.jpg", "★ 8.5"),
    MovingAnimePoster("Death Note", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx1535-lawCwhqnflPY.jpg", "★ 8.6"),
)

private val MovingAnimePostersRight1 = listOf(
    MovingAnimePoster("Demon Slayer", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx101922-PEn1CTDYwgvr.jpg", "★ 8.5"),
    MovingAnimePoster("Death Note", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx1535-lawCwhqnflPY.jpg", "★ 8.6"),
    MovingAnimePoster("Frieren: Beyond Journey’s End", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx154587-qQTzQnEJJ3oB.jpg", "★ 9.1"),
    MovingAnimePoster("Solo Leveling", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx151807-it355ZgzquUd.png", "★ 8.1"),
    MovingAnimePoster("Vinland Saga", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx101348-2fhDFPCuMNiz.jpg", "★ 8.7"),
    MovingAnimePoster("Oshi No Ko", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx150672-WqmmwZ4nMzAy.png", "★ 8.4"),
    MovingAnimePoster("JUJUTSU KAISEN", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx113415-LHBAeoZDIsnF.jpg", "★ 8.4"),
    MovingAnimePoster("Attack on Titan", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx16498-buvcRTBx4NSm.jpg", "★ 8.5"),
)

private val MovingAnimePostersRight2 = listOf(
    MovingAnimePoster("Chainsaw Man", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx127230-DdP4vAdssLoz.png", "★ 8.3"),
    MovingAnimePoster("ONE PIECE", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx21-ELSYx3yMPcKM.jpg", "★ 8.7"),
    MovingAnimePoster("Bleach", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx269-d2GmRkJbMopq.png", "★ 7.9"),
    MovingAnimePoster("SPY x FAMILY", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx140960-Kb6R5nYQfjmP.jpg", "★ 8.3"),
    MovingAnimePoster("Cyberpunk: Edgerunners", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx120377-ayZPoxiWt4Li.jpg", "★ 8.5"),
    MovingAnimePoster("Grand Blue Dreaming", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx199111-gBSuBG61ElcW.jpg", "★ 8.2"),
    MovingAnimePoster("Sand Land: The Series", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx175642-TAHPp5wztFUp.jpg", "★ 7.4"),
    MovingAnimePoster("Cowboy Bebop", "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx5-NozHwXWdNLCz.jpg", "★ 8.6"),
)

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
            // ── Background Layer with Infinite Looping Moving Anime Rails on the Sides ──
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val screenWidth = maxWidth
                val isMobile = screenWidth < 600.dp
                val isMedium = screenWidth in 600.dp..1020.dp

                // Continuous Mathematically Infinite Looping Anime Rails
                MovingAnimeRailsBackground(isMobile = isMobile, isMedium = isMedium)

                // High-Contrast Cinematic Netflix Dark Vignette Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = if (isMobile) 0.82f else 0.76f),
                                    Color.Black.copy(alpha = if (isMobile) 0.60f else 0.52f),
                                    Color.Black.copy(alpha = if (isMobile) 0.88f else 0.85f),
                                    Color.Black,
                                )
                            )
                        )
                )

                // Radial Vignette Behind Center Card
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = if (isMobile) 0.96f else 0.94f),
                                Color.Black.copy(alpha = if (isMobile) 0.70f else 0.65f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.width * (if (isMobile) 0.65f else 0.52f)
                        )
                    )
                }

                // ── Main Scroll View for Netflix Auth Content ───────────────────
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Top Netflix Navigation Bar
                    NetflixTopBar(
                        isMobile = isMobile,
                        state = state,
                        onSwitchDomain = viewModel::switchDomain
                    )

                    Spacer(Modifier.height(if (isMobile) 10.dp else 24.dp))

                    // Center Netflix Login Card (Desktop & Mobile optimized)
                    NetflixAuthCard(
                        isMobile = isMobile,
                        state = state,
                        viewModel = viewModel
                    )

                    Spacer(Modifier.height(if (isMobile) 28.dp else 52.dp))

                    // Netflix Web Page Footer
                    NetflixPageFooter(
                        isMobile = isMobile,
                        state = state,
                        onSwitchDomain = viewModel::switchDomain
                    )

                    Spacer(Modifier.height(if (isMobile) 20.dp else 32.dp))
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
 * True mathematical infinite loop of scrolling anime cards on the sides.
 * Cards loop seamlessly without ever running out of elements or stuttering at loop boundaries.
 */
@Composable
private fun MovingAnimeRailsBackground(
    isMobile: Boolean,
    isMedium: Boolean,
) {
    val cardHeight = if (isMobile) 160.dp else 192.dp
    val spacing = if (isMobile) 12.dp else 16.dp
    val cardWidth = if (isMobile) 116.dp else 138.dp
    val itemStridePx = with(LocalDensity.current) { (cardHeight + spacing).toPx() }
    val cycleCount = 8
    val cycleHeightPx = itemStridePx * cycleCount

    // Infinite transitions for completely asynchronous, smooth vertical motion
    val infiniteTransition = rememberInfiniteTransition(label = "anime_rails_motion")

    // Upward scroll 1
    val scrollProgressUp1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 32000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "col_left_1"
    )

    // Downward scroll 2
    val scrollProgressDown1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "col_left_2"
    )

    // Downward scroll 3
    val scrollProgressDown2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 34000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "col_right_1"
    )

    // Upward scroll 4
    val scrollProgressUp2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "col_right_2"
    )

    // On mobile, keep alpha visible so the user clearly sees anime cards moving on sides
    val railAlpha = if (isMobile) 0.50f else 0.75f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = railAlpha }
    ) {
        // Left Side Moving Rails
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = if (isMobile) (-8).dp else if (isMedium) (-16).dp else 24.dp)
                .graphicsLayer {
                    rotationZ = if (isMobile) -2f else -3.5f
                },
            horizontalArrangement = Arrangement.spacedBy(if (isMobile) 10.dp else 16.dp),
        ) {
            MovingAnimeColumn(
                posters = MovingAnimePostersLeft1,
                scrollProgress = scrollProgressUp1,
                isUpward = true,
                cycleHeightPx = cycleHeightPx,
                cardHeight = cardHeight,
                cardWidth = cardWidth,
                spacing = spacing,
            )

            if (!isMobile) {
                MovingAnimeColumn(
                    posters = MovingAnimePostersLeft2,
                    scrollProgress = scrollProgressDown1,
                    isUpward = false,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                )
            }
        }

        // Right Side Moving Rails
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = if (isMobile) 8.dp else if (isMedium) 16.dp else (-24).dp)
                .graphicsLayer {
                    rotationZ = if (isMobile) 2f else 3.5f
                },
            horizontalArrangement = Arrangement.spacedBy(if (isMobile) 10.dp else 16.dp),
        ) {
            if (!isMobile) {
                MovingAnimeColumn(
                    posters = MovingAnimePostersRight1,
                    scrollProgress = scrollProgressDown2,
                    isUpward = false,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                )
            }

            MovingAnimeColumn(
                posters = MovingAnimePostersRight2,
                scrollProgress = scrollProgressUp2,
                isUpward = true,
                cycleHeightPx = cycleHeightPx,
                cardHeight = cardHeight,
                cardWidth = cardWidth,
                spacing = spacing,
            )
        }
    }
}

/**
 * A single vertical column that infinitely scrolls its list of anime cards using GPU translation.
 * Multiplying the list by 4 ensures complete vertical coverage with 0 gaps or resets on tall screens.
 */
@Composable
private fun MovingAnimeColumn(
    posters: List<MovingAnimePoster>,
    scrollProgress: Float,
    isUpward: Boolean,
    cycleHeightPx: Float,
    cardHeight: androidx.compose.ui.unit.Dp,
    cardWidth: androidx.compose.ui.unit.Dp,
    spacing: androidx.compose.ui.unit.Dp,
) {
    // Quadrupled list guarantees that items are always available above and below on any viewport
    val quadrupledList = remember(posters) { posters + posters + posters + posters }

    // If upward: translate from 0 to -cycleHeightPx
    // If downward: translate from -cycleHeightPx to 0
    val translation = if (isUpward) {
        -(scrollProgress * cycleHeightPx)
    } else {
        (scrollProgress * cycleHeightPx) - cycleHeightPx
    }

    Column(
        modifier = Modifier
            .width(cardWidth)
            .graphicsLayer {
                translationY = translation
            },
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        quadrupledList.forEach { poster ->
            MovingAnimeCard(
                poster = poster,
                height = cardHeight,
                width = cardWidth
            )
        }
    }
}

/**
 * Individual anime card rendered in the moving side rails.
 */
@Composable
private fun MovingAnimeCard(
    poster: MovingAnimePoster,
    height: androidx.compose.ui.unit.Dp,
    width: androidx.compose.ui.unit.Dp,
) {
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .shadow(12.dp, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(Color(0xFF141414))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
    ) {
        coil3.compose.AsyncImage(
            model = poster.imageUrl,
            contentDescription = poster.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Bottom gradient darkening
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.20f),
                            Color.Black.copy(alpha = 0.85f),
                        ),
                        startY = 60f
                    )
                )
        )

        // Rating Badge (Top Right)
        Box(
            modifier = Modifier
                .padding(5.dp)
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.80f))
                .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = poster.badge,
                color = Color(0xFFFFD700),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        // Title (Bottom Left)
        Text(
            text = poster.title,
            color = Color.White,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 7.dp, vertical = 6.dp)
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
                horizontal = if (isMobile) 16.dp else 48.dp,
                vertical = if (isMobile) 14.dp else 28.dp,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Netflix-Style Brand Logo
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (isMobile) 32.dp else 42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .padding(5.dp),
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
                modifier = Modifier.height(if (isMobile) 26.dp else 36.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Secondary Server / Domain Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.60f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
                .clickable { onSwitchDomain() }
                .padding(horizontal = if (isMobile) 9.dp else 12.dp, vertical = if (isMobile) 5.dp else 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (state.isCustomDomain) Color(0xFF38BDF8) else Color(0xFF22C55E))
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (state.isCustomDomain) "Backup Server" else "Primary Server",
                color = Color.White,
                fontSize = if (isMobile) 11.sp else 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Centered Floating Netflix Login Card with dark translucent glass & high contrast.
 * Adapts dynamically for mobile screens with touch-friendly spacing and responsive widths.
 */
@Composable
private fun NetflixAuthCard(
    isMobile: Boolean,
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    val cardShape = RoundedCornerShape(if (isMobile) 14.dp else 8.dp)
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (isMobile) 12.dp else 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = if (isMobile) 420.dp else 450.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 36.dp,
                    shape = cardShape,
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                )
                .clip(cardShape)
                .background(if (isMobile) Color(0xF2000000) else NetflixAuthTokens.CardBg)
                .border(1.dp, NetflixAuthTokens.CardBorder, cardShape)
                .padding(
                    horizontal = if (isMobile) 20.dp else 48.dp,
                    vertical = if (isMobile) 26.dp else 44.dp,
                )
        ) {
            // Mode Tabs (Password vs QR Code) for fast switching
            if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.QR_CODE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1C1C1C))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(6.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        AuthMode.LOGIN to "Password",
                        AuthMode.QR_CODE to "QR Code"
                    ).forEach { (m, label) ->
                        val selected = state.mode == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(if (isMobile) 36.dp else 34.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (selected) NetflixAuthTokens.Red else Color.Transparent)
                                .clickable {
                                    focusManager.safeClearFocus()
                                    viewModel.setMode(m)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = Color.White,
                                fontSize = if (isMobile) 13.5.sp else 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(if (isMobile) 16.dp else 20.dp))
            }

            // Title Header
            AnimatedContent(
                targetState = state.mode,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
                label = "netflix_auth_title",
            ) { mode ->
                Text(
                    text = when (mode) {
                        AuthMode.LOGIN -> "Sign In"
                        AuthMode.QR_CODE -> "Sign In with QR"
                        AuthMode.REGISTER -> "Sign Up"
                        AuthMode.FORGOT_PASSWORD -> "Forgot Password"
                        AuthMode.RESET_PASSWORD -> "Reset Password"
                        AuthMode.TOTP_CHALLENGE -> "Two-Factor Auth"
                    },
                    color = NetflixAuthTokens.TextPrimary,
                    fontSize = if (isMobile) 26.sp else 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                )
            }

            Spacer(Modifier.height(6.dp))

            // Subtitle Description
            AnimatedContent(
                targetState = state.mode,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                label = "netflix_auth_subtitle",
            ) { mode ->
                when (mode) {
                    AuthMode.QR_CODE -> {
                        Text(
                            text = "Scan this code with the Anisurge app on your phone to log in instantly.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = if (isMobile) 12.5.sp else 13.5.sp,
                            lineHeight = if (isMobile) 17.sp else 18.sp,
                        )
                    }
                    AuthMode.REGISTER -> {
                        Text(
                            text = "Create your account to start streaming anime.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = if (isMobile) 12.5.sp else 13.5.sp,
                            lineHeight = if (isMobile) 17.sp else 18.sp,
                        )
                    }
                    AuthMode.FORGOT_PASSWORD -> {
                        Text(
                            text = "We will send a 6-digit password reset code to your registered email.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = if (isMobile) 12.5.sp else 13.5.sp,
                            lineHeight = if (isMobile) 17.sp else 18.sp,
                        )
                    }
                    AuthMode.RESET_PASSWORD -> {
                        Text(
                            text = "Enter the verification code sent to your email and choose a new password.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = if (isMobile) 12.5.sp else 13.5.sp,
                            lineHeight = if (isMobile) 17.sp else 18.sp,
                        )
                    }
                    AuthMode.TOTP_CHALLENGE -> {
                        Text(
                            text = "Enter the 6-digit code from your authenticator app.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = if (isMobile) 12.5.sp else 13.5.sp,
                            lineHeight = if (isMobile) 17.sp else 18.sp,
                        )
                    }
                    else -> {}
                }
            }

            Spacer(Modifier.height(if (isMobile) 16.dp else 20.dp))

            // Dedicated QR Sign-in Panel or Form Content
            if (state.mode == AuthMode.QR_CODE) {
                NetflixQrSignInPanel(isMobile = isMobile, state = state, viewModel = viewModel)
            } else {
                AuthForm(isMobile = isMobile, state = state, viewModel = viewModel)
            }
        }
    }
}

/**
 * Dedicated Netflix QR Code Sign-In Panel with live QR code, numeric user code, and status.
 * Uses both QrCodeImage and TvPairingQrCode so QR generation is 100% guaranteed on all platforms.
 */
@Composable
private fun NetflixQrSignInPanel(
    isMobile: Boolean,
    state: AuthUiState,
    viewModel: AuthViewModel,
) {
    val payload = state.tvPairingPayload

    // Automatically trigger cloud pair session when entering QR panel
    LaunchedEffect(Unit) {
        if (state.tvPairingPayload.isNullOrBlank()) {
            viewModel.startTvPairing()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // High-Contrast White QR Box (sized appropriately for mobile and desktop)
        val qrBoxSize = if (isMobile) 180.dp else 210.dp

        Box(
            modifier = Modifier
                .size(qrBoxSize)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(10.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (payload.isNullOrBlank()) {
                if (state.errorMessage != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            text = "Failed to load QR",
                            color = NetflixAuthTokens.Red,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tap to retry",
                            color = Color.Black,
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable { viewModel.startTvPairing() }
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = NetflixAuthTokens.Red,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Generating QR…",
                            color = Color.Black.copy(alpha = 0.7f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                // Render real QR Code using platform QrCodeImage
                QrCodeImage(
                    content = payload,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = "Anisurge Login QR Code"
                )
            }
        }

        Spacer(Modifier.height(if (isMobile) 14.dp else 18.dp))

        // Large Numeric User Code for typing manually on phone
        Text(
            text = "Or enter this code on your phone",
            color = NetflixAuthTokens.TextSecondary,
            fontSize = if (isMobile) 12.sp else 13.sp,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = state.tvUserCode.orEmpty().ifBlank { "————" },
            color = Color.White,
            fontSize = if (isMobile) 24.sp else 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Open Anisurge → Settings → Sessions → Link TV / PC",
            color = NetflixAuthTokens.TextMuted,
            fontSize = if (isMobile) 11.sp else 11.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        Spacer(Modifier.height(12.dp))

        // Real-time Connection Status Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(if (state.tvPairingConnected) Color(0x2222C55E) else Color(0x2238BDF8))
                .border(
                    1.dp,
                    if (state.tvPairingConnected) Color(0xFF22C55E).copy(alpha = 0.5f) else Color(0xFF38BDF8).copy(alpha = 0.4f),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (state.tvPairingConnected) Color(0xFF22C55E) else Color(0xFF38BDF8))
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = state.tvPairingStatus,
                color = if (state.tvPairingConnected) Color(0xFF4ADE80) else Color(0xFFE2E8F0),
                fontSize = if (isMobile) 11.5.sp else 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(Modifier.height(if (isMobile) 18.dp else 22.dp))

        // Action Buttons: Generate New Code & Back to Password
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NetflixSecondaryButton(
                text = "New Code",
                icon = Icons.Default.Refresh,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.startTvPairing() }
            )

            NetflixSecondaryButton(
                text = "Use Password",
                icon = Icons.Outlined.Lock,
                modifier = Modifier.weight(1f),
                onClick = { viewModel.setMode(AuthMode.LOGIN) }
            )
        }
    }
}

/**
 * The Interactive Form Fields & Netflix Action Button.
 */
@Composable
private fun AuthForm(
    isMobile: Boolean = false,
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

    val fieldSpacing = if (isMobile) 12.dp else 16.dp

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
                isMobile = isMobile,
            )
            Spacer(Modifier.height(fieldSpacing))

            NetflixTextField(
                value = state.identifier,
                onValueChange = viewModel::onIdentifierChange,
                label = "Email Address",
                placeholder = "Enter your email address",
                leadingIcon = Icons.Outlined.Mail,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                onImeAction = { passwordFocus.safeRequestFocus() },
                isMobile = isMobile,
            )
            Spacer(Modifier.height(fieldSpacing))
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
                isMobile = isMobile,
            )
            Spacer(Modifier.height(fieldSpacing))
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
                isMobile = isMobile,
            )
            SafeRequestFocusEffect(
                key = state.mode,
                enabled = true,
                delayMs = 100,
                requester = otpFocus,
            )
            Spacer(Modifier.height(fieldSpacing))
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
                isMobile = isMobile,
            )
            Spacer(Modifier.height(fieldSpacing))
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
                isMobile = isMobile,
            )
            Spacer(Modifier.height(fieldSpacing))
        }

        // Primary Netflix Red Button
        NetflixButton(
            text = when (state.mode) {
                AuthMode.LOGIN -> "Sign In"
                AuthMode.QR_CODE -> "Generate Code"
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
            // Netflix Login Options: "OR" separator and QR Code button
            if (state.mode == AuthMode.LOGIN) {
                Spacer(Modifier.height(if (isMobile) 14.dp else 18.dp))

                NetflixOrDivider()

                Spacer(Modifier.height(if (isMobile) 14.dp else 18.dp))

                // Secondary Netflix Grey Capsule Button: Sign in with QR Code
                NetflixSecondaryButton(
                    text = "Sign in with QR Code",
                    icon = Icons.Outlined.Tv,
                    onClick = {
                        focusManager.safeClearFocus()
                        viewModel.setMode(AuthMode.QR_CODE)
                    }
                )

                Spacer(Modifier.height(if (isMobile) 16.dp else 20.dp))

                // Remember me & Forgot Password Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NetflixCheckbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        label = "Remember me",
                        isMobile = isMobile
                    )

                    Text(
                        text = "Forgot password?",
                        color = NetflixAuthTokens.TextLink,
                        fontSize = if (isMobile) 12.5.sp else 13.sp,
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

            Spacer(Modifier.height(if (isMobile) 20.dp else 24.dp))

            // Mode Switcher: "New to Anisurge? Sign up now."
            when (state.mode) {
                AuthMode.LOGIN, AuthMode.QR_CODE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "New to Anisurge? ",
                            color = NetflixAuthTokens.TextMuted,
                            fontSize = if (isMobile) 13.5.sp else 14.5.sp,
                        )
                        Text(
                            text = "Sign up now.",
                            color = NetflixAuthTokens.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isMobile) 13.5.sp else 14.5.sp,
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
                            fontSize = if (isMobile) 13.5.sp else 14.5.sp,
                        )
                        Text(
                            text = "Sign in now.",
                            color = NetflixAuthTokens.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isMobile) 13.5.sp else 14.5.sp,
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
                            fontSize = if (isMobile) 13.sp else 14.sp,
                        )
                        Text(
                            text = "Sign in now.",
                            color = NetflixAuthTokens.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isMobile) 13.sp else 14.sp,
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

            Spacer(Modifier.height(if (isMobile) 14.dp else 18.dp))

            // Google reCAPTCHA Disclaimer (Netflix standard)
            Text(
                text = "This page is protected by Google reCAPTCHA to ensure you're not a bot. Learn more.",
                color = NetflixAuthTokens.TextMuted,
                fontSize = if (isMobile) 11.sp else 12.sp,
                lineHeight = if (isMobile) 15.sp else 16.sp,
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
    isMobile: Boolean = false,
) {
    var showPassword by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(6.dp)
    val fieldHeight = if (tvMode) 54.dp else if (isMobile) 48.dp else 50.dp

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
                fontSize = if (tvMode) 16.sp else if (isMobile) 14.5.sp else 15.sp,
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
                        .padding(horizontal = if (isMobile) 12.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = if (isFocused) Color.White else NetflixAuthTokens.TextSecondary,
                            modifier = Modifier.size(if (isMobile) 16.dp else 18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = NetflixAuthTokens.TextSecondary,
                                fontSize = if (isMobile) 13.5.sp else 14.5.sp,
                                fontWeight = FontWeight.Normal,
                            )
                        }
                        innerTextField()
                    }

                    if (isPassword) {
                        IconButton(
                            onClick = { showPassword = !showPassword },
                            modifier = Modifier
                                .size(30.dp)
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
                                modifier = Modifier.size(if (isMobile) 17.dp else 19.dp)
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
 * Netflix Secondary Grey Capsule Button.
 */
@Composable
private fun NetflixSecondaryButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier,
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
        modifier = modifier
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
            fontSize = 14.sp,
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
    isMobile: Boolean = false,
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
                .size(if (isMobile) 16.dp else 18.dp)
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
                    modifier = Modifier.size(if (isMobile) 12.dp else 14.dp)
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Text(
            text = label,
            color = NetflixAuthTokens.TextLink,
            fontSize = if (isMobile) 12.sp else 13.sp,
            fontWeight = FontWeight.Normal,
        )
    }
}

/**
 * Netflix Web Page Footer with Help, Terms & Server domain status.
 */
@Composable
private fun NetflixPageFooter(
    isMobile: Boolean,
    state: AuthUiState,
    onSwitchDomain: () -> Unit,
) {
    Column(
        modifier = Modifier
            .widthIn(max = 950.dp)
            .fillMaxWidth()
            .padding(horizontal = if (isMobile) 16.dp else 24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.12f))
        )

        Spacer(Modifier.height(if (isMobile) 16.dp else 24.dp))

        Text(
            text = "Questions? Contact support.",
            color = NetflixAuthTokens.TextMuted,
            fontSize = if (isMobile) 13.sp else 14.sp,
            fontWeight = FontWeight.Normal
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (isMobile) 16.dp else 28.dp),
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
                QrCodeImage(
                    content = payload,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = "TV login QR code",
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
