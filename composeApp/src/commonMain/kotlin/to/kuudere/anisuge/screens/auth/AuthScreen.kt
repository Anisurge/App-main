package com.r3ap3redit.anisurgex.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Eye
import com.composables.icons.lucide.EyeOff
import com.composables.icons.lucide.Key
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Mail
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Tv
import com.composables.icons.lucide.User
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.IconButton
import com.r3ap3redit.anisurgex.ui.SnackbarHostState
import com.r3ap3redit.anisurgex.ui.Text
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
import androidx.compose.ui.platform.LocalUriHandler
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
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AppToastHost
import com.r3ap3redit.anisurgex.ui.AppToastKind
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.SafeRequestFocusEffect
import com.r3ap3redit.anisurgex.ui.TvTheme
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import com.r3ap3redit.anisurgex.ui.safeRequestFocus
import com.r3ap3redit.anisurgex.ui.showAppToast
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

/**
 * Mizuki authentication tokens: Borderless Dark Cinema, tonal surfaces, amber accent.
 */
private object AppleAuthTokens {
    val Blue: Color get() = AppColors.accent
    val Red: Color get() = Blue
    val CardBg: Color get() = AppColors.surface
    val FieldBg: Color get() = AppColors.surfaceVariant
    val TextPrimary: Color get() = AppColors.text
    val TextSecondary: Color get() = AppColors.textMuted
    val TextMuted: Color get() = AppColors.textDim
    val TextLink: Color get() = AppColors.accent
}

