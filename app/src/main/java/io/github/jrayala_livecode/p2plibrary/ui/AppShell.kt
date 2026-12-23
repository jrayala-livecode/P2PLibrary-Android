package io.github.jrayala_livecode.p2plibrary.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.di.Session
import io.github.jrayala_livecode.p2plibrary.ui.common.LocalImageUrl
import io.github.jrayala_livecode.p2plibrary.ui.common.LocalTrackActions
import io.github.jrayala_livecode.p2plibrary.ui.detail.AlbumScreen
import io.github.jrayala_livecode.p2plibrary.ui.detail.ArtistScreen
import io.github.jrayala_livecode.p2plibrary.ui.detail.ArtistSongsScreen
import io.github.jrayala_livecode.p2plibrary.ui.detail.SongScreen
import io.github.jrayala_livecode.p2plibrary.ui.explore.ExploreScreen
import io.github.jrayala_livecode.p2plibrary.ui.home.HomeScreen
import io.github.jrayala_livecode.p2plibrary.ui.library.LibraryScreen
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator
import io.github.jrayala_livecode.p2plibrary.ui.nav.Routes
import io.github.jrayala_livecode.p2plibrary.ui.player.MiniPlayerHost
import io.github.jrayala_livecode.p2plibrary.ui.player.NowPlayingHost
import io.github.jrayala_livecode.p2plibrary.ui.player.PlayerDeps
import io.github.jrayala_livecode.p2plibrary.ui.search.SearchScreen

private data class Destination(val route: String, val label: String, val icon: Int)

private val DESTINATIONS = listOf(
    Destination(Routes.HOME, "Home", R.drawable.ic_home),
    Destination(Routes.EXPLORE, "Explore", R.drawable.ic_explore),
    Destination(Routes.LIBRARY, "Library", R.drawable.ic_library),
    Destination(Routes.SEARCH, "Search", R.drawable.ic_search),
)

/** The signed-in app: bottom bar and screens for one server. */
@Composable
fun AppShell(session: Session, player: PlayerDeps, settings: @Composable (onDone: () -> Unit) -> Unit) {
    val controller = rememberNavController()
    val nav = remember(controller) { Navigator(controller) }
    val actions = remember(nav) { PlayingTrackActions(player.player, nav) }
    val entry by controller.currentBackStackEntryAsState()
    CompositionLocalProvider(
        LocalImageUrl provides session.server::resolve,
        LocalTrackActions provides actions,
    ) {
        Scaffold(
            bottomBar = {
                Column {
                    if (entry?.destination?.route != Routes.PLAYER) MiniPlayerHost(player, nav::player)
                    BottomBar(controller)
                }
            },
        ) { padding ->
            NavHost(
                controller,
                startDestination = Routes.HOME,
                modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())
                    .consumeWindowInsets(padding),
            ) {
                composable(Routes.HOME) { HomeScreen(session.discovery, nav) }
                composable(Routes.EXPLORE) { ExploreScreen(session.discovery, nav) }
                composable(Routes.LIBRARY) { LibraryScreen(session.library, nav) }
                composable("${Routes.SEARCH}?q={q}", listOf(navArgument("q") { defaultValue = "" })) {
                    SearchScreen(session.catalog, nav, it.arguments?.getString("q").orEmpty())
                }
                composable(Routes.PLAYER) { NowPlayingHost(player, session.canceller, nav::back) }
                composable(Routes.SETTINGS) { settings(nav::back) }
                composable(Routes.ALBUM, listOf(navArgument("key") { type = NavType.StringType })) {
                    AlbumScreen(
                        session.library, session.catalog, session.discovery, nav,
                        key = it.arguments?.getString("key").orEmpty(),
                        kind = it.arguments?.getString("kind").orEmpty(),
                    )
                }
                composable(Routes.ARTIST) {
                    ArtistScreen(session.catalog, session.discovery, nav, it.arguments?.getString("mbid").orEmpty())
                }
                composable(Routes.ARTIST_SONGS) {
                    ArtistSongsScreen(session.library, nav, it.arguments?.getString("name").orEmpty())
                }
                composable(Routes.SONG) {
                    SongScreen(session.catalog, nav, it.arguments?.getString("mbid").orEmpty())
                }
            }
        }
    }
}

@Composable
private fun BottomBar(controller: NavHostController) {
    val entry by controller.currentBackStackEntryAsState()
    val current = entry?.destination?.route
    NavigationBar {
        DESTINATIONS.forEach { destination ->
            val selected = current?.startsWith(destination.route) == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    controller.navigate(destination.route) {
                        popUpTo(controller.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = !selected
                    }
                },
                icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                label = { Text(destination.label) },
            )
        }
    }
}
