# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Saya melengkapi `AsetService` (buat, cari, semua, hapus) dan `AsetController` (POST, GET daftar, GET per kode, DELETE) pada modul api. Saya juga mengisi `GlobalExceptionHandler` agar `AsetTidakDitemukanException` menjadi HTTP 404. Controller hanya memanggil service, sedangkan pembuatan objek aset lewat `AsetFactory` dari modul core.

## Keputusan desain
- `AsetRequest` dipetakan ke atribut `AsetFactory.buat` dengan `switch` pada jenis: RUANG memakai kapasitas, LAPTOP memakai spesifikasi dan nomor inventaris, ALAT_LAB memakai laboratorium dan tingkat risiko.
- Kapasitas `null` pada RUANG dicek lebih dulu agar tidak menjadi string "null" atau NullPointerException.
- Pengecekan kode ganda sudah disiapkan di service dengan `AsetSudahAdaException`, supaya minggu 13 tinggal memetakannya ke 409.
- Controller tidak berisi logika bisnis. Service melempar exception, lalu `GlobalExceptionHandler` mengubahnya menjadi respons HTTP.

## Kendala
- 

## Penggunaan AI
- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: `AsetService`, `AsetController`, dan `GlobalExceptionHandler`.
- Prompt utama:
  1. "kerjakan week 12"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada yang saya ubah
- Satu hal yang saya pahami lebih baik sekarang: alur controller, service, repository, atau kenapa exception diubah jadi 404 di satu tempat.