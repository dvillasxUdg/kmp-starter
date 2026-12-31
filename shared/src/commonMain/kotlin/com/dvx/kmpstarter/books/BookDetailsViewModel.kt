package com.dvx.kmpstarter.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dvx.kmpstarter.network.ApiError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BookDetailsState(
    val details: BookDetails? = null,
    val isLoading: Boolean = true,
    val error: ApiError? = null,
)

/** [appScope] vive más que la pantalla: así no se pierde lo último que escribió el usuario al salir. */
class BookDetailsViewModel(
    private val id: String,
    private val repository: BooksRepository,
    private val appScope: CoroutineScope,
) : ViewModel() {
    private val isLoading = MutableStateFlow(true)
    private val error = MutableStateFlow<ApiError?>(null)
    private val noteDraft = MutableStateFlow<String?>(null)
    private var job: Job? = null

    val state: StateFlow<BookDetailsState> =
        combine(repository.observeBook(id), noteDraft, isLoading, error) { details, draft, loading, error ->
            // Lo que se está escribiendo manda sobre lo guardado, que llega un poco después.
            BookDetailsState(details?.copy(note = draft ?: details.note), loading, error)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, BookDetailsState())

    init {
        load()
    }

    fun load() {
        if (job?.isActive == true) return
        job =
            viewModelScope.launch {
                isLoading.value = true
                error.value = null
                error.value = repository.refreshBook(id)
                isLoading.value = false
            }
    }

    fun setFavorite(isFavorite: Boolean) = save { repository.setFavorite(id, isFavorite) }

    fun setNote(note: String) {
        noteDraft.value = note
        save { repository.setNote(id, note) }
    }

    /** Sin esperar turno, para que los cambios lleguen al repositorio en orden. */
    private fun save(block: suspend () -> Unit) {
        appScope.launch(start = CoroutineStart.UNDISPATCHED) { block() }
    }
}
