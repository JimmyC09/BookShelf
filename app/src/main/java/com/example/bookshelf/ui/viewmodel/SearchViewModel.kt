package com.example.bookshelf.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.repository.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class SearchViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()

    private val _searchState =
        MutableStateFlow<SearchUiState>(SearchUiState.Idle)

    val searchState = _searchState.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError = _actionError.asStateFlow()

    val savedBooks: StateFlow<List<BookEntity>> =
        repository.getSavedBooks()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private var lastQuery = ""
    private var searchJob: Job? = null

    fun updateQuery(value: String) {
        _query.value = value
    }

    fun search() {
        val currentQuery = _query.value.trim()

        if (currentQuery.isBlank()) return

        executeSearch(currentQuery)
    }

    fun retry() {
        if (lastQuery.isNotBlank()) {
            executeSearch(lastQuery)
        }
    }

    private fun executeSearch(searchQuery: String) {
        searchJob?.cancel()
        lastQuery = searchQuery

        _searchState.value = SearchUiState.Loading

        searchJob = viewModelScope.launch {
            try {
                val books = repository.searchBooks(searchQuery)

                _searchState.value =
                    SearchUiState.Success(books)

            } catch (e: CancellationException) {
                throw e

            } catch (e: IOException) {
                _searchState.value = SearchUiState.Error(
                    "Unable to connect. Check your internet connection."
                )

            } catch (e: Exception) {
                _searchState.value = SearchUiState.Error(
                    "Unable to retrieve books. Please try again."
                )
            }
        }
    }

    fun saveBook(book: Book) {
        viewModelScope.launch {
            try {
                repository.saveBook(book)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _actionError.value = "Unable to save book."
            }
        }
    }

    fun clearActionError() {
        _actionError.value = null
    }
}