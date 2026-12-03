package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.detail.DetailScreen
import com.example.ui.directory.DirectoryScreen
import com.example.ui.explore.ExploreScreen
import com.example.ui.home.HomeScreen
import com.example.ui.navigation.AppRoutes
import com.example.ui.schedule.ScheduleScreen
import com.example.ui.theme.NekoStreamTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent { NekoStreamTheme { NekoStreamApp() } }
  }
}

private data class TopTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val TOP_TABS =
  listOf(
    TopTab("home", "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    TopTab("explore", "Jelajah", Icons.Filled.Explore, Icons.Outlined.Explore),
    TopTab("directory", "Direktori", Icons.Filled.ViewList, Icons.Outlined.ViewList),
    TopTab("schedule", "Jadwal", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NekoStreamApp() {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination
  val currentRoute = currentDestination?.route.orEmpty()
  val isTopLevel = TOP_TABS.any { currentRoute.startsWith(it.route) }

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail && isTopLevel) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.background,
        ) {
          Spacer(modifier = Modifier.size(16.dp))
          TOP_TABS.forEach { tab ->
            val selected =
              currentDestination?.hierarchy?.any { it.route?.startsWith(tab.route) == true } == true
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(navController, tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.label,
                )
              },
              label = { Text(tab.label) },
              colors =
                NavigationRailItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                  unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
              modifier = Modifier.testTag("nav_rail_${tab.route}"),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
          if (isTopLevel) {
            Column {
              TopAppBar(
                title = {
                  Text(
                    text = topTitle(currentRoute),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                  )
                },
                actions = {
                  if (!currentRoute.startsWith("explore")) {
                    IconButton(
                      onClick = { navigateToTab(navController, "explore") },
                      modifier = Modifier.minimumInteractiveComponentSize().testTag("top_search_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Cari",
                        tint = MaterialTheme.colorScheme.onBackground,
                      )
                    }
                  }
                  IconButton(
                    onClick = { navController.navigate(AppRoutes.detailRoute(hint = "random")) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("top_random_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Casino,
                      contentDescription = "Judul Acak",
                      tint = MaterialTheme.colorScheme.onBackground,
                    )
                  }
                },
                colors =
                  TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                  ),
              )
              HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
              )
            }
          }
        },
        bottomBar = {
          if (!useRail && isTopLevel) {
            Column {
              HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
              )
              NavigationBar(
                containerColor = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars,
              ) {
                TOP_TABS.forEach { tab ->
                  val selected =
                    currentDestination?.hierarchy?.any { it.route?.startsWith(tab.route) == true } ==
                      true
                  NavigationBarItem(
                    selected = selected,
                    onClick = { navigateToTab(navController, tab.route) },
                    icon = {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                      )
                    },
                    label = { Text(tab.label, maxLines = 1) },
                    colors =
                      NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      ),
                    modifier = Modifier.testTag("nav_bar_${tab.route}"),
                  )
                }
              }
            }
          }
        },
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = AppRoutes.HOME,
          modifier = Modifier.fillMaxSize(),
        ) {
          composable(AppRoutes.HOME) {
            HomeScreen(
              onOpenSeries = { slug, url ->
                navController.navigate(
                  AppRoutes.detailRoute(slug = slug, url = url, hint = "series")
                )
              },
              onOpenEpisode = { slug, url ->
                navController.navigate(
                  AppRoutes.detailRoute(slug = slug, url = url, hint = "episode")
                )
              },
              onOpenDetail = { slug, url ->
                navController.navigate(AppRoutes.detailRoute(slug = slug, url = url, hint = "auto"))
              },
              onNavigateToCategory = { catSlug ->
                navController.navigate("explore?category=${Uri.encode(catSlug)}&genre=") {
                  popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                  launchSingleTop = true
                }
              },
              modifier = Modifier.padding(innerPadding),
            )
          }

          composable(
            route = "explore?category={category}&genre={genre}",
            arguments =
              listOf(
                navArgument("category") {
                  type = NavType.StringType
                  defaultValue = ""
                },
                navArgument("genre") {
                  type = NavType.StringType
                  defaultValue = ""
                },
              ),
          ) { entry ->
            val cat = entry.arguments?.getString("category")?.takeIf { it.isNotBlank() }
            val genre = entry.arguments?.getString("genre")?.takeIf { it.isNotBlank() }
            ExploreScreen(
              initialCategory = cat,
              initialGenre = genre,
              onOpenDetail = { slug, url ->
                navController.navigate(AppRoutes.detailRoute(slug = slug, url = url, hint = "auto"))
              },
              modifier = Modifier.padding(innerPadding),
            )
          }

          composable(AppRoutes.DIRECTORY) {
            DirectoryScreen(
              onOpenSeries = { slug, url ->
                navController.navigate(
                  AppRoutes.detailRoute(slug = slug, url = url, hint = "series")
                )
              },
              onOpenDetail = { slug, url ->
                navController.navigate(AppRoutes.detailRoute(slug = slug, url = url, hint = "auto"))
              },
              modifier = Modifier.padding(innerPadding),
            )
          }

          composable(AppRoutes.SCHEDULE) {
            ScheduleScreen(
              onOpenDetailUrl = { url ->
                navController.navigate(AppRoutes.detailRoute(url = url, hint = "auto"))
              },
              modifier = Modifier.padding(innerPadding),
            )
          }

          composable(
            route = AppRoutes.DETAIL,
            arguments =
              listOf(
                navArgument("slug") {
                  type = NavType.StringType
                  defaultValue = ""
                },
                navArgument("url") {
                  type = NavType.StringType
                  defaultValue = ""
                },
                navArgument("hint") {
                  type = NavType.StringType
                  defaultValue = "auto"
                },
              ),
          ) { entry ->
            val slug = entry.arguments?.getString("slug")
            val url = entry.arguments?.getString("url")
            val hint = entry.arguments?.getString("hint") ?: "auto"
            DetailScreen(
              slug = slug,
              url = url,
              hint = hint,
              onBack = { navController.popBackStack() },
              onNavigateToDetail = { nextSlug, nextUrl, nextHint ->
                navController.navigate(
                  AppRoutes.detailRoute(slug = nextSlug, url = nextUrl, hint = nextHint)
                )
              },
              onNavigateToGenre = { genreSlug ->
                navController.navigate("explore?category=&genre=${Uri.encode(genreSlug)}") {
                  popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                  launchSingleTop = true
                }
              },
            )
          }
        }
      }
    }
  }
}

private fun navigateToTab(navController: NavHostController, route: String) {
  val targetRoute = if (route == "explore") "explore?category=&genre=" else route
  navController.navigate(targetRoute) {
    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
  }
}

private fun topTitle(route: String): String =
  when {
    route.startsWith("home") -> "Cuaca"
    route.startsWith("explore") -> "Jelajah"
    route.startsWith("directory") -> "Direktori"
    route.startsWith("schedule") -> "Jadwal"
    else -> "Cuaca"
  }
