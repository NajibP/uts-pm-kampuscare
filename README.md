# KampusCare — Aplikasi Catatan Fasilitas Kampus

UTS Pemrograman Mobile · Teknologi Informasi · Dosen: Muhayat, M.IT

## Identitas
- Nama: Najib Rabbani Syarif
- NIM: 240104040058
- Kelas: TI24B

## Versi alat
| Alat | Versi |
|---|---|
| Android Studio | Rabbit 2 - 2026.2.2 Patch 2 (Build #AI-262.10968.63.2622.16975389) |
| Gradle (wrapper) | 8.11.1 |
| Android Gradle Plugin | 8.7.3 |
| Kotlin / KSP | 2.0.21 / 2.0.21-1.0.28 |
| Room | 2.6.1 |
| compileSdk / targetSdk / minSdk | 35 / 35 / 26 |
| Perangkat uji | Emulator Medium Phone, Android 17 (API 37) |

## Cara menjalankan
1. Buka folder proyek di Android Studio, pilih Trust Project.
2. Pastikan Gradle JDK versi 17 atau 21, lalu tunggu Gradle Sync (perlu internet pertama kali).
3. Jalankan konfigurasi `app` pada emulator/HP Android 8.0 atau lebih baru.
4. Build APK: `gradlew.bat assembleDebug`. Unit test: `gradlew.bat testDebugUnitTest`.

## Fitur
- Tambah, baca, ubah, hapus catatan (tersimpan di Room).
- Validasi formulir dengan pesan perbaikan.
- Daftar RecyclerView, rincian, konfirmasi hapus, kondisi memuat/kosong/gagal.
- Urutan terbaru/terlama disimpan di SharedPreferences.
- Pencatatan lifecycle di Logcat (tag `KampusCareLifecycle`).

## Struktur aplikasi
```
app/src/main/java/com/example/kampuscare/
  KampusCareApp.kt          penyedia Repository
  data/  Note, NoteDao, AppDatabase, SortPreference, NoteValidator, NoteRepository
  ui/    MainActivity, FormActivity, LifecycleLogActivity,
         HomeFragment, ListFragment, DetailFragment, SettingsFragment,
         DeleteDialogFragment, NoteAdapter, ViewModels, UiState, UiUtils
app/schemas/                skema Room (dibuat otomatis saat build)
```
Alur data: `Fragment/Activity -> ViewModel -> Repository -> DAO -> Room (SQLite)`,
lalu Flow mengirim perubahan kembali ke tampilan.

## Hasil uji
Status: Lulus / Gagal / Belum diuji

| ID | Pengujian | Hasil aktual | Status | Bukti | Perbaikan |
|---|---|---|---|---|---|
| U01 | Aplikasi tanpa catatan | Jumlah 0, kondisi kosong dan tombol tambah tampil | Lulus | SS06, SS07 | - |
| U02 | Formulir kosong/tidak valid | Pesan galat tampil, isian tidak hilang | Lulus | SS08, SS09 | - |
| U03 | Tambah catatan valid | Catatan tersimpan dan muncul di daftar | Lulus | SS11, SS12 | - |
| U04 | Tambah lima catatan | Lima catatan dengan lima kategori; jumlah sesuai database | Lulus | SS13-SS15 | - |
| U05 | Pilih item daftar | Rincian ID 3 sesuai item yang dipilih | Lulus | SS16 | - |
| U06 | Ubah catatan | Judul berubah; ID 1 dan waktu dibuat tetap; jumlah tetap 5 | Lulus | SS17-SS19, SS23 | - |
| U07 | Batal hapus | Setelah Batal, catatan tetap ada | Lulus | SS20, SS21 | - |
| U08 | Konfirmasi hapus | ID 7 hilang dari daftar dan database; sisa 4 | Lulus | SS22, SS23 | - |
| U09 | Ganti urutan | Urutan terlama diterapkan | Lulus | SS24, SS25 | - |
| U10 | Force stop lalu buka ulang | Data dan preferensi bertahan setelah force stop | Lulus | SS26, SS27 | - |
| U11 | Rotasi saat mengisi/menyunting | Isian mode Tambah dan Ubah bertahan saat rotasi | Lulus | SS28, SS29, SS29b | - |
| U12 | Navigasi dan Back | Back: Rincian, Daftar, Beranda sesuai urutan | Lulus | SS30-SS32 | - |
| U13 | Layar sempit, landscape, font besar, keyboard | Landscape, font besar, keyboard, lebar 320dp dapat digunakan | Lulus | SS33-SS36 | - |
| U14 | Mode pesawat dan simpan berulang | Mode pesawat: simpan berulang hanya menambah satu record | Lulus | SS37, SS38 | - |
| U15 | ID tidak ditemukan | Pesan tidak ditemukan; tidak crash; jumlah tetap 5 | Lulus | SS39-SS41 | - |

### Temuan dan perbaikan
- Menu navigasi bawah berwarna ungu bawaan Material 3. Diperbaiki dengan atribut `colorSurfaceContainer` di `themes.xml`.
- Sync gagal karena Gradle JVM 25. Diperbaiki dengan memakai JDK yang kompatibel.
- Kotlin compile daemon berhenti. Diatasi dengan `kotlin.compiler.execution.strategy=in-process`.

## Keterbatasan
- Data hanya tersimpan di satu perangkat; tidak ada sinkronisasi atau cadangan.
- Menghapus data aplikasi atau uninstall akan menghapus catatan.
- Belum ada pencarian, filter kategori, dan lampiran foto.
- Hanya tema terang dan bahasa Indonesia.
- Keluar dari formulir lewat Back tidak meminta konfirmasi; isian yang belum disimpan hilang.
