package com.example.bookshelf

import com.example.bookshelf.data.model.Book
import com.example.bookshelf.ui.viewmodel.SearchUiState
import com.example.bookshelf.ui.viewmodel.SearchViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeBookRepository
    private lateinit var viewModel: SearchViewModel

    private val testBook = Book(
        id = "/works/OL1W",
        title = "Dune",
        author = "Frank Herbert",
        coverUrl = null
    )

    @Before
    fun setUp() {
        repository = FakeBookRepository()
        viewModel = SearchViewModel(repository)
    }

    @Test
    fun initialState_isIdle() {
        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun search_goesFromLoading_toSuccess() = runTest {
        repository.searchResults = listOf(testBook)
        viewModel.onQueryChange("dune")

        viewModel.search()
        runCurrent()
        assertEquals(SearchUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()   // finish the "network call"
        assertEquals(SearchUiState.Success(listOf(testBook)), viewModel.uiState.value)
    }

    @Test
    fun search_networkFailure_showsError() = runTest {
        repository.shouldThrowNetworkError = true
        viewModel.onQueryChange("dune")

        viewModel.search()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is SearchUiState.Error)
    }

    @Test
    fun retry_afterError_showsSuccess() = runTest {
        repository.shouldThrowNetworkError = true
        viewModel.onQueryChange("dune")
        viewModel.search()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SearchUiState.Error)

        // network comes back, user taps Retry
        repository.shouldThrowNetworkError = false
        repository.searchResults = listOf(testBook)
        viewModel.search()
        advanceUntilIdle()

        assertEquals(SearchUiState.Success(listOf(testBook)), viewModel.uiState.value)
    }

    @Test
    fun search_blankQuery_staysIdle() = runTest {
        viewModel.onQueryChange("   ")

        viewModel.search()
        advanceUntilIdle()

        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
        assertEquals(0, repository.searchCallCount)
    }

    @Test
    fun addToLibrary_marksBookAsSaved() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.savedIds.collect { }
        }

        viewModel.addToLibrary(testBook)
        advanceUntilIdle()

        assertTrue(testBook.id in viewModel.savedIds.value)
    }
}