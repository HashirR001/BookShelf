package com.example.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bookshelf.navigation.LibraryRoute
import com.example.bookshelf.navigation.SearchRoute
import com.example.bookshelf.ui.screens.LibraryScreen
import com.example.bookshelf.ui.screens.SearchScreen
import com.example.bookshelf.ui.theme.BookShelfTheme
import com.example.bookshelf.ui.viewmodel.BookViewModelFactory
import com.example.bookshelf.ui.viewmodel.LibraryViewModel
import com.example.bookshelf.ui.viewmodel.SearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as BookShelfApplication).repository
        val factory = BookViewModelFactory(repository)

        setContent {
            BookShelfTheme {
                BookShelfApp(factory)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookShelfApp(factory: BookViewModelFactory) {
    val navController = rememberNavController()

    val searchViewModel: SearchViewModel = viewModel(factory = factory)
    val libraryViewModel: LibraryViewModel = viewModel(factory = factory)

    // which tab is showing
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val onLibraryTab = currentDestination?.hasRoute<LibraryRoute>() == true

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (onLibraryTab) "My Library" else "Search Books") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !onLibraryTab,
                    onClick = { navController.navigateToTab(SearchRoute) },
                    icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    label = { Text("Search") }
                )
                NavigationBarItem(
                    selected = onLibraryTab,
                    onClick = { navController.navigateToTab(LibraryRoute) },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("My Library") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SearchRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<SearchRoute> {
                SearchScreen(viewModel = searchViewModel)
            }
            composable<LibraryRoute> {
                LibraryScreen(viewModel = libraryViewModel)
            }
        }
    }
}

private fun NavHostController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}