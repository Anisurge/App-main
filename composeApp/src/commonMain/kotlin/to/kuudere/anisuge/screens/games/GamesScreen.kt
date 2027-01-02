package com.r3ap3redit.anisurgex.screens.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.ArrowRight
import com.composables.icons.lucide.Bot
import com.composables.icons.lucide.Brain
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Coins
import com.composables.icons.lucide.Dices
import com.composables.icons.lucide.Flame
import com.composables.icons.lucide.Gamepad2
import com.composables.icons.lucide.Gem
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Rocket
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Send
import com.composables.icons.lucide.Swords
import com.composables.icons.lucide.TrendingDown
import com.composables.icons.lucide.TrendingUp
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.screens.settings.BELI_SYMBOL
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AppToastBand
import com.r3ap3redit.anisurgex.ui.AppToastKind
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

private enum class GameCategory(val label: String) {
    Trending("Trending"),
    PlayFun("Play & Fun"),
    Helper("Luck & Spin"),
    Originals("Originals"),
}

private enum class GameKind(
    val title: String,
    val subtitle: String,
    val category: GameCategory,
    val icon: ImageVector,
) {
    Wheel("Berry Wheel", "Daily free spin & prizes", GameCategory.Helper, Lucide.Dices),
    HigherLower("Higher / Lower", "Compare ratings & build streaks", GameCategory.PlayFun, Lucide.Swords),
    Guess("Anime Guess", "Timed blur & pixel poster rounds", GameCategory.PlayFun, Lucide.Palette),
    Mines("Mines Sweeper", "Reveal safe gems & cash out", GameCategory.Originals, Lucide.Gem),
    Coin("Coin Flip", "Pick a side & wager Berries", GameCategory.Helper, Lucide.Coins),
    Crash("Crash Rocket", "Cash out before rocket breaks", GameCategory.Helper, Lucide.Rocket),
    Trivia("Anime Trivia", "Test knowledge for rewards", GameCategory.PlayFun, Lucide.Brain);

    val accent: Color
        get() = when (this) {
            Wheel -> GameColorGold
            HigherLower -> AppColors.accent
            Guess -> GameColorCyan
            Mines -> GameColorViolet
            Coin -> GameColorCoral
            Crash -> GameColorOrange
            Trivia -> GameColorEmerald
        }
}

private val visibleGames = listOf(
    GameKind.Wheel,
    GameKind.HigherLower,
    GameKind.Guess,
    GameKind.Mines,
    GameKind.Coin,
    GameKind.Crash,
    GameKind.Trivia,
)

@Composable
fun GamesScreen(
    viewModel: GamesViewModel,
    onBack: () -> Unit,
    onBuyBerries: () -> Unit = {},
    onExit: () -> Unit = {},
) {
    val state = viewModel.state
    var selectedGame by remember { mutableStateOf<GameKind?>(null) }
    var showSenseiModal by remember { mutableStateOf(false) }
    val reduceMotion = rememberMizukiReduceMotion()

    LaunchedEffect(Unit) {
        viewModel.ensureLoaded()
    }
    PlatformBackHandler(enabled = selectedGame != null || showSenseiModal) {
        if (showSenseiModal) {
            showSenseiModal = false
        } else {
            selectedGame = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background),
    ) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            IosGamesHeader(
                state = state,
                selectedGame = selectedGame,
                onBack = {
                    if (selectedGame == null) onBack() else selectedGame = null
                },
                onRefresh = { viewModel.loadStatus() },
                onBuyBerries = onBuyBerries,
                onOpenSensei = { showSenseiModal = true },
            )

            state.error?.let { error ->
                AppToastBand(
                    message = error,
                    kind = AppToastKind.Error,
                    onDismiss = viewModel::clearError,
                )
            }
            state.toast?.let { toast ->
                AppToastBand(
                    message = toast,
                    onDismiss = viewModel::clearToast,
                )
            }

            if (state.loading && state.status == null && state.isSignedIn) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.5.dp)
                }
                return@Column
            }

            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = selectedGame,
                    label = "games-nav",
                    transitionSpec = {
                        if (targetState != null) {
                            (
                                fadeIn(tween(if (reduceMotion) 0 else MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing)) +
                                    slideInHorizontally(tween(MizukiOpenUiMotion.CardRiseMs, easing = MizukiOpenUiMotion.DecelEasing)) { it / 5 }
                                )
                                .togetherWith(fadeOut(tween(MizukiOpenUiMotion.FadeExitMs, easing = MizukiOpenUiMotion.ExitEasing)))
                        } else {
                            (
                                fadeIn(tween(MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing)) +
                                    slideInHorizontally(tween(MizukiOpenUiMotion.CardRiseMs, easing = MizukiOpenUiMotion.DecelEasing)) { -it / 5 }
                                )
                                .togetherWith(fadeOut(tween(MizukiOpenUiMotion.FadeExitMs, easing = MizukiOpenUiMotion.ExitEasing)))
                        }
                    },
                ) { game ->
                    if (game == null) {
                        IosGamesLobby(
                            state = state,
                            onSelect = { selectedGame = it },
                            onOpenSensei = { showSenseiModal = true },
                        )
                    } else {
                        IosGameDetailWrapper(
                            game = game,
                            viewModel = viewModel,
                            state = state,
                            onExitGame = { selectedGame = null },
                        )
                    }
                }
            }
        }

        if (showSenseiModal) {
            RetroAiSenseiModal(
                viewModel = viewModel,
                state = state,
                onDismiss = { showSenseiModal = false },
            )
        }
    }
}

