package com.example.bookshelf

import com.example.bookshelf.data.model.Book
import com.example.bookshelf.ui.viewmodel.LibraryViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeBookRepository
    private lateinit var viewModel: LibraryViewModel

    private val testBook = Book(
        id = "/works/OL1W",
        title = "Dune",
        author = "Frank Herbert",
        coverUrl = null
    )

    @Before
    fun setUp() {
        repository = FakeBookRepository()
        viewModel = LibraryViewModel(repository)
    }

    @Test
    fun books_startEmpty() {
        assertTrue(viewModel.books.value.isEmpty())
    }

    @Test
    fun savedBook_showsUpInStateFlow() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.books.collect { }
        }

        repository.saveBook(testBook)
        advanceUntilIdle()

        assertEquals(1, viewModel.books.value.size)
        assertEquals("Dune", viewModel.books.value.first().title)
    }

    @Test
    fun toggleReadStatus_marksBookCompleted() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.books.collect { }
        }
        repository.saveBook(testBook)
        advanceUntilIdle()

        val saved = viewModel.books.value.first()
        assertFalse(saved.isCompleted)

        viewModel.toggleReadStatus(saved)
        advanceUntilIdle()

        assertTrue(viewModel.books.value.first().isCompleted)
    }

    @Test
    fun deleteBook_removesItFromStateFlow() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.books.collect { }
        }
        repository.saveBook(testBook)
        advanceUntilIdle()

        viewModel.deleteBook(viewModel.books.value.first())
        advanceUntilIdle()

        assertTrue(viewModel.books.value.isEmpty())
    }
}