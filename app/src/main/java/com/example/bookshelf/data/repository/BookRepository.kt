package com.example.bookshelf.data.repository

import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    suspend fun searchBooks(query: String): List<Book>
    fun getSavedBooks(): Flow<List<BookEntity>>
    suspend fun saveBook(book: Book)
    suspend fun updateReadStatus(book: BookEntity, isCompleted: Boolean)
    suspend fun deleteBook(book: BookEntity)
}