# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Pada minggu ke-12, saya mengimplementasikan endpoint REST API dasar pada modul `api` dengan memisahkan lapisan controller dan service:
- `AsetController.java`: menyediakan endpoint `POST /api/aset` (mengembalikan status `201 Created` dan `AsetResponse`), `GET /api/aset` (`200 OK` daftar aset), `GET /api/aset/{kode}` (`200 OK`), dan `DELETE /api/aset/{kode}` (`204 No Content`), tanpa logika bisnis di controller.
- `AsetService.java`: mengoordinasikan logika aplikasi antara controller dan `AsetRepository` (`InMemoryAsetRepository`), memetakan `AsetRequest` ke parameter varargs `AsetFactory.buat(...)` dari modul `core`, serta melempar `AsetTidakDitemukanException` ketika data tidak ditemukan saat pencarian atau penghapusan.
- `GlobalExceptionHandler.java`: menambahkan `@ExceptionHandler(AsetTidakDitemukanException.class)` untuk memetakan aset yang tidak ditemukan menjadi respons HTTP `404` dalam format `KesalahanApi`.
- Menuliskan keputusan pemetaan field null di `docs/asumsi.md` (`A-10`) serta tes tambahannya di `AsetRequestPemetaanTest.java`.

## Keputusan desain
- **Pemetaan `AsetRequest` ke `AsetFactory` dengan Penanganan `null` (`A-10` di `docs/asumsi.md`)**:
  Karena `AsetRequest` adalah record tunggal yang memuat atribut gabungan seluruh jenis aset (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`), atribut milik jenis lain akan bernilai `null`. Metode `AsetService.petakanAtribut` terlebih dahulu memvalidasi `permintaan != null` dan `permintaan.jenis() != null` (agar melempar `IllegalArgumentException`, bukan `NullPointerException`), lalu memilih atribut yang relevan saja melalui `switch (permintaan.jenis())`. Khusus `RUANG`, jika `permintaan.kapasitas()` bernilai `null`, saya meneruskan `null` (bukan `String.valueOf(null)` yang menghasilkan `"null"`) agar pesan error validasi dari `AsetFactory` tetap tepat.
- **Pemisahan Tanggung Jawab Controller vs Service**:
  `AsetController` hanya menangani routing URL, deserialisasi `@RequestBody`/`@PathVariable`, dan penentuan kode status HTTP (`201`, `200`, `204`), sedangkan pembuatan objek domain (`AsetFactory`), konversi DTO (`AsetResponse.dari`), dan pelemparan `AsetTidakDitemukanException` dipusatkan di `AsetService`.

## Kendala
Kendala awal muncul ketika endpoint `GET /api/aset/TIDAK-ADA` dan `DELETE /api/aset/TIDAK-ADA` mengembalikan HTTP `500` karena `AsetTidakDitemukanException` belum memiliki pemetaan ke `404`. Masalah ini diatasi dengan menambahkan handler `@ExceptionHandler(AsetTidakDitemukanException.class)` di `GlobalExceptionHandler` sesuai kontrak `Minggu12AsetApiTest` dan komentar kelas `GlobalExceptionHandler` (`Minggu 12-13`).

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Diskusi pemisahan tanggung jawab `AsetController` vs `AsetService`, penanganan field `null` pada `AsetRequest` saat memanggil `AsetFactory.buat`, dan peninjauan pemetaan `404` pada `GlobalExceptionHandler`.
- Prompt utama:
  1. `Saya sudah menentukan di AsetRequestPemetaanTest bahwa field milik jenis aset lain boleh null, sedangkan permintaan/jenis/kapasitas ruang yang null harus melempar IllegalArgumentException. Jelaskan cara memetakan AsetRequest ke AsetFactory.buat tanpa terkena NullPointerException atau mengubah null menjadi string "null".`
  2. `Mengapa GET /api/aset/TIDAK-ADA menghasilkan error 500 padahal AsetService.cari sudah melempar AsetTidakDitemukanException, dan bagaimana cara tepat memetakannya ke 404 tanpa menulis logika try-catch di AsetController?`
  3. `Tinjau AsetController dan AsetService saya untuk memastikan tidak ada logika bisnis di controller dan status HTTP sesuai kontrak (201, 200, 204, 404).`
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  1. AI sempat menyarankan menggunakan `String.valueOf(permintaan.kapasitas())` langsung di dalam `switch`; saya ubah menjadi ternary `permintaan.kapasitas() == null ? null : String.valueOf(permintaan.kapasitas())` karena `String.valueOf(null)` menghasilkan teks `"null"` dan mengaburkan penyebab error di `AsetFactory`.
  2. AI sempat menyarankan menambahkan pengecekan `try-catch (AsetTidakDitemukanException)` di dalam `AsetController.cari` dan `hapus` untuk mengembalikan `ResponseEntity.notFound()`; saran itu saya tolak karena lebih baik ditangani terpusat di `GlobalExceptionHandler` (`@RestControllerAdvice`) dengan format `KesalahanApi` sehingga controller tetap bersih.
  3. AI sempat menyarankan langsung menambahkan validasi `@Valid` dan semua handler minggu 13 sekaligus; saya tahan agar perubahan minggu 12 fokus pada kontrak minggu 12 (`AsetController`, `AsetService`, dan `404` pada `GlobalExceptionHandler`).
- Satu hal yang saya pahami lebih baik sekarang: Alur kerja arsitektur berlapis di Spring Boot (Controller -> Service -> Repository) serta peran `@RestControllerAdvice` untuk memisahkan penanganan error HTTP dari kode controller dan service.
