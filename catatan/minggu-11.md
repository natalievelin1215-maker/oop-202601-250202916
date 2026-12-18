# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
Pada minggu ke-11, saya mengimplementasikan lapisan persistensi JDBC pada `JdbcAsetDAO.java` dan `JdbcPeminjamanDAO.java` di modul `core`. Seluruh operasi CRUD menggunakan `PreparedStatement` berparameter, `try-with-resources`, serta membungkus `SQLException` ke dalam `DataAksesException`. Pada `JdbcAsetDAO`, baris hasil query dipetakan kembali menjadi objek `Ruang`, `Laptop`, atau `AlatLab` melalui `AsetFactory.buat(...)`. Saya juga mencatat keputusan desain `A-09` di `docs/asumsi.md`, menambahkan `DaoUnitTest.java` di folder `mahasiswa/`, dan menyusun laporan singkat di `docs/laporan-minggu-11.md`.

## Keputusan desain
- **Pemetaan Hierarki Aset ke Satu Tabel (`A-09` di `docs/asumsi.md`)**:
  Saya tetap menggunakan skema tabel tunggal `aset` (*Single Table Inheritance*) yang sudah ada di `sql/schema.sql`. Kolom `jenis` bertindak sebagai diskriminator untuk memilih pemanggilan `AsetFactory.buat(...)`, sedangkan kolom spesifik jenis lain diisi `NULL` memakai `ps.setNull(..., Types.INTEGER / Types.VARCHAR)`. Setelah objek dibuat oleh `AsetFactory`, nilai `status` dan `kondisi` dari database dipulihkan dengan `setStatus` dan `setKondisi`.
- **Memuat `Peminjam` dan `Aset` di `JdbcPeminjamanDAO.cariById`**:
  Saya memilih menggunakan `JOIN peminjam` di dalam kueri `SELECT` pada `JdbcPeminjamanDAO.cariById` agar data peminjam ikut terbaca dalam satu kali akses ke database. Data kolom disimpan lebih dulu ke variabel lokal sehingga blok `try-with-resources` menutup `Connection` pertama sebelum memanggil `asetDao.cariByKode(asetKode)`. Status peminjaman dipulihkan lewat `setStatusDariPenyimpanan(status)` agar tidak terhalang aturan validasi transisi `ubahStatus`.

## Kendala
Kendala utama adalah ketidaksediaan Docker di lingkungan lokal Windows sehingga `Minggu11DaoTest` (yang mensyaratkan `DB_URL`) otomatis dilewati saat menjalankan `.\scripts\uji.ps1`. Untuk tetap memverifikasi logika kode DAO secara lokal sebelum diuji CI PostgreSQL, saya menulis `DaoUnitTest` menggunakan `java.lang.reflect.Proxy` untuk mengecek penutupan `Connection`/`PreparedStatement`, pembungkusan `SQLException` ke `DataAksesException`, serta pemetaan `ResultSet` ke `AsetFactory`. Selain itu, saya perlu memastikan penutupan `ResultSet`/`Connection` di `cariById` selesai sebelum pemanggilan `asetDao.cariByKode`.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Review penggunaan `PreparedStatement` dan `ps.setNull` di `JdbcAsetDAO`, diskusi pilihan antara `JOIN peminjam` vs query terpisah pada `JdbcPeminjamanDAO.cariById`, serta penyusunan kerangka `Proxy` JDBC pada `DaoUnitTest.java`.
- Prompt utama:
  1. `Saya memutuskan mempertahankan single-table inheritance sesuai sql/schema.sql dan memakai JOIN peminjam di JdbcPeminjamanDAO.cariById (A-09 di docs/asumsi.md). Jelaskan cara aman memanggil AsetFactory.buat dari ResultSet serta menutup ResultSet/Connection lebih dulu sebelum memanggil asetDao.cariByKode.`
  2. `Bantu tinjau implementasi JdbcAsetDAO.isiKolomKhusus dan penanganan PreparedStatement agar nilai null untuk kolom spesifik jenis aset (kapasitas INTEGER vs VARCHAR) aman di PostgreSQL.`
  3. `Karena Docker tidak terpasang di lokal sehingga Minggu11DaoTest di-skip, bagaimana cara menulis unit test di DaoUnitTest memakai java.lang.reflect.Proxy untuk memastikan try-with-resources menutup statement dan SQLException terbungkus menjadi DataAksesException?`
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  1. AI sempat menyarankan menggunakan `ps.setObject(index, null)` tanpa tipe SQL eksplisit untuk kolom khusus yang kosong; saya ubah menjadi `ps.setNull(index, Types.INTEGER)` dan `ps.setNull(index, Types.VARCHAR)` karena driver PostgreSQL JDBC bisa menolak `null` tanpa tipe SQL eksplisit pada `PreparedStatement`.
  2. AI sempat menyarankan memanggil `asetDao.cariByKode(rs.getString("aset_kode"))` langsung di dalam blok `try (ResultSet rs = ...)` milik `JdbcPeminjamanDAO.cariById`; saya ubah agar seluruh kolom dibaca ke variabel lokal terlebih dahulu, koneksi pertama ditutup oleh `try-with-resources`, baru kemudian `asetDao.cariByKode(...)` dipanggil agar tidak menahan dua koneksi sekaligus.
  3. AI sempat menyarankan mengubah `sql/schema.sql` untuk memisah tabel per subclass; saran tersebut saya tolak sesuai keputusan `A-09` karena skema single-table sudah selaras dengan `AsetFactory` dan skrip seed/tes bawaan dosen.
- Satu hal yang saya pahami lebih baik sekarang: Pentingnya `PreparedStatement` untuk mencegah SQL injection, manajemen siklus hidup koneksi JDBC dengan `try-with-resources` (terutama menghindari dua koneksi terbuka bersarang), serta pemisahan tanggung jawab lapisan persistensi DAO dari objek domain.
