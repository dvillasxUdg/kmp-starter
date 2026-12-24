package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.network.ApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeBooksRepository(pages = listOf(listOf(book("1"), book("2"))))

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun searchesOnlyTheLastTextTyped() =
        test { viewModel ->
            viewModel.onQueryChange("qui")
            advanceTimeBy(100)
            viewModel.onQueryChange("quijote ")
            advanceUntilIdle()

            assertEquals(listOf("quijote" to 1), repository.searches)
            assertEquals(listOf("1", "2"), viewModel.results().books.map { it.id })
        }

    @Test
    fun shortTextReturnsToStart() =
        test { viewModel ->
            viewModel.search("quijote")
            viewModel.search("qu")
            assertEquals(SearchState.Start, viewModel.state.value)
            assertEquals(1, repository.searches.size)
        }

    @Test
    fun showsEmpty() =
        test { viewModel ->
            repository.pages = emptyList()
            viewModel.search("xyz")
            assertEquals(SearchState.Empty("xyz"), viewModel.state.value)
        }

    @Test
    fun retriesAfterError() =
        test { viewModel ->
            repository.error = ApiError.Connection
            viewModel.search("quijote")
            assertEquals(SearchState.Failed(ApiError.Connection), viewModel.state.value)

            repository.error = null
            viewModel.retry()
            advanceUntilIdle()
            assertEquals(2, viewModel.results().books.size)
        }

    @Test
    fun appendsNextPageWithoutRepeatedBooks() =
        test { viewModel ->
            repository.pages = listOf(listOf(book("1"), book("2")), listOf(book("2"), book("3")))
            viewModel.search("quijote")
            viewModel.loadNextPage()
            viewModel.loadNextPage()
            advanceUntilIdle()

            assertEquals(listOf("quijote" to 1, "quijote" to 2), repository.searches)
            assertEquals(listOf("1", "2", "3"), viewModel.results().books.map { it.id })
            assertEquals(false, viewModel.results().hasMore)
        }

    @Test
    fun nextPageErrorKeepsBooksAndCanRetry() =
        test { viewModel ->
            repository.pages = listOf(listOf(book("1")), listOf(book("2")))
            viewModel.search("quijote")
            repository.error = ApiError.Server
            viewModel.loadNextPage()
            advanceUntilIdle()
            assertEquals(ApiError.Server, viewModel.results().nextPageError)
            assertEquals(1, viewModel.results().books.size)

            repository.error = null
            viewModel.loadNextPage()
            advanceUntilIdle()
            assertEquals(null, viewModel.results().nextPageError)
            assertEquals(2, viewModel.results().books.size)
        }

    private fun test(block: suspend TestScope.(SearchViewModel) -> Unit) =
        runTest(dispatcher) { block(SearchViewModel(repository)) }

    private fun SearchViewModel.results() = assertIs<SearchState.Results>(state.value)

    private fun SearchViewModel.search(text: String) {
        onQueryChange(text)
        dispatcher.scheduler.advanceUntilIdle()
    }
}
