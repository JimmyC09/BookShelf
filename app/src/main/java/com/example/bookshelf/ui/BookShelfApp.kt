package com.example.bookshelf.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bookshelf.ui.screens.SearchScreen
import com.example.bookshelf.ui.screens.LibraryScreen
import com.example.bookshelf.ui.viewmodel.SearchViewModel
import com.example.bookshelf.ui.viewmodel.LibraryViewModel

@Composable
fun BookShelfApp(
    searchViewModel: SearchViewModel,
    libraryViewModel: LibraryViewModel
) {
    val navController = rememberNavController()

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = currentRoute == "search",
                    onClick = {
                        navController.navigate("search") {
                            popUpTo(
                                navController.graph.startDestinationId
                            ) {
                                saveState = true
                            }

                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text("Search")
                    }
                )

                NavigationBarItem(
                    selected = currentRoute == "library",
                    onClick = {
                        navController.navigate("library") {
                            popUpTo(
                                navController.graph.startDestinationId
                            ) {
                                saveState = true
                            }

                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.LocalLibrary,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text("My Library")
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "search",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("search") {
                SearchScreen(
                    viewModel = searchViewModel
                )
            }

            composable("library") {
                LibraryScreen(
                    viewModel = libraryViewModel
                )
            }
        }
    }
}