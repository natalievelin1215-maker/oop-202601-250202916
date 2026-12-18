# Catatan Minggu 14: Integrasi Individu

## Yang saya kerjakan
Pada minggu ke-14, saya mengintegrasikan seluruh modul sistem Aset-Pinjam:
- Mengimplementasikan `JdbcAsetRepository` dan `JdbcPeminjamanRepository` di modul `api` dengan membungkus `JdbcAsetDAO` dan `JdbcPeminjamanDAO` dari modul `core`, menggantikan repository in-memory untuk mode produksi/Docker.
- Menambahkan alur penuh endpoint REST peminjaman (`PeminjamanController`, `PeminjamanService`, `PeminjamanRequest`, `PengembalianRequest`, `PeminjamanResponse`, `PeminjamanTidakDitemukanException`) mencakup `ajukan`, `setujui`, `tolak`, `batalkan`, `pinjam`, dan `kembalikan` dengan `JadwalPeminjaman` dan `LayananDenda` (`DendaFlat` / `DendaProgresif`), serta melengkapi `GlobalExceptionHandler`.
- Menambahkan `Dockerfile` multi-stage dan memperluas `docker-compose.yml` (dengan `healthcheck` pada `db` dan service `api`).
- Memperbarui diagram UML akhir (`docs/uml/class.md`, `class.puml`, `sequence.md`, `sequence.puml`), melengkapi seluruh 7 aturan ambigu (`A-01`–`A-07`) dan `A-12` di `docs/asumsi.md`, menambahkan `AturanAmbiguLengkapTest.java` dan `PeminjamanApiTest.java`, serta menyusun `docs/laporan-minggu-14.md`.

## Keputusan desain
- **Penggantian Repository In-Memory dengan JDBC (`A-12` di `docs/asumsi.md`)**:
  `JdbcAsetRepository` dan `JdbcPeminjamanRepository` ditandai `@Primary` dan `@ConditionalOnProperty(name = "asetpinjam.penyimpanan", havingValue = "jdbc", matchIfMissing = true)`, sehingga aktif secara otomatis saat dijalankan via `docker compose up` atau `spring-boot:run`. Pada saat yang sama, `api/src/test/resources/application.properties` menyetel `asetpinjam.penyimpanan=memory` agar tes terbuka minggu 12–13 tetap berjalan terisolasi tanpa tercampur data antar test class.
- **Pemisahan Validasi Saat `ajukan` vs `pinjam`**:
  Pada `PeminjamanService.ajukan`, sistem hanya menolak jika status aset `RUSAK` atau kondisinya `RUSAK_BERAT`, sehingga peminjam tetap dapat menjadwalkan peminjaman slot berikutnya ketika aset sedang berstatus `DIPINJAM` oleh transaksi lain yang tidak bentrok. Pengecekan lengkap `aset.bisaDipinjam()` (`TERSEDIA` dan bukan `RUSAK_BERAT`) dilakukan saat serah terima fisik (`pinjam`), selaras dengan keputusan `A-05`.
- **Pembulatan Keterlambatan (`A-02`) dan Penanggung Kerusakan (`A-04`)**:
  `PeminjamanService.hitungHariTerlambat` membulatkan menit keterlambatan ke atas per 1.440 menit (`(menit + 1439) / 1440`), sedangkan `kembalikan` mengizinkan pencatatan `kondisiKembali` dan mengubah status aset menjadi `RUSAK` apabila kembali dalam kondisi `RUSAK_BERAT`.

## Kendala
Kendala paling menonjol ditemukan saat menjalankan `PeminjamanApiTest.serahTerimaDitolakBilaAsetRusakBeratSebelumPinjamA05`: pengajuan `PJ-B` untuk slot jam 10:00–12:00 gagal dengan HTTP 400 ketika `PJ-A` sedang berstatus `DIPINJAM` pada slot jam 08:00–09:00 karena `ajukan` awalnya memeriksa `!aset.bisaDipinjam()`. Bug ini diselesaikan dengan membedakan pengecekan rusak di `ajukan` dan kesiapan fisik `bisaDipinjam()` di `pinjam`. Selain itu, Docker tidak terpasang di lingkungan lokal Windows sehingga build image/compose diverifikasi dari konfigurasi serta tes unit offline pada `JdbcAsetRepository`, `DaoUnitTest`, dan `PeminjamanApiTest`.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Diskusi strategi pengaktifan `JdbcAsetRepository` tanpa merusak tes minggu 12–13, review alur `PeminjamanService` (terutama saat `kembalikan` dan integrasi `JadwalPeminjaman`), serta peninjauan `Dockerfile` multi-stage dan `docker-compose.yml`.
- Prompt utama:
  1. `Saya sudah menjawab A-02 sampai A-06 di docs/asumsi.md dan menulis tesnya di AturanAmbiguLengkapTest serta PeminjamanApiTest. Ketika test serahTerimaDitolakBilaAsetRusakBeratSebelumPinjamA05 gagal 400 di ajukan saat aset berstatus DIPINJAM di slot lain, apa akar masalahnya antara ajukan dan pinjam?`
  2. `Bagaimana cara mengganti InMemoryAsetRepository dengan JdbcAsetRepository memakai JdbcAsetDAO di produksi/Docker tanpa membuat Minggu13LanjutanApiTest gagal karena sisa data PostgreSQL saat CI menjalankan seluruh suite tes?`
  3. `Tinjau Dockerfile multi-stage dan docker-compose.yml saya agar service api menunggu database PostgreSQL healthy dan berjalan dari nol hanya dengan docker compose up.`
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  1. AI awalnya menyarankan menghapus `@Repository` dari `InMemoryAsetRepository` atau membuang kelasnya; saran itu saya tolak karena `InMemoryAsetRepository` adalah berkas yang disediakan dosen dan masih dibutuhkan oleh profil test (`asetpinjam.penyimpanan=memory`) agar `Minggu12AsetApiTest` dan `Minggu13LanjutanApiTest` tetap terisolasi.
  2. AI sempat menyarankan `POSTGRES_PASSWORD: ${DB_PASSWORD:?...}` tetap dipertahankan wajib di `docker-compose.yml`; saya ubah menjadi `${DB_PASSWORD:-asetpinjam}` agar perintah `docker compose up` benar-benar dapat berjalan dari nol tanpa gagal bila pengguna belum membuat `.env` terlebih dahulu.
  3. Pada `PeminjamanService.kembalikan`, AI awalnya langsung memanggil `p.ubahStatus(DIKEMBALIKAN)` meski `hariTerlambat > 0`; saya ubah agar bila terlambat dan statusnya `DIPINJAM`, status ditransisikan dulu `DIPINJAM -> TERLAMBAT -> DIKEMBALIKAN` supaya sesuai aturan mesin status di `docs/aturan-bisnis.md`.
- Satu hal yang saya pahami lebih baik sekarang: Cara menyambungkan arsitektur bersih antar modul (domain core, DAO JDBC, dan REST API Spring Boot) serta pentingnya membedakan aturan validasi reservasi waktu (`ajukan`) dengan validasi kondisi fisik saat serah terima (`pinjam`).
