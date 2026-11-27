package com.example.kampuscare.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed interface SaveResult {
    data class Success(val id: Long) : SaveResult
    data class Invalid(val errors: Map<Field, ValidationError>) : SaveResult
    object NotFound : SaveResult
}

/** Pusat validasi dan akses data. UI tidak pernah memanggil DAO secara langsung. */
class NoteRepository(
    private val dao: NoteDao,
    private val sortPreference: SortPreference
) {
    val sortOrder: StateFlow<SortOrder> = sortPreference.order

    fun setSortOrder(order: SortOrder) = sortPreference.save(order)

    fun observeNotes(order: SortOrder): Flow<List<Note>> = when (order) {
        SortOrder.NEWEST -> dao.observeNewest()
        SortOrder.OLDEST -> dao.observeOldest()
    }

    fun observeCount(): Flow<Int> = dao.observeCount()

    fun observeNote(id: Long): Flow<Note?> = dao.observeById(id)

    suspend fun getNote(id: Long): Note? = dao.getById(id)

    /** id = null berarti tambah baru; selain itu memperbarui record dengan ID tersebut. */
    suspend fun save(id: Long?, input: NoteInput): SaveResult {
        val errors = NoteValidator.validate(input)
        if (errors.isNotEmpty()) return SaveResult.Invalid(errors)
        val data = input.trimmed()

        if (id == null) {
            val newId = dao.insert(
                Note(
                    judul = data.judul,
                    kategori = data.kategori,
                    lokasi = data.lokasi,
                    deskripsi = data.deskripsi,
                    waktuDibuat = System.currentTimeMillis()
                )
            )
            return SaveResult.Success(newId)
        }

        val old = dao.getById(id) ?: return SaveResult.NotFound
        // copy() mempertahankan id dan waktuDibuat
        val updated = old.copy(
            judul = data.judul,
            kategori = data.kategori,
            lokasi = data.lokasi,
            deskripsi = data.deskripsi
        )
        return if (dao.update(updated) > 0) SaveResult.Success(id) else SaveResult.NotFound
    }

    suspend fun delete(id: Long): Boolean = dao.deleteById(id) > 0
}