@Composable
private fun IosGamesHeader(
    state: GamesUiState,
    selectedGame: GameKind?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onBuyBerries: () -> Unit,
    onOpenSensei: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
    val stackActions = maxWidth < 420.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
                end = if (isDesktopPlatform) 110.dp else 16.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .squircleBackground(color = AppColors.surface, cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .bouncyClick(cornerRadius = 14.dp, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.ArrowLeft, "Back", tint = AppColors.text, modifier = Modifier.size(20.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = if (selectedGame == null) "PLAY" else "NOW PLAYING",
                color = AppColors.accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
            )
            Text(
                text = selectedGame?.title ?: "Arcade",
                color = AppColors.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (!stackActions) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .widthIn(max = 148.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp)
                    .bouncyClick(onClick = onBuyBerries)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(BELI_SYMBOL, color = AppColors.accent, fontWeight = FontWeight.Black, fontSize = 14.sp)
                Text(
                    formatBerries(state.status?.coins ?: 0),
                    color = AppColors.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .squircleBackground(color = GameColorViolet.copy(alpha = 0.15f), cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .bouncyClick(cornerRadius = 14.dp, onClick = onOpenSensei),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.Bot, contentDescription = "Arcade Sensei", tint = GameColorViolet, modifier = Modifier.size(18.dp))
            }

            if (selectedGame == null) {
                val refreshRotation = remember { Animatable(0f) }
                val scope = rememberCoroutineScope()
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .squircleBackground(color = AppColors.surface, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .bouncyClick(cornerRadius = 14.dp) {
                            scope.launch {
                                refreshRotation.animateTo(
                                    refreshRotation.value + 360f,
                                    tween(550, easing = FastOutSlowInEasing),
                                )
                            }
                            onRefresh()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.RefreshCw, "Refresh",
                        tint = AppColors.textMuted,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(refreshRotation.value),
                    )
                }
            }
        }
        }
    }

        if (stackActions) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
                        .squircleClip(cornerRadius = 16.dp)
                        .bouncyClick(onClick = onBuyBerries)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(BELI_SYMBOL, color = AppColors.accent, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text(
                        formatBerries(state.status?.coins ?: 0),
                        color = AppColors.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .squircleBackground(color = GameColorViolet.copy(alpha = 0.15f), cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .bouncyClick(cornerRadius = 14.dp, onClick = onOpenSensei),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.Bot, contentDescription = "Arcade Sensei", tint = GameColorViolet, modifier = Modifier.size(18.dp))
                }

                if (selectedGame == null) {
                    val refreshRotation = remember { Animatable(0f) }
                    val scope = rememberCoroutineScope()
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .squircleBackground(color = AppColors.surface, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .bouncyClick(cornerRadius = 14.dp) {
                                scope.launch {
                                    refreshRotation.animateTo(
                                        refreshRotation.value + 360f,
                                        tween(550, easing = FastOutSlowInEasing),
                                    )
                                }
                                onRefresh()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.RefreshCw, "Refresh",
                            tint = AppColors.textMuted,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(refreshRotation.value),
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun IosGamesLobby(
    state: GamesUiState,
    onSelect: (GameKind) -> Unit,
    onOpenSensei: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<GameCategory?>(null) }

    val filteredGames = remember(searchQuery, selectedCategory) {
        visibleGames.filter { game ->
            val matchesCategory = selectedCategory == null || game.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                game.title.contains(searchQuery, ignoreCase = true) ||
                game.subtitle.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    val reduceMotion = rememberMizukiReduceMotion()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val windowClass = mizukiWindowClass(maxWidth)
        val splitCatalog = windowClass == MizukiWindowClass.Expanded
        val tablet = windowClass != MizukiWindowClass.Compact
        val hPad = when (windowClass) {
            MizukiWindowClass.Compact -> 16.dp
            MizukiWindowClass.Medium -> 24.dp
            MizukiWindowClass.Expanded -> if (isDesktopPlatform) 28.dp else 40.dp
        }

        if (splitCatalog) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = hPad, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .width(300.dp)
                        .fillMaxHeight()
                        .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                        .squircleClip(cornerRadius = 24.dp)
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("CATALOG", color = AppColors.textDim, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    IosSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
                    IosCategoryPills(
                        selectedCategory = selectedCategory,
                        onSelectCategory = { selectedCategory = if (selectedCategory == it) null else it },
                    )
                    IosListGameRows(games = filteredGames, onSelect = onSelect, columns = 1)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!state.isSignedIn && !state.loading) SignedOutBanner()
                    if (searchQuery.isBlank() && selectedCategory == null) {
                        BentoHeroSpotlight(
                            canFreeWheel = state.status?.canFreeWheel == true,
                            onWheelClick = { onSelect(GameKind.Wheel) },
                            onHigherLowerClick = { onSelect(GameKind.HigherLower) },
                        )
                    }
                    IosStatsStrip(state)
                    ActiveSessionsStrip(state, onSelect = onSelect)
                    RetroSenseiBanner(onClick = onOpenSensei)
                    Spacer(Modifier.height(24.dp))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = hPad, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!state.isSignedIn && !state.loading) {
                    Box(Modifier.mizukiCardEntrance(index = 0, key = "gamesSignedOut", reduceMotion = reduceMotion)) {
                        SignedOutBanner()
                    }
                }
                if (searchQuery.isBlank() && selectedCategory == null) {
                    Box(Modifier.mizukiCardEntrance(index = 1, key = "gamesHero", reduceMotion = reduceMotion)) {
                        BentoHeroSpotlight(
                            canFreeWheel = state.status?.canFreeWheel == true,
                            onWheelClick = { onSelect(GameKind.Wheel) },
                            onHigherLowerClick = { onSelect(GameKind.HigherLower) },
                        )
                    }
                }
                IosSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
                IosCategoryPills(
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = if (selectedCategory == it) null else it },
                )
                Box(Modifier.mizukiCardEntrance(index = 3, key = "gamesStats", reduceMotion = reduceMotion)) {
                    IosStatsStrip(state)
                }
                ActiveSessionsStrip(state, onSelect = onSelect)
                Box(Modifier.mizukiCardEntrance(index = 4, key = "gamesSensei", reduceMotion = reduceMotion)) {
                    RetroSenseiBanner(onClick = onOpenSensei)
                }
                Text(
                    text = selectedCategory?.let { "${it.label} Games" } ?: "Arcade catalog",
                    color = AppColors.text,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                )
                Box(Modifier.mizukiCardEntrance(index = 5, key = "gamesList", reduceMotion = reduceMotion)) {
                    IosListGameRows(
                        games = filteredGames,
                        onSelect = onSelect,
                        columns = if (tablet) 2 else 1,
                    )
                }
                Spacer(Modifier.height(30.dp))
            }
        }
    }
}

@Composable
private fun RetroSenseiBanner(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
            .squircleClip(cornerRadius = 22.dp)
            .bouncyClick(pressedScale = 0.97f, cornerRadius = 22.dp, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            GameColorViolet.copy(alpha = 0.16f),
                            AppColors.surfaceVariant.copy(alpha = 0.8f),
                        ),
                    ),
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GameIconWell(Lucide.Bot, GameColorViolet)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Arcade Sensei AI", color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Box(
                        modifier = Modifier
                            .squircleBackground(color = GameColorViolet, cornerRadius = 8.dp)
                            .squircleClip(cornerRadius = 8.dp)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            "AI BOT",
                            color = if (AppColors.isDark) AppColors.surfaceVariant else Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
                Text(
                    "Stuck on trivia? Need a hint for Guess or game advice? Chat with Sensei.",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.ChevronRight, null, tint = GameColorViolet, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun SignedOutBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surfaceVariant.copy(alpha = 0.85f), cornerRadius = 22.dp)
            .squircleClip(cornerRadius = 22.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GameIconWell(Lucide.Lock, AppColors.accent)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Play & Earn Berries", color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Sign in to your Anisurge account to spin the daily wheel, claim prizes, and keep high scores.",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun IosSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .squircleBackground(color = AppColors.surface, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(horizontal = 14.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Lucide.Search, "Search", tint = AppColors.textMuted, modifier = Modifier.size(17.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = TextStyle(color = AppColors.text, fontSize = 14.sp),
            cursorBrush = SolidColor(AppColors.accent),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text("Search arcade games...", color = AppColors.textDim, fontSize = 14.sp)
                }
                inner()
            },
        )
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier.size(44.dp).bouncyClick { onQueryChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.X, "Clear", tint = AppColors.textMuted, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun IosCategoryPills(
    selectedCategory: GameCategory?,
    onSelectCategory: (GameCategory) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CategoryPillChip(
            label = "All Arcade",
            selected = selectedCategory == null,
            onClick = { if (selectedCategory != null) onSelectCategory(selectedCategory) },
        )
        GameCategory.entries.forEach { category ->
            CategoryPillChip(
                label = category.label,
                selected = selectedCategory == category,
                onClick = { onSelectCategory(category) },
            )
        }
    }
}

@Composable
private fun CategoryPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val bg by animateColorAsState(
        targetValue = if (selected) AppColors.accent else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "pillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "pillFg",
    )
    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .squircleBackground(color = bg, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .bouncyClick(cornerRadius = 14.dp, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = fg,
            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun BentoHeroSpotlight(
    canFreeWheel: Boolean,
    onWheelClick: () -> Unit,
    onHigherLowerClick: () -> Unit,
) {
    val floatingOffset = rememberFloatingOffset(amplitude = 6f)
    val heroIcon = if (canFreeWheel) Lucide.Dices else Lucide.Swords

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = 28.dp)
            .squircleClip(cornerRadius = 28.dp)
            .bouncyClick(
                pressedScale = 0.97f,
                cornerRadius = 28.dp,
                onClick = if (canFreeWheel) onWheelClick else onHigherLowerClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            AppColors.accent.copy(alpha = 0.12f),
                            AppColors.surfaceVariant.copy(alpha = 0.75f),
                            AppColors.surface,
                        ),
                        radius = 800f,
                    ),
                )
                .padding(22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .squircleBackground(
                                    color = if (canFreeWheel) GameColorEmerald else AppColors.accent,
                                    cornerRadius = 4.dp,
                                ),
                        )
                        Text(
                            if (canFreeWheel) "FREE DAILY SPIN READY" else "DAILY SPOTLIGHT",
                            color = AppColors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            if (canFreeWheel) "Berry Wheel of Fortune" else "Anime Higher / Lower",
                            color = AppColors.text,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            if (canFreeWheel) "Spin daily for free Berries & rare prize rewards" else "Compare anime ratings & build global streaks",
                            color = AppColors.textMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .squircleBackground(color = AppColors.accent, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Text(
                            if (canFreeWheel) "Spin Free Wheel" else "Play Challenge",
                            color = AppColors.onAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Icon(Lucide.ArrowRight, "Go", tint = AppColors.onAccent, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .offset(y = floatingOffset.dp)
                        .squircleBackground(color = AppColors.accent.copy(alpha = 0.15f), cornerRadius = 28.dp)
                        .squircleClip(cornerRadius = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(heroIcon, null, tint = AppColors.accent, modifier = Modifier.size(40.dp))
                }
            }
        }
    }
}

@Composable
private fun IosStatsStrip(state: GamesUiState) {
    val status = state.status
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IosStatWidget("Earned", "${BELI_SYMBOL}${formatBerries(status?.totalEarned ?: 0)}", Lucide.TrendingUp, GameColorEmerald, Modifier.weight(1f))
        IosStatWidget("Lost", "${BELI_SYMBOL}${formatBerries(status?.totalLost ?: 0)}", Lucide.TrendingDown, GameColorCoral, Modifier.weight(1f))
        IosStatWidget("Best Streak", "${status?.bestStreak ?: 0}", Lucide.Flame, GameColorGold, Modifier.weight(1f))
    }
}

@Composable
private fun IosStatWidget(
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 76.dp)
            .squircleBackground(color = AppColors.surface.copy(alpha = 0.92f), cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    label,
                    color = AppColors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    value,
                    color = accentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun ActiveSessionsStrip(state: GamesUiState, onSelect: (GameKind) -> Unit) {
    val active = state.status?.activeSessions.orEmpty()
    if (active.isEmpty()) return

    val pulseAlpha = rememberPulsingScale(minScale = 0.7f, maxScale = 1.0f, durationMillis = 900)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface.copy(alpha = 0.9f), cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp)
            .bouncyClick(cornerRadius = 20.dp) {
                when (active.firstOrNull()?.gameType) {
                    "mines" -> onSelect(GameKind.Mines)
                    "crash" -> onSelect(GameKind.Crash)
                    "higher-lower" -> onSelect(GameKind.HigherLower)
                    "guess" -> onSelect(GameKind.Guess)
                    "trivia" -> onSelect(GameKind.Trivia)
                    else -> {}
                }
            },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                Text(
                    "${active.size} active round${if (active.size == 1) "" else "s"} in progress",
                    color = AppColors.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
                Text(
                    "Resume your round and cash out Berries",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                )
            }
            Box(
                modifier = Modifier
                    .graphicsLayer { alpha = pulseAlpha }
                    .heightIn(min = 44.dp)
                    .squircleBackground(color = AppColors.accent, cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Resume", color = AppColors.onAccent, fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun IosListGameRows(
    games: List<GameKind>,
    onSelect: (GameKind) -> Unit,
    columns: Int = 1,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        games.chunked(columns.coerceAtLeast(1)).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { game ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .squircleBackground(color = AppColors.surface.copy(alpha = 0.92f), cornerRadius = 20.dp)
                            .squircleClip(cornerRadius = 20.dp)
                            .bouncyClick(pressedScale = 0.96f, cornerRadius = 20.dp) { onSelect(game) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            GameIconWell(game.icon, game.accent)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(game.title, color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    game.subtitle,
                                    color = AppColors.textMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 12.dp)
                                    .squircleClip(cornerRadius = 12.dp)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("Play", color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
                if (row.size < columns.coerceAtLeast(1)) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun IosGameDetailWrapper(
    game: GameKind,
    viewModel: GamesViewModel,
    state: GamesUiState,
    onExitGame: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val windowClass = mizukiWindowClass(maxWidth)
        val maxContent = when (windowClass) {
            MizukiWindowClass.Compact -> 720.dp
            MizukiWindowClass.Medium -> 880.dp
            MizukiWindowClass.Expanded -> 1080.dp
        }
        val hPad = when (windowClass) {
            MizukiWindowClass.Compact -> 16.dp
            MizukiWindowClass.Medium -> 24.dp
            MizukiWindowClass.Expanded -> if (isDesktopPlatform) 28.dp else 40.dp
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxContent)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = hPad, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 18.dp)
                    .squircleClip(cornerRadius = 18.dp)
                    .bouncyClick(pressedScale = 0.98f, cornerRadius = 18.dp, onClick = onExitGame)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GameIconWell(game.icon, game.accent, size = 40.dp, iconSize = 18.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("STAGE", color = AppColors.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                        Text(
                            game.title,
                            color = AppColors.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    "Back to catalog",
                    color = AppColors.accent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                )
            }

            when (game) {
                GameKind.Wheel -> WheelGame(viewModel, state)
                GameKind.Coin -> CoinFlipGame(viewModel, state)
                GameKind.HigherLower -> HigherLowerGame(viewModel, state)
                GameKind.Guess -> AnimeGuessGame(viewModel, state)
                GameKind.Mines -> MinesGame(viewModel, state)
                GameKind.Crash -> CrashGame(viewModel, state)
                GameKind.Trivia -> TriviaGame(viewModel, state)
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun RetroAiSenseiModal(
    viewModel: GamesViewModel,
    state: GamesUiState,
    onDismiss: () -> Unit,
) {
    var promptInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(state.retroAiChat.size) {
        if (state.retroAiChat.isNotEmpty()) {
            listState.animateScrollToItem(state.retroAiChat.size - 1)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val wide = mizukiWindowClass(maxWidth) != MizukiWindowClass.Compact
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (wide) 560.dp else 720.dp)
                    .then(
                        if (wide) Modifier.height(620.dp)
                        else Modifier.fillMaxHeight().padding(top = 36.dp),
                    )
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(12.dp)
                    .mizukiCardEntrance(index = 0, key = "senseiDialog", reduceMotion = rememberMizukiReduceMotion())
                    .squircleBackground(color = AppColors.surface, cornerRadius = 28.dp)
                    .squircleClip(cornerRadius = 28.dp)
                    .clickable(
                        enabled = false,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GameIconWell(Lucide.Bot, GameColorViolet, size = 40.dp, iconSize = 18.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Arcade Sensei AI",
                                    color = AppColors.text,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "Your arcade assistant",
                                    color = AppColors.textMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                                .squircleClip(cornerRadius = 14.dp)
                                .bouncyClick(cornerRadius = 14.dp, onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Lucide.X, "Close", tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (state.retroAiChat.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp),
                            ) {
                                GameIconWell(Lucide.Gamepad2, GameColorViolet, size = 56.dp, iconSize = 26.dp)
                                Text("Ask Sensei anything!", color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    "Get tips on Anime Higher/Lower, trivia hints, or arcade advice.",
                                    color = AppColors.textMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(8.dp))
                                listOf(
                                    "Give me a tip for Crash Rocket",
                                    "How do I win Higher / Lower?",
                                    "Recommend me a retro anime",
                                ).forEach { chip ->
                                    Box(
                                        modifier = Modifier
                                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                                            .squircleClip(cornerRadius = 14.dp)
                                            .heightIn(min = 44.dp)
                                            .bouncyClick(cornerRadius = 14.dp) {
                                                viewModel.sendRetroAiMessage(chip)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Text(chip, color = AppColors.text, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(state.retroAiChat) { msg ->
                                val isUser = msg.isUser
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.82f)
                                            .widthIn(max = 280.dp)
                                            .squircleBackground(
                                                color = if (isUser) AppColors.accent else AppColors.surfaceVariant,
                                                cornerRadius = 16.dp,
                                            )
                                            .squircleClip(cornerRadius = 16.dp)
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = msg.body,
                                            color = if (isUser) AppColors.onAccent else AppColors.text,
                                            fontSize = 13.sp,
                                        )
                                    }
                                }
                            }
                            if (state.retroAiBusy) {
                                item {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = GameColorViolet,
                                            strokeWidth = 2.dp,
                                        )
                                        Text("Sensei is thinking...", color = AppColors.textMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GameTextField(
                            value = promptInput,
                            onValueChange = { promptInput = it },
                            placeholder = "Ask Sensei...",
                            modifier = Modifier.weight(1f),
                            accent = GameColorViolet,
                        )
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .squircleBackground(color = GameColorViolet, cornerRadius = 14.dp)
                                .squircleClip(cornerRadius = 14.dp)
                                .bouncyClick(enabled = promptInput.isNotBlank() && !state.retroAiBusy, cornerRadius = 14.dp) {
                                    val text = promptInput
                                    promptInput = ""
                                    viewModel.sendRetroAiMessage(text)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Lucide.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
