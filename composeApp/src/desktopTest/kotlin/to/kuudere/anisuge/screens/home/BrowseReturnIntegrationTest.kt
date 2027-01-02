package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.*
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.r3ap3redit.anisurgex.data.models.*
import com.r3ap3redit.anisurgex.data.services.*
import com.r3ap3redit.anisurgex.i18n.AppLocale
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.appStringsFor
import com.r3ap3redit.anisurgex.screens.search.SearchScreen
import com.r3ap3redit.anisurgex.screens.search.SearchViewModel
import com.r3ap3redit.anisurgex.screens.watchlist.WatchlistScreen
import com.r3ap3redit.anisurgex.screens.watchlist.WatchlistViewModel
import com.r3ap3redit.anisurgex.theme.AnisugTheme
import com.r3ap3redit.anisurgex.ui.rememberBrowseTabStateHolder
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.ConcurrentHashMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalTestApi::class)
class BrowseReturnIntegrationTest {
    private lateinit var client: HttpClient
    private lateinit var sessionStore: SessionStore
    private lateinit var settingsStore: SettingsStore
    private lateinit var watchlistService: WatchlistService
    private var search: SearchViewModel? = null
    private var watchlist: WatchlistViewModel? = null
    private val requests = CopyOnWriteArrayList<String>()
    private val folders = ConcurrentHashMap<String, String>()
    private val items = (0 until 140).map { AnimeItem(animeId = "anime-$it", title = AnimeTitle(english = "Anime $it"), folder = "WATCHING") }
    private val owner = "11111111-1111-4111-8111-111111111111"
    private val codec = Json { ignoreUnknownKeys = true }

