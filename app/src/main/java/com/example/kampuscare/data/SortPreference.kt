package com.example.kampuscare.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SortOrder { NEWEST, OLDEST }

/** Menyimpan dan memulihkan pilihan urutan daftar dengan SharedPreferences. */
class SortPreference(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("kampuscare_prefs", Context.MODE_PRIVATE)

    private val _order = MutableStateFlow(read())
    val order: StateFlow<SortOrder> = _order.asStateFlow()

    fun save(order: SortOrder) {
        prefs.edit().putString(KEY_SORT, order.name).apply()
        _order.value = order
    }

    private fun read(): SortOrder {
        val saved = prefs.getString(KEY_SORT, null)
        return SortOrder.values().firstOrNull { it.name == saved } ?: SortOrder.NEWEST
    }

    private companion object {
        const val KEY_SORT = "sort_order"
    }
}