private typealias NetflixAuthTokens = AppleAuthTokens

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
    val reduceMotion = rememberMizukiReduceMotion()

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
            .background(if (isAndroidTvPlatform) Color.Black else AppColors.background)
    ) {
        if (isAndroidTvPlatform) {
            TvPasswordAuthLayout(state = state, viewModel = viewModel, reduceMotion = reduceMotion)
        } else {
            // ── Background Layer with Cinematic Wallpaper & Infinite Looping Moving Anime Rails ──
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val screenWidth = maxWidth
                val isMobile = screenWidth < 600.dp
                val isMedium = screenWidth in 600.dp..1020.dp

                // 1. High-Resolution Cinematic Anime Backdrop Wallpaper (Visible on Mobile & Desktop)
                coil3.compose.AsyncImage(
                    model = "https://artworks.thetvdb.com/banners/v4/series/424536/posters/64e6a8b95dfad.jpg",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(if (isMobile) 18.dp else 28.dp)
                        .graphicsLayer {
                            alpha = if (isMobile) 0.42f else 0.34f
                        }
                )

                // 2. Continuous Mathematically Infinite Looping Anime Rails
                MovingAnimeRailsBackground(
                    isMobile = isMobile,
                    isMedium = isMedium,
                    reduceMotion = reduceMotion,
                )

                // 3. High-Contrast Cinematic Dark Vignette Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (isMobile) {
                                    listOf(
                                        Color.Black.copy(alpha = 0.78f),
                                        Color.Black.copy(alpha = 0.52f),
                                        Color.Black.copy(alpha = 0.74f),
                                        Color.Black.copy(alpha = 0.94f),
                                    )
                                } else {
                                    listOf(
                                        Color.Black.copy(alpha = 0.82f),
                                        Color.Black.copy(alpha = 0.58f),
                                        Color.Black.copy(alpha = 0.86f),
                                        Color.Black,
                                    )
                                }
                            )
                        )
                )

                // 4. Ambient Radial Vignette behind central card (Desktop only — keep mobile background bright & vibrant)
                if (!isMobile) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    AppColors.accent.copy(alpha = 0.10f),
                                    Color.Black.copy(alpha = 0.42f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.5f),
                                radius = size.width * 0.48f
                            )
                        )
                    }
                }

                // ── Main Scroll View for Auth Content ───────────────────
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    NetflixTopBar(
                        isMobile = isMobile,
                        state = state,
                        reduceMotion = reduceMotion,
                        onSwitchDomain = viewModel::switchDomain
                    )

                    Spacer(Modifier.height(if (isMobile) 10.dp else 24.dp))

                    NetflixAuthCard(
                        isMobile = isMobile,
                        state = state,
                        viewModel = viewModel,
                        reduceMotion = reduceMotion,
                    )

                    Spacer(Modifier.height(if (isMobile) 28.dp else 52.dp))

                    NetflixPageFooter(
                        isMobile = isMobile,
                        state = state,
                        reduceMotion = reduceMotion,
                        onSwitchDomain = viewModel::switchDomain
                    )

                    Spacer(Modifier.height(if (isMobile) 20.dp else 32.dp))
                }
            }
        }

        AppToastHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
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
    reduceMotion: Boolean,
) {
    val cardHeight = if (isMobile) 160.dp else 192.dp
    val spacing = if (isMobile) 12.dp else 16.dp
    val cardWidth = if (isMobile) 116.dp else 138.dp
    val itemStridePx = with(LocalDensity.current) { (cardHeight + spacing).toPx() }
    val cycleCount = 8
    val cycleHeightPx = itemStridePx * cycleCount

    val infiniteTransition = rememberInfiniteTransition(label = "anime_rails_motion")
    val up1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 32000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "col_left_1"
    )
    val down1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "col_left_2"
    )
    val down2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 34000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "col_right_1"
    )
    val up2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "col_right_2"
    )
    val scrollProgressUp1 = if (reduceMotion) 0f else up1
    val scrollProgressDown1 = if (reduceMotion) 0f else down1
    val scrollProgressDown2 = if (reduceMotion) 0f else down2
    val scrollProgressUp2 = if (reduceMotion) 0f else up2

    val railAlpha = if (isMobile) 0.65f else 0.75f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = railAlpha }
    ) {
        if (isMobile) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = -2.5f
                        scaleX = 1.08f
                        scaleY = 1.08f
                    },
                horizontalArrangement = Arrangement.Center,
            ) {
                MovingAnimeColumn(
                    posters = MovingAnimePostersLeft1,
                    scrollProgress = scrollProgressUp1,
                    isUpward = true,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                    reduceMotion = reduceMotion,
                )
                Spacer(Modifier.width(spacing))
                MovingAnimeColumn(
                    posters = MovingAnimePostersLeft2,
                    scrollProgress = scrollProgressDown1,
                    isUpward = false,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                    reduceMotion = reduceMotion,
                )
                Spacer(Modifier.width(spacing))
                MovingAnimeColumn(
                    posters = MovingAnimePostersRight2,
                    scrollProgress = scrollProgressUp2,
                    isUpward = true,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                    reduceMotion = reduceMotion,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = if (isMedium) (-16).dp else 24.dp)
                    .graphicsLayer {
                        rotationZ = -3.5f
                    },
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MovingAnimeColumn(
                    posters = MovingAnimePostersLeft1,
                    scrollProgress = scrollProgressUp1,
                    isUpward = true,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                    reduceMotion = reduceMotion,
                )

                MovingAnimeColumn(
                    posters = MovingAnimePostersLeft2,
                    scrollProgress = scrollProgressDown1,
                    isUpward = false,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                    reduceMotion = reduceMotion,
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = if (isMedium) 16.dp else (-24).dp)
                    .graphicsLayer {
                        rotationZ = 3.5f
                    },
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MovingAnimeColumn(
                    posters = MovingAnimePostersRight1,
                    scrollProgress = scrollProgressDown2,
                    isUpward = false,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                    reduceMotion = reduceMotion,
                )

                MovingAnimeColumn(
                    posters = MovingAnimePostersRight2,
                    scrollProgress = scrollProgressUp2,
                    isUpward = true,
                    cycleHeightPx = cycleHeightPx,
                    cardHeight = cardHeight,
                    cardWidth = cardWidth,
                    spacing = spacing,
                    reduceMotion = reduceMotion,
                )
            }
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
    reduceMotion: Boolean,
) {
    val quadrupledList = remember(posters) { posters + posters + posters + posters }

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
                width = cardWidth,
                reduceMotion = reduceMotion,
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
    reduceMotion: Boolean,
) {
    val inter = remember { MutableInteractionSource() }
    val isHovered by inter.collectIsHoveredAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (!reduceMotion && isHovered) 1.05f else 1f,
        animationSpec = MizukiOpenUiMotion.floatSpec(MizukiOpenUiMotion.FadeEnterMs, reduceMotion),
        label = "moving_card_scale"
    )

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiShape.MediaRadius)
            .squircleClip(cornerRadius = MizukiShape.MediaRadius)
            .hoverable(inter)
    ) {
        coil3.compose.AsyncImage(
            model = poster.imageUrl,
            contentDescription = poster.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.88f),
                        ),
                        startY = 60f
                    )
                )
        )

        Box(
            modifier = Modifier
                .padding(6.dp)
                .align(Alignment.TopEnd)
                .squircleBackground(color = Color(0xCC0A0D14), cornerRadius = 8.dp)
                .squircleClip(cornerRadius = 8.dp)
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(
                text = poster.badge,
                color = Color(0xFFFBBF24),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        Text(
            text = poster.title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 8.dp, vertical = 7.dp)
        )
    }
}

