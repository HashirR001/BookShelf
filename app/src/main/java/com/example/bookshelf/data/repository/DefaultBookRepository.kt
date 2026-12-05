package com.example.bookshelf.data.repository

import com.example.bookshelf.data.local.BookDao
import com.example.bookshelf.data.local.BookEntity
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.remote.BookApi
import com.example.bookshelf.data.remote.BookDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class DefaultBookRepository(
    private val api: BookApi,
    private val dao: BookDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BookRepository {

    override suspend fun searchBooks(query: String): List<Book> {
        return withContext(ioDispatcher) {
            api.searchBooks(query).docs.map { it.toBook() }
        }
    }

    override fun getSavedBooks(): Flow<List<BookEntity>> {
        return dao.getAllBooks()
    }

    override suspend fun saveBook(book: Book) {
        withContext(ioDispatcher) {
            dao.insertBook(
                BookEntity(
                    id = book.id,
                    title = book.title,
                    author = book.author,
                    coverUrl = book.coverUrl
                )
            )
        }
    }

    override suspend fun updateReadStatus(book: BookEntity, isCompleted: Boolean) {
        withContext(ioDispatcher) {
            dao.updateBook(book.copy(isCompleted = isCompleted))
        }
    }

    override suspend fun deleteBook(book: BookEntity) {
        withContext(ioDispatcher) {
            dao.deleteBook(book)
        }
    }
}

private fun BookDto.toBook(): Book {
    return Book(
        id = key,
        title = title,
        author = authorNames?.firstOrNull() ?: "Unknown author",
        coverUrl = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
    )
}