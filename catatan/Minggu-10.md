# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan

Pada minggu 10, saya melengkapi `AsetFactory.buat` dengan pola Factory dan `LayananDenda` dengan pola Strategy. `AsetFactory` membuat `Ruang`, `Laptop`, atau `AlatLab` dari jenisnya, sedangkan `LayananDenda` menghitung denda memakai `AturanDenda` yang diberikan lewat konstruktor. Saya juga menulis tes sendiri di folder `mahasiswa/`: `AsetFactoryTest` (6 tes), `LayananDendaTest` (4 tes), dan `BatasBentrokTest`.

## Keputusan desain

- `AsetFactory` memakai `switch` atas `JenisAset`. Setiap jenis memeriksa jumlah atributnya dulu. Kapasitas yang bukan angka dan tingkat risiko yang tidak dikenal diubah menjadi `IllegalArgumentException` dengan pesan yang jelas.
- Constructor `Ruang`, `Laptop`, dan `AlatLab` sudah memvalidasi isinya, jadi factory tidak mengulang validasi itu.
- `LayananDenda` menyimpan `AturanDenda` dalam field `final` dan menolak nilai null. Kelas ini tidak membuat `DendaFlat` atau `DendaProgresif` sendiri. Dengan begitu aturan denda bisa diganti tanpa mengubah `LayananDenda`.
- Batas waktu bentrok: peminjaman yang selesai tepat saat peminjaman lain mulai saya anggap tidak bentrok. Alasannya ada di `docs/asumsi.md` (A-01) dan dibuktikan oleh `BatasBentrokTest`.

## Kendala

- Tes buatan sendiri tidak ikut berjalan saat saya menjalankan `uji.ps1`. Penyebabnya, skrip hanya menjalankan tes yang punya anotasi `@Tag`. Saya mengatasinya dengan menambahkan `@Tag("week10")` pada kelas tes.
- Tes minggu 10 memakai `DendaFlat` dan `DendaProgresif` dari minggu 5, jadi tes gagal selama kedua kelas itu masih berisi `TODO`. Saya melengkapinya terlebih dahulu, baru menjalankan tes lagi.
- Saya perlu memahami urutan atribut di `AsetFactory.buat`. Saya mengatasinya dengan membaca komentar dosen dan tes `Minggu10PatternTest`.

## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: draf `AsetFactory`, `LayananDenda`, `AsetFactoryTest`, `LayananDendaTest`, `BatasBentrokTest`, dan draf catatan ini.
- Prompt utama:
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya mempertahankan komentar dan Javadoc dosen. Saya juga memeriksa keputusan batas bentrok di `docs/asumsi.md` agar sama dengan kode `JadwalPeminjaman.bentrok` milik saya. [Ubah sesuai yang benar-benar kamu ubah atau tolak.]
- Satu hal yang saya pahami lebih baik sekarang: Dengan Strategy, `LayananDenda` hanya bergantung pada interface `AturanDenda`, bukan pada kelas konkretnya, sehingga aturan denda bisa diganti tanpa mengubah `LayananDenda`. Dengan Factory, kode lain cukup memanggil `AsetFactory.buat` dan tidak perlu tahu cara membuat tiap jenis aset.