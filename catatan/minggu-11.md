# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan

Pada minggu 11, saya mengisi `JdbcAsetDAO` dan `JdbcPeminjamanDAO` agar data aset dan peminjaman tersimpan di PostgreSQL. Semua query memakai `PreparedStatement` dan try-with-resources, dan `SQLException` dibungkus dengan `DataAksesException`. Objek aset dari database dibuat lewat `AsetFactory`.

## Keputusan desain

- Seluruh hierarki aset (Ruang, Laptop, AlatLab) disimpan dalam satu tabel `aset` dengan kolom `jenis`, dan kolom khusus jenis lain diisi NULL. Skema tidak saya ubah. Alasannya ada di `docs/asumsi.md` (A-08).
- Pada `simpan`, kolom yang diisi ditentukan dari tipe objek, sedangkan pada pembacaan atribut dipilih dari kolom `jenis` lalu diteruskan ke `AsetFactory.buat`.
- Pada `JdbcPeminjamanDAO`, data peminjam diambil dengan JOIN, sedangkan aset dimuat lewat `AsetDAO`.

## Kendala

Tes `Minggu11DaoTest` dilewati kalau `DB_URL` belum diatur, sehingga hasilnya hijau padahal tes tidak jalan. Saya mengatasinya dengan mengatur `DB_URL`, `DB_USER`, dan `DB_PASSWORD` di terminal sebelum menjalankan tes. Saya juga perlu memakai `setNull` untuk kolom yang bukan milik jenis aset tersebut.

## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: `JdbcAsetDAO`, `JdbcPeminjamanDAO`, dan entri A-08 di `docs/asumsi.md`.
- Prompt utama:
  1. "kerjakan week 11 bagaimana alur pengerjaannya di week 1-10"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya mencocokkan nama kolom dengan `sql/schema.sql` agar sama dengan database.
- Satu hal yang saya pahami lebih baik sekarang: `PreparedStatement` memisahkan perintah SQL dari data, sehingga input berbahaya hanya tersimpan sebagai teks dan tidak dijalankan.