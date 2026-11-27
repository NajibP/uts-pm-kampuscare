package com.example.kampuscare.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: Note): Long

    /** Mengembalikan jumlah baris yang berubah (0 jika ID tidak ada). */
    @Update
    suspend fun update(note: Note): Int

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM notes WHERE id = :id")
    fun observeById(id: Long): Flow<Note?>

    @Query("SELECT * FROM notes ORDER BY waktuDibuat DESC, id DESC")
    fun observeNewest(): Flow<List<Note>>

    @Query("SELECT * FROM notes ORDER BY waktuDibuat ASC, id ASC")
    fun observeOldest(): Flow<List<Note>>

    @Query("SELECT COUNT(*) FROM notes")
    fun observeCount(): Flow<Int>
}
