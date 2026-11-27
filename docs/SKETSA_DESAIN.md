# Sketsa Lima Layar

```
1. BERANDA                 2. DAFTAR                  3. RINCIAN
+--------------------+     +--------------------+     +--------------------+
| Beranda            |     | Daftar Catatan     |     | <- Rincian Catatan |
| KampusCare         |     | [Penerangan]       |     | Judul              |
| penjelasan singkat |     | Judul              |     | Tersimpan di       |
| [   5 catatan    ] |     | Lokasi             |     |   perangkat        |
| [+ Tambah Catatan] |     | Dibuat             |     | Kategori, Lokasi   |
| [ Lihat Daftar   ] |     | ...   [+ Tambah]   |     | Deskripsi, Waktu   |
|                    |     |                    |     | [     Ubah       ] |
|                    |     |                    |     | [     Hapus      ] |
| Beranda Daftar Atur|     | Beranda Daftar Atur|     | Beranda Daftar Atur|
+--------------------+     +--------------------+     +--------------------+

4. FORMULIR                5. PENGATURAN
+--------------------+     +--------------------+
| <- Tambah Catatan  |     | Pengaturan         |
| Judul *            |     | Urutan daftar      |
| Kategori * [v]     |     | (o) Terbaru dahulu |
| Lokasi *           |     | ( ) Terlama dahulu |
| Deskripsi *        |     | Identitas          |
|                    |     | Nama / NIM / Kelas |
| [Simpan ke         |     |                    |
|  Perangkat]        |     | Beranda Daftar Atur|
+--------------------+     +--------------------+
```

## Tiga keputusan desain
1. Tombol Tambah Catatan ada di Beranda dan sebagai tombol mengambang di kanan bawah Daftar,
   karena mudah dijangkau ibu jari dan merupakan aksi utama.
2. Label "Simpan ke Perangkat" memberi tahu pengguna bahwa data disimpan lokal, bukan dikirim ke server.
3. Tombol Hapus dibedakan dari Ubah dengan gaya garis tepi, warna merah, teks yang jelas, dan
   dialog konfirmasi, sehingga tidak hanya bergantung pada warna.
