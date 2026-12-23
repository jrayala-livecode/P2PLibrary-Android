package io.github.jrayala_livecode.p2plibrary.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import io.github.jrayala_livecode.p2plibrary.di.Session
import io.github.jrayala_livecode.p2plibrary.ui.detail.AlbumScreen
import io.github.jrayala_livecode.p2plibrary.ui.detail.ArtistScreen
import io.github.jrayala_livecode.p2plibrary.ui.detail.ArtistSongsScreen
import io.github.jrayala_livecode.p2plibrary.ui.detail.SongScreen
import io.github.jrayala_livecode.p2plibrary.ui.downloads.DownloadsScreen
import io.github.jrayala_livecode.p2plibrary.ui.explore.ExploreScreen
import io.github.jrayala_livecode.p2plibrary.ui.home.HomeScreen
import io.github.jrayala_livecode.p2plibrary.ui.library.LibraryScreen
import io.github.jrayala_livecode.p2plibrary.ui.player.NowPlayingHost
import io.github.jrayala_livecode.p2plibrary.ui.player.PlayerDeps
import io.github.jrayala_livecode.p2plibrary.ui.playlists.PlaylistScreen
import io.github.jrayala_livecode.p2plibrary.ui.search.SearchScreen

private fun NavBackStackEntry.arg(name: String) = arguments?.getString(name).orEmpty()

@Composable
fun AppNavHost(
    controller: NavHostController,
    nav: Navigator,
    session: Session,
    player: PlayerDeps,
    settings: @Composable (onDone: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(controller, startDestination = Routes.HOME, modifier = modifier) {
        composable(Routes.HOME) { HomeScreen(session.discovery, nav) }
        composable(Routes.EXPLORE) { ExploreScreen(session.discovery, nav) }
        composable(Routes.LIBRARY) { LibraryScreen(session.library, session.playlists, nav) }
        composable("${Routes.SEARCH}?q={q}", listOf(navArgument("q") { defaultValue = "" })) {
            SearchScreen(session.catalog, nav, it.arg("q"))
        }
        composable(Routes.PLAYER) { NowPlayingHost(player, session.canceller, nav::back) }
        composable(Routes.SETTINGS) { settings(nav::back) }
        composable(Routes.DOWNLOADS) { DownloadsScreen(session.downloads, session.canceller, nav) }
        composable(Routes.PLAYLIST) { PlaylistScreen(session.playlists, nav, it.arg("id")) }
        composable(Routes.ALBUM) {
            AlbumScreen(session.library, session.catalog, session.discovery, nav, it.arg("key"), it.arg("kind"))
        }
        composable(Routes.ARTIST) { ArtistScreen(session.catalog, session.discovery, nav, it.arg("mbid")) }
        composable(Routes.ARTIST_SONGS) { ArtistSongsScreen(session.library, nav, it.arg("name")) }
        composable(Routes.SONG) { SongScreen(session.catalog, nav, it.arg("mbid")) }
    }
}
