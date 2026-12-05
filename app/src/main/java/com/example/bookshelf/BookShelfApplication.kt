package com.example.bookshelf

import android.app.Application
import com.example.bookshelf.data.local.BookDatabase
import com.example.bookshelf.data.remote.NetworkClient
import com.example.bookshelf.data.repository.BookRepository
import com.example.bookshelf.data.repository.DefaultBookRepository

class BookShelfApplication : Application() {

    val repository: BookRepository by lazy {
        val database = BookDatabase.getDatabase(this)
        DefaultBookRepository(
            api = NetworkClient.bookApi,
            dao = database.bookDao()
        )
    }
}