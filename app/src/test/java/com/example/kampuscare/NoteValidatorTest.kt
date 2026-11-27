package com.example.kampuscare

import com.example.kampuscare.data.Field
import com.example.kampuscare.data.NoteInput
import com.example.kampuscare.data.NoteValidator
import com.example.kampuscare.data.ValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteValidatorTest {
    private val valid = NoteInput(
        "Lampu padam", "Penerangan", "Ruang 201", "Dua lampu di bagian belakang tidak menyala."
    )

    @Test
    fun inputValidDiterima() {
        assertTrue(NoteValidator.validate(valid).isEmpty())
    }

    @Test
    fun formKosongDitolakPadaSemuaField() {
        val errors = NoteValidator.validate(NoteInput("", "", "", ""))
        assertEquals(Field.values().toSet(), errors.keys)
    }

    @Test
    fun spasiTepiTidakDihitung() {
        val errors = NoteValidator.validate(valid.copy(judul = "   abcd   "))
        assertEquals(ValidationError.TOO_SHORT, errors[Field.JUDUL])
    }

    @Test
    fun petunjukKategoriDitolak() {
        val errors = NoteValidator.validate(valid.copy(kategori = "Pilih kategori"))
        assertEquals(ValidationError.REQUIRED, errors[Field.KATEGORI])
    }

    @Test
    fun batasPanjangDiterima() {
        listOf(5, 100).forEach {
            assertTrue(NoteValidator.validate(valid.copy(judul = "a".repeat(it))).isEmpty())
        }
        listOf(3, 80).forEach {
            assertTrue(NoteValidator.validate(valid.copy(lokasi = "a".repeat(it))).isEmpty())
        }
        listOf(20, 500).forEach {
            assertTrue(NoteValidator.validate(valid.copy(deskripsi = "a".repeat(it))).isEmpty())
        }
    }

    @Test
    fun melebihiBatasDitolak() {
        val errors = NoteValidator.validate(
            valid.copy(judul = "a".repeat(101), lokasi = "a".repeat(81), deskripsi = "a".repeat(501))
        )
        assertEquals(3, errors.size)
        assertTrue(errors.values.all { it == ValidationError.TOO_LONG })
    }
}
