package com.example.bookshelf.data.repository

import com.example.bookshelf.data.local.BookDao
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.remote.BookApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

interface BookRepository {

    fun getSavedBooks(): Flow<List<BookEntity>>

    suspend fun searchBooks(query: String): List<Book>

    suspend fun saveBook(book: Book)

    suspend fun deleteBook(bookId: String)

    suspend fun updateReadStatus(
        bookId: String,
        isCompleted: Boolean
    )
}

class DefaultBookRepository(
    private val bookDao: BookDao,
    private val bookApiService: BookApiService
) : BookRepository {

    override fun getSavedBooks(): Flow<List<BookEntity>> {
        return bookDao.getAllBooks()
    }

    override suspend fun searchBooks(
        query: String
    ): List<Book> = withContext(Dispatchers.IO) {
        bookApiService.searchBooks(query)
            .docs
            .filter { it.key.isNotBlank() }
            .map { it.toBook() }
            .distinctBy { it.id }
    }

    override suspend fun saveBook(book: Book) {
        withContext(Dispatchers.IO) {
            bookDao.insertBook(
                BookEntity(
                    id = book.id,
                    title = book.title,
                    author = book.author,
                    coverUrl = book.coverUrl
                )
            )
        }
    }

    override suspend fun deleteBook(bookId: String) {
        withContext(Dispatchers.IO) {
            bookDao.deleteBook(bookId)
        }
    }

    override suspend fun updateReadStatus(
        bookId: String,
        isCompleted: Boolean
    ) {
        withContext(Dispatchers.IO) {
            bookDao.updateReadStatus(
                bookId,
                isCompleted
            )
        }
    }
}