package com.example.bookshelf

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.repository.BookRepository
import com.example.bookshelf.ui.viewmodel.BookViewModelFactory
import com.example.bookshelf.ui.viewmodel.SearchViewModel
import com.example.bookshelf.ui.viewmodel.LibraryViewModel
import com.example.bookshelf.ui.viewmodel.SearchUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

private class FakeBookRepository : BookRepository {

    val sampleBook = Book(
        id = "book-1",
        title = "Harry Potter",
        author = "J. K. Rowling",
        coverUrl = null
    )

    var shouldFail = false

    private val savedBooks =
        MutableStateFlow<List<BookEntity>>(emptyList())

    override fun getSavedBooks(): Flow<List<BookEntity>> {
        return savedBooks
    }

    override suspend fun searchBooks(
        query: String
    ): List<Book> {
        delay(100)

        if (shouldFail) {
            throw IOException("No internet connection")
        }

        return listOf(sampleBook)
    }

    override suspend fun saveBook(book: Book) {
        if (savedBooks.value.none { it.id == book.id }) {
            savedBooks.value = savedBooks.value + BookEntity(
                id = book.id,
                title = book.title,
                author = book.author,
                coverUrl = book.coverUrl
            )
        }
    }

    override suspend fun deleteBook(bookId: String) {
        savedBooks.value = savedBooks.value.filter {
            it.id != bookId
        }
    }

    override suspend fun updateReadStatus(
        bookId: String,
        isCompleted: Boolean
    ) {
        savedBooks.value = savedBooks.value.map {
            if (it.id == bookId) {
                it.copy(isCompleted = isCompleted)
            } else {
                it
            }
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeBookRepository()

    private val store = ViewModelStore()

    private fun createSearchViewModel(): SearchViewModel {
        return ViewModelProvider.create(
            store,
            BookViewModelFactory(repository)
        )[SearchViewModel::class.java]
    }

    private fun createLibraryViewModel(): LibraryViewModel {
        return ViewModelProvider.create(
            store,
            BookViewModelFactory(repository)
        )[LibraryViewModel::class.java]
    }

    @After
    fun tearDown() {
        store.clear()
    }

    @Test
    fun initialSearchStateIsIdle() = runTest {
        val viewModel = createSearchViewModel()

        assertEquals(
            SearchUiState.Idle,
            viewModel.searchState.value
        )
    }

    @Test
    fun blankQueryRemainsIdle() = runTest {
        val viewModel = createSearchViewModel()

        viewModel.updateQuery(" ")
        viewModel.search()

        assertEquals(
            SearchUiState.Idle,
            viewModel.searchState.value
        )
    }

    @Test
    fun searchTransitionsFromLoadingToSuccess() = runTest {
        val viewModel = createSearchViewModel()

        viewModel.updateQuery("Harry Potter")
        viewModel.search()

        assertEquals(
            SearchUiState.Loading,
            viewModel.searchState.value
        )

        advanceUntilIdle()

        assertEquals(
            SearchUiState.Success(
                listOf(repository.sampleBook)
            ),
            viewModel.searchState.value
        )
    }

    @Test
    fun failedSearchProducesErrorState() = runTest {
        repository.shouldFail = true

        val viewModel = createSearchViewModel()

        viewModel.updateQuery("Harry Potter")
        viewModel.search()

        advanceUntilIdle()

        assertTrue(
            viewModel.searchState.value is SearchUiState.Error
        )
    }

    @Test
    fun retryRecoversFromNetworkError() = runTest {
        repository.shouldFail = true

        val viewModel = createSearchViewModel()

        viewModel.updateQuery("Harry Potter")
        viewModel.search()

        advanceUntilIdle()

        assertTrue(
            viewModel.searchState.value is SearchUiState.Error
        )

        repository.shouldFail = false

        viewModel.retry()

        assertEquals(
            SearchUiState.Loading,
            viewModel.searchState.value
        )

        advanceUntilIdle()

        assertTrue(
            viewModel.searchState.value is SearchUiState.Success
        )
    }

    @Test
    fun savingBookUpdatesSavedBooksState() = runTest {
        val viewModel = createSearchViewModel()

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.savedBooks.collect {}
        }

        runCurrent()

        viewModel.saveBook(repository.sampleBook)

        runCurrent()

        assertEquals(
            1,
            viewModel.savedBooks.value.size
        )

        assertEquals(
            repository.sampleBook.id,
            viewModel.savedBooks.value.first().id
        )
    }

    @Test
    fun libraryReadStatusUpdatesReactively() = runTest {
        val viewModel = createLibraryViewModel()

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.savedBooks.collect {}
        }

        repository.saveBook(repository.sampleBook)

        runCurrent()

        val book = viewModel.savedBooks.value.first()

        viewModel.toggleReadStatus(book)

        runCurrent()

        assertTrue(
            viewModel.savedBooks.value.first().isCompleted
        )
    }

    @Test
    fun deletingBookUpdatesLibrary() = runTest {
        val viewModel = createLibraryViewModel()

        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler)
        ) {
            viewModel.savedBooks.collect {}
        }

        repository.saveBook(repository.sampleBook)

        runCurrent()

        viewModel.deleteBook(repository.sampleBook.id)

        runCurrent()

        assertTrue(
            viewModel.savedBooks.value.isEmpty()
        )
    }
}