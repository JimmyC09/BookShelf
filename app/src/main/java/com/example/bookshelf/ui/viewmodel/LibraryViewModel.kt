package com.example.bookshelf.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.repository.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val repository: BookRepository
) : ViewModel() {

    val savedBooks: StateFlow<List<BookEntity>> =
        repository.getSavedBooks()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError = _actionError.asStateFlow()

    fun toggleReadStatus(book: BookEntity) {
        viewModelScope.launch {
            try {
                repository.updateReadStatus(
                    book.id,
                    !book.isCompleted
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _actionError.value = "Unable to update reading status."
            }
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            try {
                repository.deleteBook(bookId)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _actionError.value = "Unable to delete book."
            }
        }
    }

    fun clearActionError() {
        _actionError.value = null
    }
}