package com.dvx.kmpstarter.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dvx.kmpstarter.network.ApiError
import com.dvx.kmpstarter.network.ApiResult
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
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

    private val attempts = MutableStateFlow(0)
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
        if (!current.hasMore || nextPageJob?.isActive == true) return
        nextPageJob =
            viewModelScope.launch {
                _state.value = current.copy(nextPageError = null)
                val page = current.page + 1
                _state.value =
                    when (val result = repository.search(current.query, page)) {
                        is ApiResult.Failure -> {
                            current.copy(nextPageError = result.error)
                        }

                        is ApiResult.Success -> {
                            current.copy(
                                // La API puede repetir libros entre páginas.
                                books = (current.books + result.value.books).distinctBy { it.id },
                                page = page,
                                hasMore = result.value.hasMore,
                                nextPageError = null,
                            )
                        }
                    }
            }
    }

    private suspend fun search(query: String) {
        nextPageJob?.cancel()
        if (query.length < MIN_QUERY_LENGTH) {
            _state.value = SearchState.Start
            return
        }
        _state.value = SearchState.Loading
        _state.value =
            when (val result = repository.search(query, page = 1)) {
                is ApiResult.Failure -> {
                    SearchState.Failed(result.error)
                }

                is ApiResult.Success -> {
                    val books = result.value.books.distinctBy { it.id }
                    if (books.isEmpty()) {
                        SearchState.Empty(query)
                    } else {
                        SearchState.Results(query, books, page = 1, hasMore = result.value.hasMore)
                    }
                }
            }
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 3
        const val DEBOUNCE_MS = 400L
    }
}
