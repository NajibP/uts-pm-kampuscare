package com.example.kampuscare.ui

/** State tampilan: memuat, kosong, berhasil, atau gagal. */
sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    object Empty : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    object Error : UiState<Nothing>
}
