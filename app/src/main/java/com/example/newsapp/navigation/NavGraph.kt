package com.example.newsapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.newsapp.data.local.BookmarkDatabase
import com.example.newsapp.data.repository.NewsRepository
import com.example.newsapp.ui.NewsUiState
import com.example.newsapp.ui.screens.BookmarkScreen
import com.example.newsapp.ui.screens.DetailScreen
import com.example.newsapp.ui.screens.HomeScreen
import com.example.newsapp.ui.screens.SearchScreen
import com.example.newsapp.viewmodel.NewsViewModel
import com.example.newsapp.viewmodel.NewsViewModelFactory
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Search : Screen("search", "Search", Icons.Default.Search)
    object Bookmarks : Screen("bookmarks", "Bookmarks", Icons.Default.Bookmark)
}

@Composable
fun AppNavGraph() {
    val context = LocalContext.current
    val database = BookmarkDatabase.getDatabase(context)
    val repository = NewsRepository(database.bookmarkDao())
    val factory = NewsViewModelFactory(repository)

    val navController = rememberNavController()
    val viewModel: NewsViewModel = viewModel(factory = factory)

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val items = listOf(Screen.Home, Screen.Search, Screen.Bookmarks)

            if (items.any { it.route == currentDestination?.route }) {
                NavigationBar(
                    tonalElevation = 8.dp,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(screen.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            alwaysShowLabel = false,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onSearchClick = { navController.navigate(Screen.Search.route) },
                    onDetailClick = { article ->
                        val encodedUrl = URLEncoder.encode(
                            article.url,
                            StandardCharsets.UTF_8.toString()
                        )
                        navController.navigate("detail/$encodedUrl")
                    }
                )
            }
            composable(Screen.Search.route) {
                SearchScreen(
                    viewModel = viewModel,
                    onArticleClick = { article ->
                        val encodedUrl = URLEncoder.encode(
                            article.url,
                            StandardCharsets.UTF_8.toString()
                        )
                        navController.navigate("detail/$encodedUrl")
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Bookmarks.route) {
                BookmarkScreen(
                    viewModel = viewModel,
                    onArticleClick = { article ->
                        val encodedUrl = URLEncoder.encode(
                            article.url,
                            StandardCharsets.UTF_8.toString()
                        )
                        navController.navigate("detail/$encodedUrl")
                    }
                )
            }
            composable(
                route = "detail/{url}",
                arguments = listOf(navArgument("url") { type = NavType.StringType })
            ) { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url") ?: ""
                val homeState by viewModel.homeUiState.collectAsState()
                val searchState by viewModel.searchUiState.collectAsState()
                val bookmarks by viewModel.bookmarks.collectAsState()

                val article = (homeState as? NewsUiState.Success)?.articles?.find { it.url == url }
                    ?: (searchState as? NewsUiState.Success)?.articles?.find { it.url == url }
                    ?: bookmarks.find { it.url == url }?.let { with(viewModel) { it.toArticle() } }

                DetailScreen(
                    article = article,
                    url = url,
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}