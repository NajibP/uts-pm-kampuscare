@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.kampuscare.ui

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kampuscare.KampusCareApp
import com.example.kampuscare.data.Field
import com.example.kampuscare.data.Note
import com.example.kampuscare.data.NoteInput
import com.example.kampuscare.data.NoteRepository
import com.example.kampuscare.data.SaveResult
import com.example.kampuscare.data.SortOrder
import com.example.kampuscare.data.ValidationError
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "KampusCare"

private fun CreationExtras.repository(): NoteRepository =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KampusCareApp).repository

/** Satu factory untuk semua ViewModel. */
val AppViewModelFactory = viewModelFactory {
    initializer { HomeViewModel(repository()) }
    initializer { ListViewModel(repository()) }
    initializer { DetailViewModel(repository()) }
    initializer { FormViewModel(repository(), createSavedStateHandle()) }
    initializer { SettingsViewModel(repository()) }
}

/** Mengubah aliran data menjadi UiState dan menangani kegagalan. */
private fun <T> Flow<T>.asUiState(isEmpty: (T) -> Boolean): Flow<UiState<T>> =
    map { if (isEmpty(it)) UiState.Empty else UiState.Success(it) }
        .onStart<UiState<T>> { emit(UiState.Loading) }
        .catch {
            Log.e(TAG, "Gagal memuat data", it)
            emit(UiState.Error)
        }

class HomeViewModel(private val repository: NoteRepository) : ViewModel() {
    private val reload = MutableStateFlow(0)

    val count: StateFlow<UiState<Int>> = reload
        .flatMapLatest { repository.observeCount().asUiState { false } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    fun retry() = reload.update { it + 1 }
}

class ListViewModel(private val repository: NoteRepository) : ViewModel() {
    private val reload = MutableStateFlow(0)

    val notes: StateFlow<UiState<List<Note>>> =
        combine(repository.sortOrder, reload) { order, _ -> order }
            .flatMapLatest { order -> repository.observeNotes(order).asUiState { it.isEmpty() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    fun retry() = reload.update { it + 1 }
}

enum class DeleteStatus { IDLE, IN_PROGRESS, DELETED, FAILED }

class DetailViewModel(private val repository: NoteRepository) : ViewModel() {
    private val noteId = MutableStateFlow<Long?>(null)
    private val reload = MutableStateFlow(0)

    val note: StateFlow<UiState<Note>> =
        combine(noteId, reload) { id, _ -> id }
            .flatMapLatest { id ->
                repository.observeNote(id ?: -1L)
                    .map { found -> if (found == null) UiState.Empty else UiState.Success(found) }
                    .onStart<UiState<Note>> { emit(UiState.Loading) }
                    .catch {
                        Log.e(TAG, "Gagal memuat rincian", it)
                        emit(UiState.Error)
                    }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    private val _deleteStatus = MutableStateFlow(DeleteStatus.IDLE)
    val deleteStatus: StateFlow<DeleteStatus> = _deleteStatus.asStateFlow()

    fun load(id: Long) {
        noteId.value = id
    }

    fun retry() = reload.update { it + 1 }

    fun delete() {
        val id = noteId.value ?: return
        if (_deleteStatus.value == DeleteStatus.IN_PROGRESS) return
        _deleteStatus.value = DeleteStatus.IN_PROGRESS
        viewModelScope.launch {
            _deleteStatus.value = try {
                if (repository.delete(id)) DeleteStatus.DELETED else DeleteStatus.FAILED
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal menghapus", e)
                DeleteStatus.FAILED
            }
        }
    }

    fun deleteFailureShown() {
        _deleteStatus.value = DeleteStatus.IDLE
    }
}

sealed interface FormState {
    object Loading : FormState
    /** note = null pada mode tambah. */
    data class Editing(val note: Note?) : FormState
    object Saving : FormState
    object Saved : FormState
    object NotFound : FormState
    object LoadFailed : FormState
}

class FormViewModel(
    private val repository: NoteRepository,
    private val savedState: SavedStateHandle
) : ViewModel() {
    private val _state = MutableStateFlow<FormState>(FormState.Loading)
    val state: StateFlow<FormState> = _state.asStateFlow()

    private val _errors = MutableStateFlow<Map<Field, ValidationError>>(emptyMap())
    val errors: StateFlow<Map<Field, ValidationError>> = _errors.asStateFlow()

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    /** Penanda agar nilai awal hanya diisikan sekali (tidak menimpa ketikan saat rotasi). */
    var isFormFilled: Boolean
        get() = savedState.get<Boolean>("filled") ?: false
        set(value) {
            savedState["filled"] = value
        }

    private var noteId: Long? = null
    private var started = false

    fun start(id: Long?) {
        if (started) return
        started = true
        noteId = id
        load()
    }

    fun load() {
        val id = noteId
        if (id == null) {
            _state.value = FormState.Editing(null)
            return
        }
        _state.value = FormState.Loading
        viewModelScope.launch {
            _state.value = try {
                val note = repository.getNote(id)
                if (note == null) FormState.NotFound else FormState.Editing(note)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal memuat catatan", e)
                FormState.LoadFailed
            }
        }
    }

    fun save(input: NoteInput) {
        // Ketukan berulang diabaikan selama proses simpan berjalan atau sudah berhasil
        val current = _state.value as? FormState.Editing ?: return
        _state.value = FormState.Saving
        viewModelScope.launch {
            try {
                when (val result = repository.save(noteId, input)) {
                    is SaveResult.Success -> {
                        Log.d(TAG, "Catatan tersimpan, id=${result.id}")
                        _errors.value = emptyMap()
                        _state.value = FormState.Saved
                    }
                    is SaveResult.Invalid -> {
                        _errors.value = result.errors
                        _state.value = current
                    }
                    SaveResult.NotFound -> _state.value = FormState.NotFound
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal menyimpan", e)
                _saveFailed.value = true
                _state.value = current
            }
        }
    }

    fun clearError(field: Field) = _errors.update { it - field }

    fun saveFailureShown() {
        _saveFailed.value = false
    }
}

class SettingsViewModel(private val repository: NoteRepository) : ViewModel() {
    val sortOrder: StateFlow<SortOrder> = repository.sortOrder

    fun setSortOrder(order: SortOrder) = repository.setSortOrder(order)
}
