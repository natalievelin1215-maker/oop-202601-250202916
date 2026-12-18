# Catatan Minggu 15: Ulasan Kode Sejawat dan Dokumentasi

## Yang saya kerjakan
Pada minggu ke-15, saya melengkapi dokumentasi proyek untuk pengguna dan pengembang berikutnya:
- Memperbarui `README.md` dengan panduan menjalankan sistem dari nol menggunakan `docker compose up --build`, panduan menjalankan secara lokal dengan `mvn -pl api spring-boot:run`, tautan Swagger UI & `/v3/api-docs`, serta tabel ringkasan endpoint REST API.
- Menambahkan konfigurasi OpenAPI di `api/src/main/java/id/ac/upb/asetpinjam/api/config/OpenApiConfig.java` serta anotasi `@Tag`, `@Operation`, `@ApiResponse`, dan JavaDoc lengkap pada `AsetController`, `PeminjamanController`, `LaporanController`, `AsetService`, dan `PeminjamanService`.
- Melengkapi JavaDoc pada kelas publik penting di modul `core` (`AsetFactory`, `LayananDenda`, `JadwalPeminjaman`).
- Menambahkan `OpenApiDanDokumentasiTest.java` di folder `mahasiswa/` modul `api` untuk memverifikasi `/v3/api-docs`, serta menyusun `docs/laporan-minggu-15.md`.
- *(Catatan aktivitas GitHub: pembukaan PR ke `main`, ulasan 2 PR rekan sesuai `docs/templates/rubrik-ulasan.md`, dan tindak lanjut komentar reviewer dilakukan langsung di GitHub setelah commit/push.)*

## Keputusan desain
- **Konfigurasi OpenAPI di Kelas Terpisah (`OpenApiConfig`)**:
  Saya memilih membuat kelas konfigurasi `@Configuration` terpisah (`OpenApiConfig`) untuk `@OpenAPIDefinition` daripada mengedit `AsetPinjamApplication.java` karena berkas tersebut bertanda `DISEDIAKAN dosen`.
- **Fokus JavaDoc pada Kontrak Publik dan Exception**:
  Penulisan JavaDoc diprioritaskan pada kelas dan metode publik yang menjadi antarmuka antarmodul atau dipakai pengguna API (`Controller`, `Service`, `AsetFactory`, `LayananDenda`, `JadwalPeminjaman`), dengan menjelaskan parameter, nilai kembalian, dan kondisi pelemparan exception.
- **Saran Reviewer Sejawat yang Diterima atau Ditolak**:
  *(Lengkapi bagian ini setelah Anda membuka PR di GitHub dan menerima komentar dari reviewer rekan Anda.)*

## Kendala
Kendala utama adalah memastikan seluruh endpoint baru di minggu 14 (`PeminjamanController` dan `GET /api/aset/halaman`) terdokumentasi akurat di `README.md` maupun spesifikasi OpenAPI `/v3/api-docs` tanpa melanggar tes di minggu 12–13. Hal ini diverifikasi melalui `OpenApiDanDokumentasiTest`. Selain itu, proses ulasan dua PR rekan membutuhkan akses langsung ke repositori rekan yang ditentukan dosen di GitHub, sehingga baru dapat diisikan setelah dikerjakan langsung di GitHub.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Review kelengkapan bagian `README.md` (instruksi Docker Compose & lokal), penulisan draf anotasi OpenAPI `@Operation`/`@ApiResponse` pada controller, serta pengecekan daftar periksa audit mandiri berdasarkan `docs/templates/rubrik-ulasan.md`.
- Prompt utama:
  1. `Saya ingin melengkapi metadata OpenAPI di modul api tanpa mengubah AsetPinjamApplication.java yang disediakan dosen. Jelaskan apakah menempatkan @OpenAPIDefinition di kelas @Configuration terpisah tetap terbaca oleh springdoc-openapi di /v3/api-docs.`
  2. `Bantu periksa README.md dan controller saya (AsetController, PeminjamanController, LaporanController) terhadap hal wajib di docs/templates/rubrik-ulasan.md (apakah ada logika bisnis di controller, kredensial bocor, atau dokumentasi endpoint yang tidak sinkron dengan kode).`
  3. `Tinjau JavaDoc yang saya tulis di AsetFactory, LayananDenda, dan JadwalPeminjaman agar konsisten dengan kontrak parameter dan exception yang benar-benar dilempar di kode.`
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  1. AI sempat menyarankan membuat contoh simulasi ulasan dua PR rekan fiktif di catatan; saran tersebut saya tolak tegas karena melanggar integritas akademik dan `docs/templates/rubrik-ulasan.md`—ulasan sejawat harus menunjuk baris kode nyata di PR milik rekan yang ditugaskan dosen di GitHub.
  2. AI sempat menyarankan meletakkan `@OpenAPIDefinition` langsung di `AsetPinjamApplication.java`; saya ubah menjadi kelas `OpenApiConfig.java` terpisah agar berkas bawaan dosen tidak dimodifikasi.
  3. Saya juga menambahkan `OpenApiDanDokumentasiTest` sendiri untuk membuktikan `/v3/api-docs` benar-benar memuat title `Aset-Pinjam REST API` dan path `/api/peminjaman` serta `/api/aset/halaman`.
- Satu hal yang saya pahami lebih baik sekarang: Pentingnya dokumentasi yang terverifikasi langsung oleh tes otomatis (seperti memeriksa `/v3/api-docs`) dan peran audit mandiri berbasis rubrik (`rubrik-ulasan.md`) untuk menemukan ketidakkonsistenan layer maupun dokumentasi sebelum kode diulas orang lain.
