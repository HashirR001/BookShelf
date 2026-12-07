package com.example.bookshelf

import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.repository.BookRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.IOException

class FakeBookRepository : BookRepository {

    private val savedBooks = MutableStateFlow<List<BookEntity>>(emptyList())

    var searchResults: List<Book> = emptyList()
    var shouldThrowNetworkError = false
    var searchCallCount = 0

    override suspend fun searchBooks(query: String): List<Book> {
        searchCallCount++
        delay(1000)
        if (shouldThrowNetworkError) {
            throw IOException("No network")
        }
        return searchResults
    }

    override fun getSavedBooks(): Flow<List<BookEntity>> {
        return savedBooks
    }

    override suspend fun saveBook(book: Book) {
        val entity = BookEntity(
            id = book.id,
            title = book.title,
            author = book.author,
            coverUrl = book.coverUrl
        )
        savedBooks.value = savedBooks.value + entity
    }

    override suspend fun updateReadStatus(book: BookEntity, isCompleted: Boolean) {
        savedBooks.value = savedBooks.value.map {
            if (it.id == book.id) it.copy(isCompleted = isCompleted) else it
        }
    }

    override suspend fun deleteBook(book: BookEntity) {
        savedBooks.value = savedBooks.value.filterNot { it.id == book.id }
    }
}