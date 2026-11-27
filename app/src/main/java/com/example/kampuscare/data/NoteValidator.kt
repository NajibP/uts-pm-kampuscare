package com.example.kampuscare.data

/** Data mentah dari formulir. */
data class NoteInput(
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String
) {
    fun trimmed() = NoteInput(judul.trim(), kategori.trim(), lokasi.trim(), deskripsi.trim())
}

enum class Field { JUDUL, KATEGORI, LOKASI, DESKRIPSI }

enum class ValidationError { REQUIRED, TOO_SHORT, TOO_LONG }

object NoteValidator {
    val CATEGORIES = listOf("Penerangan", "Kebersihan", "Perabot", "Jaringan", "Lainnya")

    val JUDUL_LENGTH = 5..100
    val LOKASI_LENGTH = 3..80
    val DESKRIPSI_LENGTH = 20..500

    /** Hasil kosong berarti semua input valid. Spasi tepi tidak dihitung. */
    fun validate(input: NoteInput): Map<Field, ValidationError> {
        val data = input.trimmed()
        val errors = mutableMapOf<Field, ValidationError>()
        checkLength(data.judul, JUDUL_LENGTH)?.let { errors[Field.JUDUL] = it }
        if (data.kategori !in CATEGORIES) errors[Field.KATEGORI] = ValidationError.REQUIRED
        checkLength(data.lokasi, LOKASI_LENGTH)?.let { errors[Field.LOKASI] = it }
        checkLength(data.deskripsi, DESKRIPSI_LENGTH)?.let { errors[Field.DESKRIPSI] = it }
        return errors
    }

    private fun checkLength(value: String, range: IntRange): ValidationError? = when {
        value.isEmpty() -> ValidationError.REQUIRED
        value.length < range.first -> ValidationError.TOO_SHORT
        value.length > range.last -> ValidationError.TOO_LONG
        else -> null
    }
}
