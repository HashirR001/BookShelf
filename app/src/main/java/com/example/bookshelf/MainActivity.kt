package com.example.bookshelf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookshelf.ui.theme.BookShelfTheme
import com.example.bookshelf.ui.viewmodel.BookViewModelFactory
import com.example.bookshelf.ui.viewmodel.LibraryViewModel
import com.example.bookshelf.ui.viewmodel.SearchUiState
import com.example.bookshelf.ui.viewmodel.SearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as BookShelfApplication).repository
        val factory = BookViewModelFactory(repository)

        setContent {
            BookShelfTheme {
                val searchViewModel: SearchViewModel = viewModel(factory = factory)
                val libraryViewModel: LibraryViewModel = viewModel(factory = factory)
                TestScreen(searchViewModel, libraryViewModel)
            }
        }
    }
}

// Temporary test screen
@Composable
fun TestScreen(searchViewModel: SearchViewModel, libraryViewModel: LibraryViewModel) {
    val state by searchViewModel.uiState.collectAsState()
    val savedBooks by libraryViewModel.books.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp)
    ) {
        Button(onClick = {
            searchViewModel.onQueryChange("harry potter")
            searchViewModel.search()
        }) {
            Text("Test search")
        }

        Text("Saved books in Room: ${savedBooks.size}")

        when (val s = state) {
            is SearchUiState.Idle -> Text("Idle")
            is SearchUiState.Loading -> Text("Loading...")
            is SearchUiState.Error -> Text("Error: ${s.message}")
            is SearchUiState.Success -> {
                Text("Found ${s.books.size} books")
                val first = s.books.firstOrNull()
                if (first != null) {
                    Text("First: ${first.title} by ${first.author}")
                    Button(onClick = { searchViewModel.addToLibrary(first) }) {
                        Text("Save first book")
                    }
                }
            }
        }
    }
}