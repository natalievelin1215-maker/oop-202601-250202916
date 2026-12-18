# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Pada minggu ke-13, saya melengkapi fitur REST API lanjutan dan penerapan Java modern di modul `api`:
- `AsetRequest.java` dan `AsetController.java`: menambahkan anotasi validasi Jakarta pada `AsetRequest` serta `@Valid` pada parameter `AsetController.buat(...)`.
- `AsetService.java`: menambahkan pengecekan duplikasi kode aset agar melempar `AsetSudahAdaException`, serta menyediakan layanan paginasi `halaman(int, int)`.
- `GlobalExceptionHandler.java`: memetakan seluruh exception (`AsetTidakDitemukanException` -> 404, `AsetSudahAdaException` -> 409, `MethodArgumentNotValidException` -> 400 dengan peta `kesalahan` per field, dan `IllegalArgumentException` -> 400) ke format `KesalahanApi` melalui satu helper `buatRespons`.
- `LaporanController.java`: mengimplementasikan `GET /api/laporan/aset-per-jenis` menggunakan Java Stream (`Collectors.groupingBy` dan `Collectors.counting()`).
- `HasilHalaman.java` (Generics): membuat record generik `HasilHalaman<T>` dengan metode generik `dariDaftar(List<T>, int, int)` dan mengekspos endpoint `GET /api/aset/halaman`.
- Menuliskan keputusan `A-11` di `docs/asumsi.md` dan tesnya di `ValidasiDanGenerikTest.java`.

## Keputusan desain
- **Anotasi Validasi untuk Atribut Bergantung Jenis (`A-11` di `docs/asumsi.md`)**:
  Karena `AsetRequest` menampung seluruh atribut gabungan untuk `RUANG`, `LAPTOP`, dan `ALAT_LAB`, anotasi wajib isi (`@NotNull`, `@NotBlank`) hanya dipasang pada field universal (`jenis`, `kode`, `nama`). Field spesifik jenis hanya diberi `@Size(max = ...)` agar tetap boleh `null` saat jenis aset lain dibuat, sedangkan kewajiban nilai dan batas domain (seperti `kapasitas > 0`) ditangani oleh `AsetFactory` (melempar `IllegalArgumentException` -> HTTP 400 dengan field `pesan`).
- **Alasan Pembuatan Kelas Generik `HasilHalaman<T>`**:
  Saya menulis `HasilHalaman<T>` (dan metode statis `<T> HasilHalaman<T> dariDaftar(List<T>, int, int)`) sebagai pembungkus paginasi yang *type-safe*. Dengan generics `<T>`, logika perhitungan `totalElemen`, `totalHalaman`, pemotongan `subList`, dan validasi indeks halaman cukup ditulis sekali dan dapat dipakai ulang untuk `AsetResponse`, `PeminjamanResponse`, maupun DTO laporan di masa depan tanpa *type casting* atau duplikasi kelas pembungkus per entitas.

## Kendala
Kendala utama adalah membedakan jalur error antara kesalahan validasi Jakarta (`MethodArgumentNotValidException` yang harus mengisi map `kesalahan` per field seperti `kode` dan `jenis`) dengan pelanggaran aturan domain (`IllegalArgumentException` dari `AsetFactory` yang mengisi `pesan` seperti `kapasitas: -5`). Selain itu, perlu memastikan pengumpulan `FieldError` di `GlobalExceptionHandler` tidak error bila satu field memiliki lebih dari satu pelanggaran validasi (diatasi dengan `LinkedHashMap` dan `putIfAbsent`).

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Diskusi pemetaan `MethodArgumentNotValidException` ke `KesalahanApi`, review desain kelas generik `HasilHalaman<T>`, serta peninjauan ekspresi stream `Collectors.groupingBy` pada `LaporanController`.
- Prompt utama:
  1. `Saya sudah memutuskan di A-11 (docs/asumsi.md) bahwa anotasi @NotNull/@NotBlank hanya dipasang di field universal AsetRequest agar field jenis lain boleh null. Jelaskan mengapa kapasitas negatif tetap harus lolos @Valid supaya tertangani oleh IllegalArgumentException di GlobalExceptionHandler.`
  2. `Bagaimana cara mengekstrak FieldError dari MethodArgumentNotValidException menjadi Map<String, String> yang aman bila satu field memicu lebih dari satu pesan validasi?`
  3. `Tinjau record generik HasilHalaman<T> dan method dariDaftar(List<T>, int, int) yang saya rancang untuk paginasi API agar aman terhadap halaman kosong atau indeks di luar batas.`
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  1. AI sempat menyarankan memasang `@Positive` pada komponen `Integer kapasitas` di `AsetRequest`; saran ini saya tolak karena akan memindahkan validasi kapasitas negatif ke `MethodArgumentNotValidException`, padahal saya ingin aturan domain kapasitas tetap diputuskan oleh model `Ruang` (`IllegalArgumentException`) sesuai `A-11` dan `Minggu13LanjutanApiTest.aturanDomainYangDilanggarMenjadi400`.
  2. AI sempat menyarankan `Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage)` tanpa merge function di `GlobalExceptionHandler`; saya ubah menggunakan loop `LinkedHashMap` dengan `putIfAbsent` agar aman dari `IllegalStateException` bila satu field gagal di dua aturan sekaligus.
  3. AI sempat menyarankan mengubah respons `GET /api/aset` langsung menjadi `HasilHalaman<AsetResponse>`; saran itu saya tolak karena `Minggu12AsetApiTest` mensyaratkan `GET /api/aset` tetap mengembalikan array JSON, sehingga endpoint paginasi dipisah ke `GET /api/aset/halaman`.
- Satu hal yang saya pahami lebih baik sekarang: Cara kerja validasi berlapis di Spring Boot (perbedaan validasi sintaks/format `@Valid` vs validasi domain di service/core), pemusatan error API melalui `@RestControllerAdvice`, dan pemanfaatan *generics* untuk membuat utilitas pembungkus respons yang reusable dan *type-safe*.
