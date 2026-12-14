# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: (isi)
- Alasan: (isi)
- Dampak ke kode: (isi)
- Tes yang membuktikan: (isi)

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-02: rumus denda progresif (minggu 5)
- Pertanyaan: Bagaimana denda dihitung agar makin berat bila makin lama terlambat, tetapi tetap memenuhi syarat
  minimal (0 hari = 0, tidak pernah lebih murah dari DendaFlat, tidak pernah turun, hari ke-30 lebih mahal dari flat)?
- Keputusan: 7 hari pertama dihitung sama dengan flat. Setiap hari setelah hari ke-7 dikenai tarif dua kali lipat.
  Rumus: `progresif(h) = flat(h) + flat(max(0, h - 7))`, dengan `flat(h) = aset.hitungDenda(h)`.
- Alasan: Keterlambatan singkat wajar diberi keringanan, sedangkan keterlambatan panjang perlu dibuat lebih mahal
  agar peminjam terdorong mengembalikan tepat waktu. Rumus ini mudah dijelaskan dan mudah dibuktikan memenuhi syarat:
  suku `flat(h)` sudah menjamin hasil tidak pernah lebih murah dari flat, dan kedua suku tidak pernah turun saat `h` naik.
  Multiplier jenis aset (Ruang 1x, Laptop 2x, AlatLab 4x) dan tarif varian ikut terhitung otomatis
  karena rumus memakai `aset.hitungDenda`.
- Dampak ke kode: `DendaProgresif.hitung`. Konstanta `HARI_RINGAN = 7`. Hari negatif ditolak
  (`IllegalArgumentException`) oleh `Aset.hitungDenda` di dalam perhitungan `flat`.
- Contoh (varian saya, tarif dasar Rp5.000/hari): Ruang 10 hari: flat Rp50.000, progresif Rp65.000.
  Laptop 10 hari: flat Rp100.000, progresif Rp130.000. Ruang 30 hari: flat Rp150.000, progresif Rp265.000.
- Tes yang membuktikan: `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal` (tes dosen, syarat minimal).
  Tes buatan sendiri di folder `mahasiswa/` belum ditulis.

## A-03: perhitungan dasar denda dipindah ke metode terlindung (minggu 5)
- Pertanyaan: `Aset.hitungDenda` harus abstrak, tetapi `Ruang`, `Laptop`, dan `AlatLab` sebelumnya memanggil
  `super.hitungDenda(...)`. Bagaimana agar kode tetap dipakai ulang?
- Keputusan: Perhitungan dasar (hari x tarif varian, termasuk penolakan hari negatif) dipindah ke
  `protected final long dendaDasar(int)` di `Aset`. Tiap subclass memanggilnya lalu mengalikan dengan multiplier jenisnya.
- Alasan: Method abstrak tidak punya isi, sehingga `super.hitungDenda(...)` tidak bisa dikompilasi. Dengan
  `dendaDasar`, logika dasar tetap ada di satu tempat (tidak ditulis ulang tiga kali) dan hasil hitungan sama persis dengan minggu 4.
- Dampak ke kode: `Aset.dendaDasar`, `Ruang.hitungDenda`, `Laptop.hitungDenda`, `AlatLab.hitungDenda`.
- Tes yang membuktikan: `Minggu04PolimorfismeTest` (hasil denda tidak berubah) dan
  `Minggu05AbstraksiTest.dendaFlatSamaDenganHitungDendaAset`.

## A-04: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Rentang waktu diperlakukan setengah terbuka [mulai, selesai): waktu mulai ikut, waktu selesai tidak.
- Alasan: Aset yang dikembalikan pukul 11:00 sudah bebas pukul 11:00, jadi peminjam berikutnya boleh langsung mulai. Jadwal berurutan tanpa jeda bisa dipakai penuh.
- Dampak ke kode: JadwalPeminjaman.bentrok memakai kondisi baru.mulai < lama.selesai DAN lama.mulai < baru.selesai (perbandingan ketat, isBefore).
- Tes yang membuktikan: BatasBentrokTest (selesaiSamaDenganMulai, mulaiSamaDenganSelesaiPeminjamanLama, mulaiSamaTetapBentrok, selesaiSamaTetapBentrok, rentangPersisSamaBentrok).

## A-05: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Rentang dianggap setengah terbuka: mulai termasuk, selesai tidak termasuk.
- Alasan: Peminjam kedua baru memakai aset tepat saat peminjam pertama selesai, jadi tidak ada waktu yang dipakai bersamaan. Ini juga memungkinkan peminjaman beruntun tanpa jeda.
- Dampak ke kode: JadwalPeminjaman.bentrok memakai isBefore (bukan isBefore atau isEqual).
- Tes yang membuktikan: BatasWaktuMinggu09Test.selesaiSamaDenganMulaiTidakBentrok

## A-06: status yang menempati jadwal dan dihitung kuota
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: DITOLAK dan DIBATALKAN tidak menempati jadwal. DIAJUKAN menempati jadwal tetapi tidak dihitung dalam kuota laptop. Kuota hanya menghitung DISETUJUI dan DIPINJAM.
- Alasan: Peminjaman yang ditolak atau dibatalkan tidak akan terjadi, jadi aset harus bebas untuk orang lain. DIAJUKAN tetap menempati jadwal agar dua pengajuan pada slot yang sama tidak lolos bersamaan. Kuota mengikuti aturan pasti no. 5 yang hanya menyebut DISETUJUI atau DIPINJAM.
- Dampak ke kode: JadwalPeminjaman.menempatiJadwal dan JadwalPeminjaman.laptopAktif.
- Tes yang membuktikan: BatasWaktuMinggu09Test (tesDitolak..., tesDibatalkan..., tesDiajukan...)

## A-07: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok.
- Alasan: Peminjaman pertama sudah berakhir tepat saat yang kedua mulai.
- Dampak ke kode: JadwalPeminjaman.bentrok
- Tes yang membuktikan: BatasBentrokTest.selesaiSamaDenganMulai

## A-08: pemetaan hierarki aset ke satu tabel
- Pertanyaan: Bagaimana menyimpan Ruang, Laptop, dan AlatLab (subclass dari Aset) di database?
- Keputusan: Satu tabel `aset` dengan kolom `jenis` sebagai pembeda. Kolom khusus tiap jenis (kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko) dibiarkan NULL untuk jenis lain. Skema dari dosen tidak diubah.
- Alasan: Skema sudah tersedia dan query paling sederhana (tanpa join antar tabel jenis). Kekurangannya ada kolom NULL, tetapi jumlah jenis hanya tiga sehingga masih masuk akal.
- Dampak ke kode: JdbcAsetDAO.simpan mengisi kolom sesuai tipe objek (instanceof), JdbcAsetDAO.petakan memakai AsetFactory.buat berdasarkan kolom jenis.
- Tes yang membuktikan: Minggu11DaoTest (simpanLaluCariRuang, simpanLaluCariLaptop).