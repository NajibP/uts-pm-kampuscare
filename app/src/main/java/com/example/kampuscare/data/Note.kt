package com.example.kampuscare.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    /** Epoch milidetik. Diisi saat pertama disimpan dan tidak diubah lagi. */
    val waktuDibuat: Long
)
