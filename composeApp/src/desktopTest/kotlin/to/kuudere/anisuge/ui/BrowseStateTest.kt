package com.r3ap3redit.anisurgex.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalTestApi::class)
class BrowseStateTest {
    @Test
    fun backRestoresGridPositionAndOnlyChangedQueryResetsIt() = runDesktopComposeUiTest(width = 480, height = 600) {
        lateinit var nav: NavHostController
        lateinit var grid: LazyGridState
        var query by mutableStateOf("same-filters")
        setContent {
            nav = rememberNavController()
            NavHost(nav, startDestination = "browse") {
                composable("browse") {
                    grid = rememberBrowseGridState(query)
                    TestGrid(grid)
                }
                composable("details") { Text("Details") }
            }
        }
        waitForIdle()
        runOnIdle { runBlocking { grid.scrollToItem(72, 19) } }
        val before = runOnIdle { grid.firstVisibleItemIndex to grid.firstVisibleItemScrollOffset }
        runOnIdle { nav.navigate("details") }
        waitForIdle()
        runOnIdle { nav.popBackStack() }
        waitForIdle()
        runOnIdle { assertEquals(before, grid.firstVisibleItemIndex to grid.firstVisibleItemScrollOffset) }
        runOnIdle { query = "changed-filters" }
        waitForIdle()
        runOnIdle { assertEquals(0, grid.firstVisibleItemIndex); assertEquals(0, grid.firstVisibleItemScrollOffset) }
    }

    @Test
    fun inactiveTabsRestoreListAndColumnOffsetsAfterDetailsAndSwitching() = runDesktopComposeUiTest(width = 480, height = 600) {
        lateinit var nav: NavHostController
        lateinit var holder: SaveableStateHolder
        lateinit var grid: LazyGridState
        lateinit var column: ScrollState
        var selected by mutableStateOf("Home")
        setContent {
            nav = rememberNavController()
            NavHost(nav, startDestination = "home") {
                composable("home") {
                    holder = rememberBrowseTabStateHolder("profile-one")
                    holder.SaveableStateProvider(selected) {
                        if (selected == "Home") {
                            column = rememberScrollState()
                            Column(Modifier.fillMaxSize().verticalScroll(column)) {
                                repeat(100) { Text("Home row $it", Modifier.height(60.dp)) }
                            }
                        } else {
                            grid = rememberBrowseGridState("watching")
                            TestGrid(grid)
                        }
                    }
                }
                composable("details") { Text("Anime details") }
            }
        }
        waitForIdle()
        runOnIdle { runBlocking { column.scrollTo(1027) }; selected = "Watchlist" }
        waitForIdle()
        runOnIdle { runBlocking { grid.scrollToItem(66, 27) } }
        val before = runOnIdle { grid.firstVisibleItemIndex to grid.firstVisibleItemScrollOffset }
        runOnIdle { nav.navigate("details") }
        waitForIdle()
        runOnIdle { nav.popBackStack() }
        waitForIdle()
        runOnIdle { assertEquals(before, grid.firstVisibleItemIndex to grid.firstVisibleItemScrollOffset); selected = "Home" }
        waitForIdle()
        runOnIdle { assertEquals(1027, column.value); selected = "Watchlist" }
        waitForIdle()
        runOnIdle { assertEquals(before, grid.firstVisibleItemIndex to grid.firstVisibleItemScrollOffset) }
    }

    @Test
    fun initialTabArgumentIsNotReappliedOnBackButNewArgumentsStillWork() = runDesktopComposeUiTest(width = 480, height = 600) {
        lateinit var nav: NavHostController
        var routeRequest by mutableStateOf(listOf<String?>("false", "Search", null))
        var selectedTab = ""
        var selectWatchlist: () -> Unit = {}
        var applications = 0
        setContent {
            nav = rememberNavController()
            NavHost(nav, startDestination = "home") {
                composable("home") {
                    var tab by rememberSaveable { mutableStateOf("Home") }
                    ApplyBrowseRouteRequest(routeRequest) { tab = routeRequest[1] ?: "Home"; applications++ }
                    SideEffect { selectedTab = tab; selectWatchlist = { tab = "Watchlist" } }
                    Text(tab)
                }
                composable("details") { Text("Details") }
            }
        }
        waitForIdle()
        runOnIdle { assertEquals("Search", selectedTab); selectWatchlist() }
        waitForIdle()
        runOnIdle { nav.navigate("details") }
        waitForIdle()
        runOnIdle { nav.popBackStack() }
        waitForIdle()
        runOnIdle { assertEquals("Watchlist", selectedTab); assertEquals(1, applications); routeRequest = listOf("false", "Calendar", null) }
        waitForIdle()
        runOnIdle { assertEquals("Calendar", selectedTab); assertEquals(2, applications) }
    }

    @Test
    fun stableItemKeysKeepNeighbourhoodWhenAMarkedItemMovesOutOfList() = runDesktopComposeUiTest(width = 480, height = 600) {
        lateinit var grid: LazyGridState
        var ids by mutableStateOf((0 until 180).toList())
        setContent {
            grid = rememberBrowseGridState("WATCHING")
            TestGrid(grid, ids)
        }
        waitForIdle()
        runOnIdle { runBlocking { grid.scrollToItem(60, 12) } }
        val anchor = runOnIdle { grid.layoutInfo.visibleItemsInfo.first().key }
        runOnIdle { ids = ids.filterNot { it == 10 } }
        waitForIdle()
        runOnIdle {
            assertTrue(grid.firstVisibleItemIndex > 40)
            assertTrue(grid.layoutInfo.visibleItemsInfo.any { it.key == anchor })
            ids = ids.filterNot { it == anchor }
        }
        waitForIdle()
        runOnIdle { assertTrue(grid.firstVisibleItemIndex > 40) }
    }

    @Composable
    private fun TestGrid(state: LazyGridState, ids: List<Int> = (0 until 180).toList()) {
        LazyVerticalGrid(GridCells.Fixed(3), state = state, modifier = Modifier.fillMaxSize()) {
            items(ids, key = { it }) { Text("Anime $it", Modifier.fillMaxWidth().height(80.dp)) }
        }
    }
}
