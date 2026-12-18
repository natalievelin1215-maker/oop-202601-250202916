# Laporan Singkat Minggu 14: Integrasi Individu

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-14, saya mengintegrasikan seluruh lapisan sistem Aset-Pinjam dari REST API (`api`) hingga database PostgreSQL (`core` DAO/JDBC), menambahkan endpoint siklus peminjaman lengkap (`ajukan`, `setujui`, `tolak`, `batalkan`, `pinjam`, `kembalikan`), menyusun `Dockerfile` serta memperluas `docker-compose.yml` agar `db` dan `api` berjalan dari nol dengan `docker compose up`, memperbarui diagram UML akhir, menjawab seluruh 7 aturan ambigu di `docs/asumsi.md` (`A-01`–`A-07`) beserta tesnya, dan mencatat status pemenuhan FR-1 sampai FR-7.

2. **Desain**:
   - **Persistensi JDBC di Modul API**:
     - `JdbcAsetRepository` (`@Primary`, `@ConditionalOnProperty(name = "asetpinjam.penyimpanan", havingValue = "jdbc", matchIfMissing = true)`) membungkus `JdbcAsetDAO` menggantikan `InMemoryAsetRepository` secara default saat aplikasi berjalan.
     - `JdbcPeminjamanRepository` membungkus `JdbcPeminjamanDAO`, memastikan baris `peminjam` tersedia (`ON CONFLICT DO NOTHING`), dan memuat seluruh peminjaman lewat `JOIN peminjam`.
     - Pada classpath tes (`api/src/test/resources/application.properties`), properti `asetpinjam.penyimpanan=memory` menjaga isolasi tes terbuka minggu 12–13.
   - **Siklus Peminjaman (`PeminjamanController` -> `PeminjamanService` -> `JadwalPeminjaman` & `LayananDenda`)**:
     - `POST /api/peminjaman` (`ajukan`): memvalidasi aset tidak rusak, mengecek bentrok jadwal dan kuota laptop lewat `JadwalPeminjaman.ajukan`, lalu menyimpan ke repository.
     - `POST /api/peminjaman/{id}/setujui`, `/tolak`, `/batalkan`: memvalidasi perpindahan status lewat `Peminjaman.ubahStatus` dan memperbarui status tersimpan.
     - `POST /api/peminjaman/{id}/pinjam`: memvalidasi `aset.bisaDipinjam()` sebelum serah terima (`A-05`) dan mengubah status aset menjadi `DIPINJAM`.
     - `POST /api/peminjaman/{id}/kembalikan`: menghitung hari terlambat (`A-02` pembulatan ke atas per 24 jam), menghitung denda via `LayananDenda` (`DendaFlat` atau `DendaProgresif`), memperbarui kondisi & status aset (`A-04`), dan mengembalikan status peminjaman ke `DIKEMBALIKAN`.
   - **Status Pemenuhan Fitur (FR-1 sampai FR-7)**:
     - **FR-1** (Kelola aset: tambah, ubah, hapus, cari): terpenuhi untuk tambah (`POST /api/aset`), lihat/cari kode (`GET /api/aset`, `GET /api/aset/{kode}`, `GET /api/aset/halaman`), dan hapus (`DELETE /api/aset/{kode}`); pencarian kata/jenis ada di `KatalogAset` modul `core`, sedangkan endpoint `PUT /api/aset/{kode}` di REST API belum diekspos.
     - **FR-2** (Ajukan peminjaman): terpenuhi penuh lewat `POST /api/peminjaman`.
     - **FR-3** (Validasi pengajuan: bentrok, kuota, batas durasi): bentrok dan kuota laptop terpenuhi penuh lewat `JadwalPeminjaman.ajukan`; batas durasi jam ruang (`Varian.batasDurasiJam`) belum diterapkan di endpoint `ajukan` (hanya tersedia di `Varian`).
     - **FR-4** (Persetujuan sesuai jenis aset): alur persetujuan/penolakan umum terpenuhi lewat `/setujui` dan `/tolak` (otorisasi berbasis peran aktor Petugas/Admin belum memakai autentikasi).
     - **FR-5** (Serah terima dan pengembalian): terpenuhi penuh lewat `/pinjam` dan `/kembalikan` termasuk pembaruan kondisi aset.
     - **FR-6** (Hitung denda Strategy): terpenuhi penuh lewat `LayananDenda` dengan pilihan strategi `FLAT` dan `PROGRESIF`.
     - **FR-7** (Laporan per periode dan per jenis): laporan per jenis terpenuhi lewat `GET /api/laporan/aset-per-jenis`; laporan peminjaman per periode belum dibuat endpoint khususnya.

