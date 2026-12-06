package com.example.bookshelf

import android.app.Application
import androidx.room.Room
import com.example.bookshelf.data.local.BookDatabase
import com.example.bookshelf.data.remote.RetrofitClient
import com.example.bookshelf.data.repository.BookRepository
import com.example.bookshelf.data.repository.DefaultBookRepository

class BookShelfApplication : Application() {

    private val database: BookDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            BookDatabase::class.java,
            "bookshelf_database"
        ).build()
    }

    val repository: BookRepository by lazy {
        DefaultBookRepository(
            bookDao = database.bookDao(),
            bookApiService = RetrofitClient.apiService
        )
    }
}