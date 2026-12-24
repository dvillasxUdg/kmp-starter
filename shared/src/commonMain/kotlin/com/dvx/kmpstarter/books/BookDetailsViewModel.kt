package com.dvx.kmpstarter.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dvx.kmpstarter.network.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookDetailsViewModel(
    private val id: String,
    private val repository: BooksRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<ApiResult<BookDetails>?>(null)

    /** Es null mientras carga. */
    val state: StateFlow<ApiResult<BookDetails>?> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        if (job?.isActive == true) return
        job =
            viewModelScope.launch {
                _state.value = null
                _state.value = repository.details(id)
            }
    }
}