    @Before fun setup() = runBlocking {
        AnisurgeApi.setBaseUrl("https://scroll-fixture.invalid")
        val dataStore = object : DataStore<Preferences> {
            private val values = MutableStateFlow(emptyPreferences())
            override val data: Flow<Preferences> = values
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
                values.value = transform(values.value)
                return values.value
            }
        }
        sessionStore = SessionStore(dataStore)
        settingsStore = SettingsStore(dataStore)
        val claims = """{"sub":"22222222-2222-4222-8222-222222222222","sid":"33333333-3333-4333-8333-333333333333","exp":4102444800}"""
        val jwt = "e30." + Base64.getUrlEncoder().withoutPadding().encodeToString(claims.toByteArray()) + ".test"
        val session = SessionInfo("project_r_scroll_fixture", jwt)
        sessionStore.save(session)
        items.forEach { folders[it.animeId] = "WATCHING" }
        client = HttpClient(OkHttp) {
            install(ContentNegotiation) { json(codec) }
            engine {
                addInterceptor { chain ->
                    val request = chain.request()
                    val path = request.url.encodedPath
                    requests += request.method + " " + path + "?" + request.url.query.orEmpty()
                    val response = when {
                        path.endsWith("/search") -> {
                            val offset = request.url.queryParameter("offset")?.toIntOrNull() ?: 0
                            val limit = request.url.queryParameter("limit")?.toIntOrNull() ?: 20
                            codec.encodeToString(SearchResponse(items.drop(offset).take(limit), items.size, limit, offset))
                        }
                        path == "/v1/watchlist" && request.method == "GET" -> {
                            val offset = request.url.queryParameter("offset")?.toIntOrNull() ?: 0
                            val limit = request.url.queryParameter("limit")?.toIntOrNull() ?: 20
                            val folder = request.url.queryParameter("folder")
                            val filtered = items.filter { folders.containsKey(it.animeId) && (folder == null || folders[it.animeId] == folder) }
                            codec.encodeToString(WatchlistResponse(data = filtered.drop(offset).take(limit).map {
                                WatchlistEntry(anime = it, folder = folders[it.animeId])
                            }, total = filtered.size, limit = limit, offset = offset, hasMore = offset + limit < filtered.size))
                        }
                        path == "/v1/watchlist" && request.method == "POST" -> {
                            val buffer = okio.Buffer()
                            request.body!!.writeTo(buffer)
                            val payload = codec.parseToJsonElement(buffer.readUtf8()).jsonObject
                            folders[payload.getValue("animeId").jsonPrimitive.content] = payload.getValue("folder").jsonPrimitive.content
                            codec.encodeToString(WatchlistUpdateResponse(success = true))
                        }
                        path.startsWith("/v1/watchlist/") && request.method == "DELETE" -> {
                            folders.remove(path.substringAfterLast('/'))
                            """{"success":true}"""
                        }
                        else -> error("Unexpected test request: ${request.method} $path")
                    }
                    Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                        .header("Content-Type", "application/json")
                        .body(response.toResponseBody("application/json".toMediaType())).build()
                }
            }
        }
        watchlistService = WatchlistService(sessionStore, client)
        Unit
    }

    @After fun cleanup() {
        search?.viewModelScope?.cancel()
        watchlist?.clear()
        watchlist?.viewModelScope?.cancel()
        client.close()
        AnisurgeApi.setBaseUrl("")
    }

    @Test fun realSearchScreenReturnsToSameAnimeAndOffsetWithoutRefetchingPages() = runDesktopComposeUiTest(width = 600, height = 760) {
        val vm = SearchViewModel(SearchService(sessionStore, client), settingsStore, LatestService(sessionStore, client)).also { search = it }
        lateinit var nav: NavHostController
        var tab = "Search"
        var changeTab: (String) -> Unit = {}
        setContent {
            CompositionLocalProvider(LocalAppStrings provides appStringsFor(AppLocale.default)) {
                AnisugTheme {
                    nav = rememberNavController()
                    NavHost(nav, startDestination = "home") {
                        composable("home") {
                            var selected by rememberSaveable { mutableStateOf("Search") }
                            val holder = rememberBrowseTabStateHolder("owner")
                            SideEffect { tab = selected; changeTab = { selected = it } }
                            holder.SaveableStateProvider(selected) {
                                if (selected == "Search") SearchScreen(vm, { id -> runOnUiThread { nav.navigate("detail/$id") } })
                                else com.r3ap3redit.anisurgex.ui.Text("Other tab")
                            }
                        }
                        composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { com.r3ap3redit.anisurgex.ui.Text("Anime details") }
                    }
                }
            }
        }
        awaitData { vm.uiState.value.results.isNotEmpty() }
        repeat(4) {
            val count = vm.uiState.value.results.size
            vm.search(loadMore = true)
            awaitData { vm.uiState.value.results.size > count }
        }
        waitForIdle()
        onNodeWithTag("search-results").performScrollToIndex(54)
        waitForIdle()
        val anchor = visibleAnime("Anime 48")
        val before = anchor.fetchSemanticsNode().boundsInRoot.center.y
        val loaded = vm.uiState.value.results.size
        val gets = requests.count { it.contains("/search?") }
        anchor.performClick()
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        onNodeWithText("Anime details").assertIsDisplayed()
        runBlocking { watchlistService.updateStatus("anime-48", "COMPLETED") }
        runOnIdle { nav.popBackStack() }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(before, visibleAnime("Anime 48").fetchSemanticsNode().boundsInRoot.center.y, absoluteTolerance = 0.5f)
        assertEquals(loaded, vm.uiState.value.results.size)
        assertEquals(gets, requests.count { it.contains("/search?") })
        runOnIdle { changeTab("Home") }
        waitForIdle()
        runOnIdle { changeTab("Search") }
        waitForIdle()
        assertEquals("Search", tab)
        assertEquals(before, visibleAnime("Anime 48").fetchSemanticsNode().boundsInRoot.center.y, absoluteTolerance = 0.5f)
        vm.onSortChange("Score")
        awaitData { !vm.uiState.value.isLoading }
        onNodeWithText("Discover").assertIsDisplayed()
    }

    @Test fun markingFromDetailsUpdatesLoadedWatchlistWithoutReturningToTop() = runDesktopComposeUiTest(width = 600, height = 760) {
        val vm = WatchlistViewModel(watchlistService, LibrarySyncService(sessionStore, client)).also { watchlist = it }
        lateinit var nav: NavHostController
        setContent {
            CompositionLocalProvider(LocalAppStrings provides appStringsFor(AppLocale.default)) {
                AnisugTheme {
                    nav = rememberNavController()
                    NavHost(nav, startDestination = "list") {
                        composable("list") { WatchlistScreen(vm, { id -> runOnUiThread { nav.navigate("detail/$id") } }) }
                        composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { com.r3ap3redit.anisurgex.ui.Text("Anime details") }
                    }
                }
            }
        }
        awaitData { vm.uiState.value.items.isNotEmpty() }
        repeat(4) {
            val count = vm.uiState.value.items.size
            vm.loadMore()
            awaitData { vm.uiState.value.items.size > count }
        }
        waitForIdle()
        onNodeWithTag("watchlist-results").performScrollToIndex(51)
        waitForIdle()
        val before = visibleAnime("Anime 48").fetchSemanticsNode().boundsInRoot.center.y
        val loaded = vm.uiState.value.items.size
        val gets = requests.count { it.startsWith("GET /v1/watchlist?") }
        visibleAnime("Anime 48").performClick()
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        onNodeWithText("Anime details").assertIsDisplayed()
        runBlocking { watchlistService.updateStatus("anime-48", "COMPLETED") }
        awaitData { vm.uiState.value.items.first { it.animeId == "anime-48" }.folder == "COMPLETED" }
        runOnIdle { nav.popBackStack() }
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(before, visibleAnime("Anime 48").fetchSemanticsNode().boundsInRoot.center.y, absoluteTolerance = 0.5f)
        assertEquals(loaded, vm.uiState.value.items.size)
        assertEquals(gets, requests.count { it.startsWith("GET /v1/watchlist?") })
        vm.onFolderChange("WATCHING")
        awaitData { !vm.uiState.value.isLoading && vm.uiState.value.items.isNotEmpty() }
        onNodeWithText("Library").assertIsDisplayed()
    }

    private fun DesktopComposeUiTest.awaitData(condition: () -> Boolean) {
        try {
            waitUntil(timeoutMillis = 10_000) { mainClock.advanceTimeByFrame(); condition() }
        } catch (failure: Throwable) {
            println("Requests: $requests")
            println("Search: ${search?.uiState?.value}")
            println("Watchlist: ${watchlist?.uiState?.value}")
            throw failure
        }
        waitForIdle()
    }

    private fun DesktopComposeUiTest.visibleAnime(title: String): SemanticsNodeInteraction {
        val nodes = onAllNodes(hasText(title)).fetchSemanticsNodes()
        val visible = nodes.filter { it.boundsInRoot.overlaps(Rect(0f, 0f, 600f, 760f)) }
        assertTrue(visible.isNotEmpty(), "$title should be visible")
        return onNode(hasText(title) and SemanticsMatcher("visible result") { it.id == visible.first().id })
    }
}
