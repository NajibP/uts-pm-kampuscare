# Panduan Langkah demi Langkah + Daftar Screenshot

Simpan semua screenshot di satu folder dengan nama sesuai kode (SS01.png, dst.).
Setiap ada ERROR, screenshot dulu (ERR01.png, ...) dan setelah berhasil screenshot lagi.

## A. Pasang proyek
1. Tutup Android Studio.
2. Di `C:\Users\USER\AndroidStudioProjects`, ganti nama folder `KampusCare` menjadi `KampusCare_lama` (cadangan).
3. Klik kanan `KampusCare.zip` > Extract All > tujuan `C:\Users\USER\AndroidStudioProjects`.
   Hasil benar: `C:\Users\USER\AndroidStudioProjects\KampusCare\settings.gradle.kts`.
4. Android Studio > Open > pilih folder `KampusCare` > Trust Project.
5. Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK: pilih versi 17 atau 21.
6. Tunggu Gradle Sync (internet aktif). Jika diminta memasang SDK 35, klik Install.
   Jika ditawari upgrade AGP, lewati.
7. Ganti identitas di `app/src/main/res/values/strings.xml` (dev_name, dev_nim, dev_class) dan di README.md.

- SS01 Struktur proyek (tampilan Project/Android) setelah sync
- SS02 Gradle Sync sukses

## B. Build dan jalankan
8. Build > Make Project (atau Terminal: `.\gradlew.bat assembleDebug`).
9. Terminal: `.\gradlew.bat testDebugUnitTest`
10. Pilih emulator > Run.

- SS03 BUILD SUCCESSFUL assembleDebug
- SS04 Unit test sukses
- SS05 File app-debug.apk di app\build\outputs\apk\debug

## C. Pengujian (urutan ini penting)
| Langkah | Tindakan | Screenshot |
|---|---|---|
| U01 | Buka pertama kali: Beranda jumlah 0, lalu tab Daftar | SS06 Beranda kosong, SS07 Daftar kosong |
| U02 | Tekan Tambah Catatan > Simpan tanpa isi. Lalu judul `abc`, deskripsi pendek | SS08 form kosong ditolak, SS09 input terlalu pendek, SS10 Beranda tetap 0 |
| U03 | Isi data valid, Simpan | SS11 form terisi, SS12 pesan berhasil + item muncul |
| U04 | Tambah sampai 5 catatan, minimal 3 kategori, lewat formulir | SS13 daftar 5 item, SS14 Beranda jumlah 5, SS15 Database Inspector |
| U05 | Tekan satu item | SS16 Rincian (ID terlihat) |
| U06 | Ubah judul catatan itu, Simpan | SS17 form Ubah, SS18 rincian sesudah (ID & waktu sama), SS19 jumlah tetap 5 |
| U07 | Hapus > Batal | SS20 dialog, SS21 data masih ada |
| U08 | Hapus > Hapus | SS22 pesan terhapus + daftar 4, SS23 Database Inspector |
| U09 | Pengaturan > Terlama dahulu > cek Daftar | SS24 Pengaturan (nama, NIM, kelas), SS25 daftar terlama |
| U10 | Force stop (Settings HP > Apps > KampusCare > Force stop), buka dari ikon. JANGAN Run ulang/uninstall | SS26 tombol Force stop, SS27 data & urutan tetap |
| U11 | Isi form (jangan simpan), putar layar. Ulangi pada mode Ubah | SS28 sebelum, SS29 sesudah rotasi |
| U12 | Beranda > Daftar > Rincian > Ubah, tekan Back berkali-kali | SS30-SS32 tiap layar saat kembali |
| U13 | Font terbesar, landscape, keyboard terbuka, layar kecil | SS33 landscape, SS34 font besar, SS35 keyboard terbuka, SS36 layar kecil |
| U14 | Mode pesawat aktif, tambah catatan, ketuk Simpan cepat berkali-kali | SS37 ikon pesawat, SS38 hanya satu record baru |
| U15 | Pengaturan > Uji ID tidak ditemukan (debug), coba Rincian dan Formulir | SS39, SS40 pesan aman, SS41 jumlah tidak berubah |
| Lifecycle | Logcat, filter `tag:KampusCareLifecycle`, putar layar | SS42 log lifecycle |
| Skema Room | Buka app\schemas\...\1.json | SS43 |

Database Inspector: View > Tool Windows > App Inspection > Database Inspector > kampuscare.db > notes.

Untuk pertanyaan analitis nomor 6: catat satu masalah tampilan yang benar-benar kamu temukan
(biasanya saat U13), screenshot SEBELUM, perbaiki, screenshot SESUDAH.

## D. Unggah ke GitHub (setelah build sukses, agar app/schemas ikut)
Buat repository kosong di GitHub, lalu di Terminal Android Studio:
```
git init
git add .
git commit -m "UTS KampusCare"
git branch -M main
git remote add origin https://github.com/USERNAME/KampusCare.git
git push -u origin main
```
- SS44 halaman repository di GitHub

## E. Yang dikumpulkan
1. Tautan repository.
2. Laporan PDF (dibuat di Word dari screenshot, lalu Save As PDF).
Deadline 30 November 2026 pukul 23.00 WITA (= 22.00 WIB).