3. **Hasil**:
   Menjalankan `.\scripts\uji.ps1` untuk grup `week1` hingga `week14`:
   - `asetpinjam-core`: **88 tes dijalankan, 0 gagal, 0 error, 10 dilewati** (`Minggu11DaoTest` dilewati lokal karena `DB_URL` belum diatur dan Docker tidak terpasang di mesin lokal).
   - `asetpinjam-api`: **26 tes dijalankan, 0 gagal, 0 error, 0 dilewati** (termasuk `Minggu12AsetApiTest`, `Minggu13LanjutanApiTest`, `AsetRequestPemetaanTest`, `ValidasiDanGenerikTest`, dan 6 tes integrasi baru di `PeminjamanApiTest`).
   - Status akhir: `BUILD SUCCESS`.
   *(Tautan commit: akan ditambahkan setelah proses commit & push dilakukan.)*

4. **Keputusan dan asumsi**:
   Seluruh 7 aturan ambigu (`A-01` sampai `A-07`) dan keputusan arsitektur (`A-08` sampai `A-12`) telah terdokumentasi di `docs/asumsi.md`, masing-masing dibuktikan oleh unit test di folder `mahasiswa/` pada modul `core` dan `api`.

5. **Kendala dan solusi (minimal 3 butir)**:
   - **Kendala 1 (Bug validasi `ajukan` saat aset sedang dipinjam di slot lain)**: Awalnya `PeminjamanService.ajukan` memanggil `!aset.bisaDipinjam()`, sehingga pengajuan `PJ-B` untuk pukul 10:00–12:00 gagal dengan HTTP 400 ketika aset sedang berstatus `DIPINJAM` oleh `PJ-A` pada pukul 08:00–09:00 (`PeminjamanApiTest.serahTerimaDitolakBilaAsetRusakBeratSebelumPinjamA05`). **Solusi**: membedakan validasi saat pengajuan (`ajukan` hanya menolak jika aset `RUSAK` atau `RUSAK_BERAT`) dengan validasi fisik saat serah terima (`pinjam` wajib memeriksa `aset.bisaDipinjam()`).
   - **Kendala 2 (Konflik isolasi tes terbuka minggu 12–13 jika memakai PostgreSQL bersama)**: `Minggu13LanjutanApiTest.laporanAsetPerJenisMemakaiStream` mengasumsikan jumlah aset bersih di memori meskipun `DB_URL` diatur di CI. **Solusi**: mengatur `asetpinjam.penyimpanan=memory` pada `api/src/test/resources/application.properties` sementara `JdbcAsetRepository` & `JdbcPeminjamanRepository` aktif secara default di produksi/Docker (`matchIfMissing = true`).
   - **Kendala 3 (Ketergantungan FK `peminjam` saat menyimpan peminjaman lewat API & startup dari nol di Docker)**: Menyimpan peminjaman dengan `peminjamId` baru akan melanggar foreign key tabel `peminjam`, dan `docker-compose.yml` awal mewajibkan `.env` manual. **Solusi**: menambahkan `pastikanPeminjamAda` dengan `PreparedStatement` `ON CONFLICT DO NOTHING` di `JdbcPeminjamanRepository`, menambahkan `healthcheck` PostgreSQL + default `${DB_PASSWORD:-asetpinjam}` di `docker-compose.yml`, serta multi-stage `Dockerfile`.

6. **Refleksi**:
   Bila mengulang dari awal, saya akan merancang pemisahan profil konfigurasi repository (`jdbc` vs `memory`) serta menuliskan skenario tes integrasi lintas transaksi (seperti dua peminjaman berurutan pada aset yang sama) lebih awal sebelum mengimplementasikan `PeminjamanService`.
