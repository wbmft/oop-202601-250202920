# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Saya mengubah tiga exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`) agar konstruktornya menerima data dan pesan kesalahannya jelas, tidak lagi berisi "TODO". Saya mengisi `Peminjaman.ubahStatus` agar hanya menerima perpindahan status yang sah menurut `docs/aturan-bisnis.md`, dan mengisi `JadwalPeminjaman.ajukan` yang memeriksa bentrok dan kuota laptop sebelum menambahkan peminjaman. Saya juga menulis tes sendiri di folder `mahasiswa/` untuk keputusan yang saya ambil.

## Keputusan desain

- **Pesan exception memuat data konkret.** `PeminjamanBentrokException` menyebut kode aset, `KuotaHabisException` menyebut id peminjam dan angka kuota, dan `StatusTidakSahException` menyebut status asal dan tujuan. Dengan begitu pemanggil dan pengguna API tahu persis apa yang salah.
- **Perpindahan status memakai `Map<StatusPeminjaman, Set<StatusPeminjaman>>`.** Semua aturan perpindahan terkumpul di satu tempat dan mudah dibandingkan dengan diagram di aturan bisnis. Status akhir (DITOLAK, DIBATALKAN, DIKEMBALIKAN) dipetakan ke himpunan kosong.
- **`ubahStatus` memeriksa dulu sebelum mengubah.** Jika perpindahan tidak sah, exception dilempar dan status tetap seperti semula, sehingga objek tidak pernah berada dalam keadaan setengah berubah.
- **`ajukan` memeriksa dulu sebelum menambahkan.** Urutannya bentrok, lalu kuota, lalu `add`. Jika ada exception, daftar jadwal tidak berubah.
- **Aturan ambigu** (selengkapnya di `docs/asumsi.md`):
  - A-01: batas waktu bentrok. Peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama tidak bentrok, karena rentang dianggap setengah terbuka (mulai termasuk, selesai tidak).
  - A-07: DITOLAK dan DIBATALKAN tidak menempati jadwal. DIAJUKAN menempati jadwal tetapi tidak dihitung dalam kuota laptop. Kuota hanya menghitung DISETUJUI dan DIPINJAM.

## Kendala

- `ajukan` memanggil `bentrok()`, sedangkan `bentrok()` dan metode minggu 7 lainnya di `JadwalPeminjaman` ternyata belum terisi. Tes minggu 9 juga memakai `semuaUrutMulai`. Saya mengisi metode minggu 7 itu lebih dulu, baru mengerjakan `ajukan`. [sesuaikan bila di repo Anda minggu 7 sudah selesai]
- Tes bawaan menguji kuota dengan memanggil `tambah` langsung (yang tidak memeriksa apa pun), lalu `ajukan` laptop berikutnya. Saya perlu memastikan `ajukan` menghitung kuota dari status DISETUJUI dan DIPINJAM saja, bukan dari semua peminjaman milik peminjam itu.
- Saya sempat ragu apakah peminjaman DIAJUKAN harus menempati jadwal. Jika tidak, dua pengajuan pada slot yang sama sama-sama lolos. Karena itu saya memutuskan DIAJUKAN tetap menempati jadwal, dan keputusan ini saya buktikan dengan tes `diajukanMenempatiJadwal`. [tambahkan kendala nyata lain yang Anda alami, misalnya error saat menjalankan tes]

## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: draf `PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`, `Peminjaman.ubahStatus`, `JadwalPeminjaman.ajukan` (beserta metode minggu 7 di file yang sama), entri A-01 dan A-07 di `docs/asumsi.md`, serta tes `BatasWaktuMinggu09Test`.
- Prompt utama:
  1. "Apakah saya perlu membuat file BatasWaktuMinggu09Test.java?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: [isi sendiri. Contoh: apakah Anda mengubah pesan exception, mengganti rumus batas waktu, atau menolak keputusan A-07, lalu alasannya. Jika memang tidak ada yang diubah, tulis itu secara jujur.]
- Satu hal yang saya pahami lebih baik sekarang: [isi dengan kata-kata Anda. Gagasan yang bisa dipakai: memeriksa dulu sebelum mengubah state membuat objek tetap konsisten saat terjadi kegagalan.]