/**
 * Top navigation header with logo and tonal server switcher.
 */
@Composable
private fun NetflixTopBar(
    isMobile: Boolean,
    state: AuthUiState,
    reduceMotion: Boolean,
    onSwitchDomain: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "server_dot_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_pulse"
    )
    val dotAlpha = if (reduceMotion) 1f else pulse

    val serverInter = remember { MutableInteractionSource() }
    val serverHovered by serverInter.collectIsHoveredAsState()
    val serverBg by animateColorAsState(
        targetValue = if (serverHovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "server_pill_bg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index = 0, key = "authTopBar", reduceMotion = reduceMotion)
            .padding(
                horizontal = if (isMobile) 16.dp else 48.dp,
                vertical = if (isMobile) 14.dp else 28.dp,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (isMobile) 32.dp else 42.dp)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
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
                modifier = Modifier
                    .height(if (isMobile) 26.dp else 36.dp)
                    .weight(1f, fill = false),
                contentScale = ContentScale.Fit
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .mizukiPressFeedback(serverInter, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                .squircleBackground(color = serverBg, cornerRadius = 999.dp)
                .squircleClip(cornerRadius = 999.dp)
                .hoverable(serverInter)
                .clickable(interactionSource = serverInter, indication = null) { onSwitchDomain() }
                .height(44.dp)
                .padding(horizontal = if (isMobile) 12.dp else 14.dp)
        ) {
            val statusColor = if (state.isCustomDomain) Color(0xFF38BDF8) else Color(0xFF22C55E)
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .graphicsLayer { alpha = dotAlpha }
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = if (state.isCustomDomain) "Backup Server" else "Primary Server",
                color = AppColors.text,
                fontSize = if (isMobile) 11.5.sp else 12.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Centered floating login card with tonal surface.
 * Adapts dynamically for mobile screens with touch-friendly spacing and responsive widths.
 */
@Composable
private fun NetflixAuthCard(
    isMobile: Boolean,
    state: AuthUiState,
    viewModel: AuthViewModel,
    reduceMotion: Boolean,
) {
    val focusManager = LocalFocusManager.current
    val cardRadius = if (isMobile) MizukiShape.SheetRadius else 28.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (isMobile) 16.dp else 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = if (isMobile) 420.dp else 440.dp)
                .fillMaxWidth()
                .mizukiCardEntrance(index = 1, key = "authCard", reduceMotion = reduceMotion)
                .squircleBackground(color = NetflixAuthTokens.CardBg.copy(alpha = 0.94f), cornerRadius = cardRadius)
                .squircleClip(cornerRadius = cardRadius)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (isMobile) 20.dp else 48.dp,
                        vertical = if (isMobile) 26.dp else 44.dp,
                    )
            ) {
            if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.QR_CODE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 18.dp)
                        .squircleClip(cornerRadius = 18.dp)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        AuthMode.LOGIN to "Password",
                        AuthMode.QR_CODE to "QR Code"
                    ).forEach { (m, label) ->
                        val selected = state.mode == m
                        val tabInter = remember(m) { MutableInteractionSource() }
                        val tabBg by animateColorAsState(
                            targetValue = if (selected) AppColors.accent else Color.Transparent,
                            animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                            label = "auth_tab_bg",
                        )
                        val tabFg by animateColorAsState(
                            targetValue = if (selected) AppColors.onAccent else AppColors.text.copy(alpha = 0.65f),
                            animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                            label = "auth_tab_fg",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .mizukiPressFeedback(tabInter, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                                .squircleBackground(color = tabBg, cornerRadius = 14.dp)
                                .squircleClip(cornerRadius = 14.dp)
                                .hoverable(tabInter)
                                .clickable(interactionSource = tabInter, indication = null) {
                                    focusManager.safeClearFocus()
                                    viewModel.setMode(m)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = tabFg,
                                fontSize = if (isMobile) 13.sp else 12.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(Modifier.height(if (isMobile) 18.dp else 22.dp))
            }

            AnimatedContent(
                targetState = state.mode,
                transitionSpec = {
                    fadeIn(tween(if (reduceMotion) 0 else MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing)) togetherWith
                        fadeOut(tween(if (reduceMotion) 0 else MizukiOpenUiMotion.FadeExitMs, easing = MizukiOpenUiMotion.ExitEasing))
                },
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

            AnimatedContent(
                targetState = state.mode,
                transitionSpec = {
                    fadeIn(tween(if (reduceMotion) 0 else MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing)) togetherWith
                        fadeOut(tween(if (reduceMotion) 0 else MizukiOpenUiMotion.FadeExitMs, easing = MizukiOpenUiMotion.ExitEasing))
                },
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
                    else -> {
                        Text(
                            text = "Welcome back. Sign in to keep watching.",
                            color = NetflixAuthTokens.TextSecondary,
                            fontSize = if (isMobile) 12.5.sp else 13.5.sp,
                            lineHeight = if (isMobile) 17.sp else 18.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(if (isMobile) 16.dp else 20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .mizukiCardEntrance(index = 2, key = state.mode, reduceMotion = reduceMotion)
            ) {
                if (state.mode == AuthMode.QR_CODE) {
                    NetflixQrSignInPanel(
                        isMobile = isMobile,
                        state = state,
                        viewModel = viewModel,
                        reduceMotion = reduceMotion,
                    )
                } else {
                    AuthForm(
                        isMobile = isMobile,
                        state = state,
                        viewModel = viewModel,
                        reduceMotion = reduceMotion,
                    )
                }
            }
        }
    }
}
}

/**
 * Dedicated QR Code Sign-In Panel with live QR code, numeric user code, and status.
 */
@Composable
private fun NetflixQrSignInPanel(
    isMobile: Boolean,
    state: AuthUiState,
    viewModel: AuthViewModel,
    reduceMotion: Boolean,
) {
    val payload = state.tvPairingPayload

    LaunchedEffect(Unit) {
        if (state.tvPairingPayload.isNullOrBlank()) {
            viewModel.startTvPairing()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val qrBoxSize = if (isMobile) 180.dp else 210.dp

        val qrPulseTransition = rememberInfiniteTransition(label = "qr_pulse_anim")
        val pulse by qrPulseTransition.animateFloat(
            initialValue = 0.40f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "status_dot_pulse"
        )
        val statusPulseAlpha = if (reduceMotion) 1f else pulse

        Box(
            modifier = Modifier
                .size(qrBoxSize)
                .squircleBackground(color = AppColors.text, cornerRadius = 16.dp)
                .squircleClip(cornerRadius = 16.dp)
                .padding(12.dp),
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
                            modifier = Modifier
                                .height(44.dp)
                                .then(
                                    if (isAndroidTvPlatform) {
                                        Modifier.tvFocusableClick(
                                            shape = MizukiSquircleShape(12.dp),
                                            onClick = { viewModel.startTvPairing() },
                                        )
                                    } else {
                                        Modifier.clickable { viewModel.startTvPairing() }
                                    },
                                )
                                .padding(horizontal = 8.dp)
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
                QrCodeImage(
                    content = payload,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = "Anisurge Login QR Code"
                )
            }
        }

        Spacer(Modifier.height(if (isMobile) 16.dp else 20.dp))

        Text(
            text = "Or enter this code on your phone",
            color = NetflixAuthTokens.TextSecondary,
            fontSize = if (isMobile) 12.sp else 13.sp,
        )

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 12.dp)
                .squircleClip(cornerRadius = 12.dp)
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text(
                text = state.tvUserCode.orEmpty().ifBlank { "————" },
                color = Color(0xFF38BDF8),
                fontSize = if (isMobile) 24.sp else 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 3.sp,
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Open Anisurge → Settings → Sessions → Link TV / PC",
            color = NetflixAuthTokens.TextMuted,
            fontSize = if (isMobile) 11.sp else 11.5.sp,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        Spacer(Modifier.height(14.dp))

        val statusBg by animateColorAsState(
            targetValue = if (state.tvPairingConnected) Color(0x2222C55E) else Color(0x2238BDF8),
            animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
            label = "qr_status_bg",
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .squircleBackground(color = statusBg, cornerRadius = 999.dp)
                .squircleClip(cornerRadius = 999.dp)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .graphicsLayer { alpha = statusPulseAlpha }
                    .clip(CircleShape)
                    .background(if (state.tvPairingConnected) Color(0xFF22C55E) else Color(0xFF38BDF8))
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = state.tvPairingStatus,
                color = if (state.tvPairingConnected) Color(0xFF4ADE80) else Color(0xFFE2E8F0),
                fontSize = if (isMobile) 11.5.sp else 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(Modifier.height(if (isMobile) 18.dp else 22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NetflixSecondaryButton(
                text = "New Code",
                icon = Lucide.RefreshCw,
                modifier = Modifier.weight(1f),
                reduceMotion = reduceMotion,
                onClick = { viewModel.startTvPairing() }
            )

            NetflixSecondaryButton(
                text = "Use Password",
                icon = Lucide.Lock,
                modifier = Modifier.weight(1f),
                reduceMotion = reduceMotion,
                onClick = { viewModel.setMode(AuthMode.LOGIN) }
            )
        }
    }
}

/**
 * The Interactive Form Fields & primary action button.
 */
@Composable
private fun AuthForm(
    isMobile: Boolean = false,
    state: AuthUiState,
    viewModel: AuthViewModel,
    tvMode: Boolean = false,
    externalIdentifierFocus: FocusRequester? = null,
    reduceMotion: Boolean = rememberMizukiReduceMotion(),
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

    val fieldSpacing = if (isMobile) 12.dp else 16.dp

    Column(modifier = Modifier.fillMaxWidth()) {
        if (state.mode == AuthMode.REGISTER) {
            NetflixTextField(
                value = state.displayName,
                onValueChange = viewModel::onDisplayNameChange,
                label = "Username",
                placeholder = "3–15 letters or numbers",
                leadingIcon = Lucide.User,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
                isMobile = isMobile,
                reduceMotion = reduceMotion,
            )
            Spacer(Modifier.height(fieldSpacing))

            NetflixTextField(
                value = state.identifier,
                onValueChange = viewModel::onIdentifierChange,
                label = "Email Address",
                placeholder = "Enter your email address",
                leadingIcon = Lucide.Mail,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                onImeAction = { passwordFocus.safeRequestFocus() },
                isMobile = isMobile,
                reduceMotion = reduceMotion,
            )
            Spacer(Modifier.height(fieldSpacing))
        }

        if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.FORGOT_PASSWORD) {
            NetflixTextField(
                value = state.identifier,
                onValueChange = viewModel::onIdentifierChange,
                label = if (state.mode == AuthMode.LOGIN) "Email or username" else "Email Address",
                placeholder = if (state.mode == AuthMode.LOGIN) "Email or username" else "Enter your email address",
                leadingIcon = if (state.mode == AuthMode.LOGIN) Lucide.User else Lucide.Mail,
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
                reduceMotion = reduceMotion,
            )
            Spacer(Modifier.height(fieldSpacing))
        }

        if (state.mode == AuthMode.RESET_PASSWORD || state.mode == AuthMode.TOTP_CHALLENGE) {
            NetflixTextField(
                value = state.otp,
                onValueChange = viewModel::onOtpChange,
                label = if (state.mode == AuthMode.TOTP_CHALLENGE) "Authenticator Code" else "Verification Code",
                placeholder = if (state.mode == AuthMode.TOTP_CHALLENGE) "6-digit code or backup code" else "6-digit email code",
                leadingIcon = Lucide.Key,
                keyboardType = if (state.mode == AuthMode.TOTP_CHALLENGE) KeyboardType.Text else KeyboardType.Number,
                imeAction = if (state.mode == AuthMode.TOTP_CHALLENGE) ImeAction.Done else ImeAction.Next,
                onImeAction = {
                    if (state.mode == AuthMode.TOTP_CHALLENGE) viewModel.submit()
                    else passwordFocus.safeRequestFocus()
                },
                focusRequester = otpFocus,
                isMobile = isMobile,
                reduceMotion = reduceMotion,
            )
            SafeRequestFocusEffect(
                key = state.mode,
                enabled = true,
                delayMs = 100,
                requester = otpFocus,
            )
            Spacer(Modifier.height(fieldSpacing))
        }

        if (state.mode == AuthMode.LOGIN || state.mode == AuthMode.REGISTER || state.mode == AuthMode.RESET_PASSWORD) {
            NetflixTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = if (state.mode == AuthMode.RESET_PASSWORD) "New Password" else "Password",
                placeholder = "Password",
                leadingIcon = Lucide.Lock,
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
                reduceMotion = reduceMotion,
            )
            Spacer(Modifier.height(fieldSpacing))
        }

        if (state.mode == AuthMode.REGISTER || state.mode == AuthMode.RESET_PASSWORD) {
            NetflixTextField(
                value = state.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChange,
                label = "Confirm Password",
                placeholder = "Confirm password",
                leadingIcon = Lucide.Lock,
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onImeAction = { viewModel.submit() },
                isMobile = isMobile,
                reduceMotion = reduceMotion,
            )
            Spacer(Modifier.height(fieldSpacing))
        }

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
            reduceMotion = reduceMotion,
        )

        if (!tvMode) {
            if (state.mode == AuthMode.LOGIN) {
                Spacer(Modifier.height(if (isMobile) 14.dp else 18.dp))

                NetflixOrDivider()

                Spacer(Modifier.height(if (isMobile) 14.dp else 18.dp))

                NetflixSecondaryButton(
                    text = "Sign in with QR Code",
                    icon = Lucide.Tv,
                    reduceMotion = reduceMotion,
                    onClick = {
                        focusManager.safeClearFocus()
                        viewModel.setMode(AuthMode.QR_CODE)
                    }
                )

                Spacer(Modifier.height(if (isMobile) 16.dp else 20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Forgot password?",
                        color = NetflixAuthTokens.TextLink,
                        fontSize = if (isMobile) 12.5.sp else 13.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier
                            .height(44.dp)
                            .clickable {
                                focusManager.safeClearFocus()
                                viewModel.setMode(AuthMode.FORGOT_PASSWORD)
                            }
                            .padding(horizontal = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(if (isMobile) 20.dp else 24.dp))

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
                                .height(44.dp)
                                .squircleClip(cornerRadius = 6.dp)
                                .clickable {
                                    focusManager.safeClearFocus()
                                    viewModel.setMode(AuthMode.REGISTER)
                                }
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
                AuthMode.REGISTER -> {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        itemVerticalAlignment = Alignment.CenterVertically,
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
                                .squircleClip(cornerRadius = 6.dp)
                                .clickable {
                                    focusManager.safeClearFocus()
                                    viewModel.setMode(AuthMode.LOGIN)
                                }
                                .padding(horizontal = 4.dp, vertical = 12.dp)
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
                                .squircleClip(cornerRadius = 6.dp)
                                .clickable {
                                    focusManager.safeClearFocus()
                                    viewModel.setMode(AuthMode.LOGIN)
                                }
                                .padding(horizontal = 4.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(if (isMobile) 14.dp else 18.dp))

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
 * Tonal input field with animated focus surface.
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
    reduceMotion: Boolean = false,
) {
    var showPassword by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val fieldHeight = if (tvMode) 54.dp else if (isMobile) 50.dp else 52.dp

    val fieldScale by animateFloatAsState(
        targetValue = if (!reduceMotion && isFocused) 1.01f else 1f,
        animationSpec = MizukiOpenUiMotion.floatSpec(MizukiOpenUiMotion.FadeEnterMs, reduceMotion),
        label = "field_scale"
    )
    val fieldBg by animateColorAsState(
        targetValue = when {
            isFocused -> AppColors.surfaceVariant
            isHovered -> AppColors.surfaceVariant.copy(alpha = 0.92f)
            else -> NetflixAuthTokens.FieldBg.copy(alpha = 0.88f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "field_bg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isFocused) AppColors.text else NetflixAuthTokens.TextSecondary,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "field_icon",
    )

    Column {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight)
                .graphicsLayer {
                    scaleX = fieldScale
                    scaleY = fieldScale
                }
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
            cursorBrush = SolidColor(AppColors.accent),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .squircleBackground(color = fieldBg, cornerRadius = MizukiShape.ControlRadius)
                        .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = if (isMobile) 12.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (leadingIcon != null) {
                            Icon(
                                imageVector = leadingIcon,
                                contentDescription = label,
                                tint = iconTint,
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
                                    .size(44.dp)
                                    .then(
                                        if (tvMode) {
                                            Modifier.focusProperties { canFocus = false }
                                        } else {
                                            Modifier
                                        }
                                    ),
                            ) {
                                Icon(
                                    imageVector = if (showPassword) Lucide.Eye else Lucide.EyeOff,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = if (showPassword) AppColors.text else NetflixAuthTokens.TextSecondary,
                                    modifier = Modifier.size(if (isMobile) 17.dp else 19.dp)
                                )
                            }
                        }
                    }
                }
            }
        )
    }
}

/**
 * Primary action button with press feedback and TV focus chain.
 */
@Composable
private fun NetflixButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    tvMode: Boolean = false,
    passwordFocus: FocusRequester? = null,
    reduceMotion: Boolean = false,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            isLoading -> AppColors.accent.copy(alpha = 0.82f)
            hovered -> AppColors.accent
            else -> AppColors.accent
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "auth_primary_bg",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 999.dp)
            .squircleClip(cornerRadius = 999.dp)
            .hoverable(inter)
            .tvFocusableClick(
                enabled = !isLoading,
                shape = MizukiShape.Pill,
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
                color = AppColors.onAccent,
                strokeWidth = 2.5.dp,
            )
        } else {
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.onAccent,
                letterSpacing = 0.3.sp,
            )
        }
    }
}

