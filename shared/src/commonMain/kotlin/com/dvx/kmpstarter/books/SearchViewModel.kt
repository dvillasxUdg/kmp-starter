package com.dvx.kmpstarter.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dvx.kmpstarter.network.ApiError
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SearchState {
    data object Start : SearchState

    data object Loading : SearchState

    data class Empty(
        val query: String,
    ) : SearchState

    data class Failed(
        val error: ApiError,
    ) : SearchState

    data class Results(
        val query: String,
        val books: List<Book>,
        val page: Int,
        val hasMore: Boolean,
        /** Son resultados guardados que no se pudieron actualizar. */
        val isOutdated: Boolean = false,
        val isLoadingMore: Boolean = false,
        val nextPageError: ApiError? = null,
    ) : SearchState
}

class SearchViewModel(
    private val repository: BooksRepository,
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _state = MutableStateFlow<SearchState>(SearchState.Start)
    val state: StateFlow<SearchState> = _state.asStateFlow()

    val library: StateFlow<List<Book>> =
        repository.observeLibrary().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val attempts = MutableStateFlow(0)
    private val nextPage = MutableStateFlow(NextPage())
    private var nextPageJob: Job? = null

    init {
        viewModelScope.launch {
            @OptIn(FlowPreview::class)
            val searches =
                _query
                    .map { it.trim() }
                    .distinctUntilChanged()
                    .debounce { if (it.length < MIN_QUERY_LENGTH) 0 else DEBOUNCE_MS }
            combine(searches, attempts) { query, _ -> query }.collectLatest(::search)
        }
    }

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun retry() = attempts.update { it + 1 }

    fun loadNextPage() {
        val current = _state.value as? SearchState.Results ?: return
        if (!current.hasMore || nextPage.value.isLoading) return
        nextPage.value = NextPage(isLoading = true)
        nextPageJob =
            viewModelScope.launch {
                nextPage.value = NextPage(error = repository.loadNextPage(current.query))
            }
    }

    private suspend fun search(query: String) {
        nextPageJob?.cancel()
        nextPage.value = NextPage()
        if (query.length < MIN_QUERY_LENGTH) {
            _state.value = SearchState.Start
            return
        }
        _state.value = SearchState.Loading
        coroutineScope {
            val refresh = MutableStateFlow<Refresh>(Refresh.Running)
            launch { refresh.value = Refresh.Done(repository.refreshSearch(query)) }
            combine(repository.observeSearch(query), refresh, nextPage) { results, status, next ->
                toState(query, results, status, next)
            }.collect { _state.value = it }
        }
    }

    private fun toState(
        query: String,
        results: SearchResults?,
        refresh: Refresh,
        nextPage: NextPage,
    ): SearchState {
        val error = (refresh as? Refresh.Done)?.error
        return when {
            !results?.books.isNullOrEmpty() -> {
                SearchState.Results(
                    query = query,
                    books = results.books,
                    page = results.page,
                    // Durante la actualización no se piden más páginas: la primera las reemplazaría.
                    hasMore = results.hasMore && refresh is Refresh.Done,
                    isOutdated = error != null,
                    isLoadingMore = nextPage.isLoading,
                    nextPageError = nextPage.error,
                )
            }

            error != null -> {
                SearchState.Failed(error)
            }

            results == null || refresh is Refresh.Running -> {
                SearchState.Loading
            }

            else -> {
                SearchState.Empty(query)
            }
        }
    }

    private data class NextPage(
        val isLoading: Boolean = false,
        val error: ApiError? = null,
    )

    private sealed interface Refresh {
        data object Running : Refresh

        data class Done(
            val error: ApiError?,
        ) : Refresh
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 3
        const val DEBOUNCE_MS = 400L
    }
}
