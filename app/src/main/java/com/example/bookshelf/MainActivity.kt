package com.example.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookshelf.ui.BookShelfApp
import com.example.bookshelf.ui.theme.BookShelfTheme
import com.example.bookshelf.ui.viewmodel.BookViewModelFactory
import com.example.bookshelf.ui.viewmodel.LibraryViewModel
import com.example.bookshelf.ui.viewmodel.SearchViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )

        val repository =
            (application as BookShelfApplication).repository

        setContent {
            BookShelfTheme {

                val factory = remember {
                    BookViewModelFactory(repository)
                }

                val searchViewModel: SearchViewModel =
                    viewModel(factory = factory)

                val libraryViewModel: LibraryViewModel =
                    viewModel(factory = factory)

                BookShelfApp(
                    searchViewModel = searchViewModel,
                    libraryViewModel = libraryViewModel
                )
            }
        }
    }
}