/**
 * Secondary tonal capsule button.
 */
@Composable
private fun NetflixSecondaryButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = false,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.72f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "auth_secondary_bg",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.965f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 999.dp)
            .squircleClip(cornerRadius = 999.dp)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppColors.text,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
            }

            Text(
                text = text,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.text,
            )
        }
    }
}

/**
 * "OR" centered divider.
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
                .background(AppColors.text.copy(alpha = 0.10f))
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
                .background(AppColors.text.copy(alpha = 0.10f))
        )
    }
}

/**
 * Page footer with help, terms and server domain status.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetflixPageFooter(
    isMobile: Boolean,
    state: AuthUiState,
    reduceMotion: Boolean,
    onSwitchDomain: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .widthIn(max = 950.dp)
            .fillMaxWidth()
            .mizukiCardEntrance(index = 3, key = "authFooter", reduceMotion = reduceMotion)
            .padding(horizontal = if (isMobile) 16.dp else 24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AppColors.text.copy(alpha = 0.10f))
        )

        Spacer(Modifier.height(if (isMobile) 16.dp else 24.dp))

        Text(
            text = "Questions? Contact support.",
            modifier = Modifier.clickable {
                runCatching { uriHandler.openUri("https://t.me/anisurge") }
                    .recoverCatching { uriHandler.openUri("https://discord.gg/yR4T2dbeCx") }
            }
                .padding(vertical = 12.dp),
            textDecoration = TextDecoration.Underline,
            color = NetflixAuthTokens.TextPrimary,
            fontSize = if (isMobile) 13.sp else 14.sp,
            fontWeight = FontWeight.Normal
        )

        Spacer(Modifier.height(12.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (isMobile) 16.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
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
                modifier = Modifier
                    .height(44.dp)
                    .clickable { onSwitchDomain() }
                    .padding(horizontal = 4.dp)
            )
        }
    }
}

// ── TV Cloud QR & Password Auth Layout ─────────────────────

@Composable
private fun TvPasswordAuthLayout(
    state: AuthUiState,
    viewModel: AuthViewModel,
    reduceMotion: Boolean,
) {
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
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight()
                    .mizukiCardEntrance(index = 0, key = "tvAuthBrand", reduceMotion = reduceMotion),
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
                                .squircleBackground(color = AppColors.surface, cornerRadius = 14.dp)
                                .squircleClip(cornerRadius = 14.dp)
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
                        text = "All your anime.\nPerfectly synced.",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 44.sp,
                        letterSpacing = (-0.8).sp,
                    )

                    Text(
                        text = "Sign in with your phone in seconds — scan the QR code or enter credentials. Seamlessly synced across all your devices.",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier.widthIn(max = 440.dp),
                    )
                }

                Text(
                    "Remote · ↑↓ move · OK select",
                    color = Color.White.copy(alpha = 0.35f),
                    fontSize = 13.sp,
                )
            }

            Box(
                modifier = Modifier
                    .weight(0.95f)
                    .widthIn(max = 480.dp)
                    .fillMaxHeight()
                    .mizukiCardEntrance(index = 1, key = "tvAuthCard", reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface.copy(alpha = 0.94f), cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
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
                        reduceMotion = reduceMotion,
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
                    .squircleBackground(color = Color.White, cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp)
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
