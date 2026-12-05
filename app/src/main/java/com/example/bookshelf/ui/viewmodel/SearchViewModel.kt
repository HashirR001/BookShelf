package com.example.bookshelf.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(val books: List<Book>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

class SearchViewModel(private val repository: BookRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val savedIds: StateFlow<Set<String>> = repository.getSavedBooks()
        .map { books -> books.map { it.id }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun search() {
        val searchText = _query.value.trim()
        if (searchText.isEmpty()) return

        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            try {
                val books = repository.searchBooks(searchText)
                _uiState.value = SearchUiState.Success(books)
            } catch (e: IOException) {
                _uiState.value = SearchUiState.Error("No internet connection. Check your connection and try again.")
            } catch (e: Exception) {
                _uiState.value = SearchUiState.Error("Something went wrong: ${e.message}")
            }
        }
    }

    fun addToLibrary(book: Book) {
        viewModelScope.launch {
            repository.saveBook(book)
        }
    }
}