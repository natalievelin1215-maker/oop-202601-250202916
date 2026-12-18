# Laporan Singkat Minggu 11: Persistensi Data: DAO dan JDBC

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-11, saya mengimplementasikan pola *Data Access Object (DAO)* berbasis JDBC pada `JdbcAsetDAO` dan `JdbcPeminjamanDAO` agar akses database PostgreSQL terpisah dari logika bisnis domain, sekaligus menambahkan unit test kontrak DAO (`DaoUnitTest`) tanpa merusak tes minggu-minggu sebelumnya.

2. **Desain**:
   - **`JdbcAsetDAO`**: Mengimplementasikan `AsetDAO` (`simpan`, `cariByKode`, `semua`, `perbarui`, `hapus`) dengan `PreparedStatement` berparameter `?`, blok `try-with-resources` untuk menutup `Connection`, `PreparedStatement`, dan `ResultSet`, serta membungkus seluruh `SQLException` ke dalam `DataAksesException`. Pemetaan baris hasil query (`petakanBaris`) menggunakan `AsetFactory.buat(...)` lalu memulihkan `status` dan `kondisi` dari kolom tabel `aset`.
   - **`JdbcPeminjamanDAO`**: Mengimplementasikan `PeminjamanDAO` (`simpan`, `cariById`, `perbaruiStatus`). Pada `cariById`, query memakai `JOIN peminjam` untuk mengambil `peminjam_id` dan `nama` dalam satu kueri, menutup koneksi database tersebut lebih dahulu, kemudian memuat objek `Aset` melalui `AsetDAO.cariByKode(...)` dan menyetel status tersimpan memakai `setStatusDariPenyimpanan(...)`.
   - **Tes Unit DAO (`DaoUnitTest`)**: Menggunakan dynamic proxy (`java.lang.reflect.Proxy`) untuk memverifikasi secara offline bahwa `SQLException` dibungkus menjadi `DataAksesException`, resource tertutup meski terjadi error, serta baris `ResultSet` dipetakan lewat `AsetFactory` dengan status dan kondisi dipulihkan.

3. **Hasil**:
   Menjalankan `.\scripts\uji.ps1` untuk grup `week1` hingga `week11` menghasilkan `BUILD SUCCESS`:
   - `DaoUnitTest`: 3 tes dijalankan, 0 gagal, 0 error, 0 dilewati.
   - `Minggu01Test` sampai `Minggu10PatternTest` + tes `mahasiswa/` lainnya: 71 tes dijalankan, 0 gagal, 0 error, 0 dilewati.
   - `Minggu11DaoTest`: 10 tes dilewati secara lokal (`Skipped: 10`) karena variabel lingkungan `DB_URL` belum diatur dan Docker tidak terpasang di mesin lokal; pengujian integrasi PostgreSQL akan berjalan otomatis di GitHub Actions CI.
   *(Tautan commit: akan ditambahkan setelah proses commit & push dilakukan.)*

4. **Keputusan dan asumsi**:
   Dicatat pada `docs/asumsi.md` entri **A-09**: mempertahankan strategi *Single Table Inheritance* pada tabel `aset` sesuai `sql/schema.sql`, serta memakai `JOIN peminjam` pada `JdbcPeminjamanDAO.cariById` dengan penutupan koneksi sebelum memanggil `AsetDAO.cariByKode`.

5. **Kendala dan solusi**:
   - **Kendala 1 (Ketidaksediaan Docker lokal)**: Docker tidak tersedia di lingkungan lokal sehingga `Minggu11DaoTest` dilewati. **Solusi**: membuat `DaoUnitTest` dengan `Proxy` pada `Connection`, `PreparedStatement`, dan `ResultSet` untuk menguji pembungkusan `SQLException`, penutupan resource `try-with-resources`, dan pemetaan `AsetFactory` secara lokal.
   - **Kendala 2 (Pemulihan status & kondisi `Aset`)**: `AsetFactory.buat(...)` selalu menginisialisasi aset baru dengan status `TERSEDIA` dan kondisi `BAIK`. **Solusi**: memanggil `aset.setStatus(status)` dan `aset.setKondisi(kondisi)` setelah instansiasi dari `AsetFactory` di dalam `petakanBaris`.
   - **Kendala 3 (Koneksi ganda saat `JOIN` + `AsetDAO`)**: Memanggil `asetDao.cariByKode(...)` selagi `ResultSet` di `JdbcPeminjamanDAO.cariById` masih terbuka berpotensi menahan dua koneksi bersamaan. **Solusi**: menyimpan nilai kolom ke variabel lokal, membiarkan blok `try-with-resources` menutup koneksi pertama, lalu memanggil `asetDao.cariByKode(asetKode)`.

6. **Refleksi**:
   Bila mengulang dari awal, saya akan menyiapkan skrip verifikasi skema kolom dan tipe SQL (`Timestamp` vs `LocalDateTime`, `Types.INTEGER` vs `Types.VARCHAR` untuk parameter null) lebih awal bersama tes kontrak sebelum menulis seluruh metode CRUD.
