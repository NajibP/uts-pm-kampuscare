# Draf Jawaban Pertanyaan Analitis
Pahami dan tulis ulang dengan bahasamu sendiri; ini akan ditanyakan saat demonstrasi.

1. **SharedPreferences vs Room.** Pilihan urutan hanya satu nilai kecil berbentuk pasangan kunci–nilai
   (`sort_order`), cocok untuk SharedPreferences. Catatan berjumlah banyak, memiliki beberapa kolom,
   perlu di-query, diurutkan, diubah, dan dihapus per ID, sehingga cocok di database Room.

2. **SQLite, Entity, DAO, Room.** SQLite adalah mesin database berbasis file. Entity `Note` mendefinisikan
   tabel `notes`. `NoteDao` berisi operasi insert, update, delete, dan query. Room adalah lapisan di atas
   SQLite yang menghasilkan implementasi DAO dan memeriksa SQL saat kompilasi.

3. **Ubah pada record yang sama.** Rincian mengirim ID lewat Intent (`extra_note_id`). Repository membaca
   record lama dengan `getById(id)`, lalu `old.copy(...)` mengganti isi tanpa mengubah `id` dan
   `waktuDibuat`, kemudian `dao.update()` memperbarui baris dengan primary key tersebut. Jika record
   tidak ada, hasilnya NotFound dan tidak ada insert.

4. **Rotasi vs force stop.** Saat rotasi Activity dibuat ulang: ViewModel tetap hidup dan state View
   (teks input, pilihan Spinner) dipulihkan. Saat force stop, proses dimatikan sehingga ViewModel dan isian
   yang belum disimpan hilang; yang bertahan hanya data di penyimpanan: Room dan SharedPreferences.

5. **Alur Simpan.** Tombol Simpan > `FormViewModel.save()` (state Saving, tombol nonaktif) >
   `NoteRepository.save()` (validasi dan trim) > `NoteDao.insert()/update()` > SQLite >
   Room memberi tahu Flow > `ListViewModel` memperbarui UiState > `ListFragment` memanggil
   `submitList()` > DiffUtil memperbarui RecyclerView. Activity formulir menampilkan pesan lalu `finish()`.

6. **Masalah UI/UX yang diperbaiki.** BELUM DIISI — harus dari hasil pengujianmu sendiri:
   masalah, cara ditemukan (ID uji), screenshot sebelum, perubahan kode, screenshot sesudah.

7. **Perubahan kecil (batas judul).** Ubah `JUDUL_LENGTH = 5..100` di `NoteValidator.kt` (mis. `10..100`).
   Pesan galat otomatis mengikuti. Yang juga harus disesuaikan: `helper_title` di `strings.xml` dan
   pengujian batas di `NoteValidatorTest.kt`. DAO, Entity, dan skema database tidak berubah.
