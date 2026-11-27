package com.example.kampuscare

import android.app.Application
import com.example.kampuscare.data.AppDatabase
import com.example.kampuscare.data.NoteRepository
import com.example.kampuscare.data.SortPreference

/** Satu instance Repository dipakai bersama oleh semua ViewModel. */
class KampusCareApp : Application() {
    val repository: NoteRepository by lazy {
        NoteRepository(AppDatabase.getInstance(this).noteDao(), SortPreference(this))
    }
}
