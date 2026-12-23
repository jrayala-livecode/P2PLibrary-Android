package io.github.jrayala_livecode.p2plibrary.ui.nav

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import io.github.jrayala_livecode.p2plibrary.R

private data class Destination(val route: String, val label: String, val icon: Int)

private val DESTINATIONS = listOf(
    Destination(Routes.HOME, "Home", R.drawable.ic_home),
    Destination(Routes.EXPLORE, "Explore", R.drawable.ic_explore),
    Destination(Routes.LIBRARY, "Library", R.drawable.ic_library),
    Destination(Routes.SEARCH, "Search", R.drawable.ic_search),
)

@Composable
fun BottomBar(controller: NavHostController) {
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
