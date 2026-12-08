# Catatan Minggu 07: Koleksi

## Yang saya kerjakan
Pada minggu ke-7, saya mengimplementasikan empat metode utama pada kelas `JadwalPeminjaman.java` yaitu `bentrok(Peminjaman baru)`, `semuaUrutMulai()`, `perAset()`, dan `hapus(String id)`. Selain itu, saya memutuskan aturan batas waktu bentrok di `docs/asumsi.md` (entri `A-01`) dan menuliskan unit test-nya di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/BatasBentrokTest.java` untuk memverifikasi kasus selesai tepat sama dengan mulai.

## Keputusan desain
- **Perilaku di Batas Waktu (`A-01` di `docs/asumsi.md`)**:
  Peminjaman 09:00–11:00 dan 11:00–13:00 pada aset yang sama diputuskan **tidak bentrok** (memakai model interval setengah-terbuka `[mulai, selesai)`). Pemeriksaan tumpang tindih menggunakan perbandingan ketat `baru.getMulai().isBefore(ada.getSelesai()) && ada.getMulai().isBefore(baru.getSelesai())` khusus untuk aset dengan kode yang sama.
- **Pemilihan Struktur Data Internal (`List` saja vs tambah `Map`/`Set`)**:
  Saya memutuskan mempertahankan satu struktur data internal berupa `List<Peminjaman> daftar` saja, tanpa menambah field `Map` atau `Set` terpisah di dalam class. Alasannya, metode bawaan `tambah(Peminjaman p)` dan `daftarMutable()` langsung memodifikasi `daftar`. Jika menyimpan `Map` atau `Set` tambahan, ada risiko data menjadi tidak sinkron saat pemanggilan `tambah` atau penghapusan. Sebagai gantinya, pengelompokan pada `perAset()` dibentuk secara dinamis menggunakan `Collectors.groupingBy(...)` dan pengurutan pada `semuaUrutMulai()` dibuat dari salinan stream menggunakan `Comparator.comparing(Peminjaman::getMulai)` sehingga list internal tetap aman dari modifikasi luar.

## Kendala
Kendala yang sempat muncul adalah memastikan logika perbandingan dua rentang waktu (`LocalDateTime`) agar kasus interval yang saling berhimpitan di titik batas (`11:00`) tidak ikut terbaca sebagai bentrok, sementara kasus interval terkandung penuh (misalnya `09:00–17:00` dengan `10:00–11:00`) tetap terdeteksi bentrok. Hal ini diatasi dengan memvisualisasikan garis waktu dan memverifikasinya lewat `BatasBentrokTest` dan `Minggu07JadwalTest`.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Diskusi pemilihan struktur data internal (`List` vs `Map`), penulisan ekspresi `Comparator` dan `Collectors.groupingBy` pada `JadwalPeminjaman.java` (`semuaUrutMulai`, `perAset`, `hapus`), serta peninjauan logika pengecekan irisan dua rentang waktu di `bentrok`.
- Prompt utama:
  1. Saya sudah menentukan di BatasBentrokTest bahwa peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama tidak bentrok. Jelaskan perbandingan kondisi isBefore untuk mengecek irisan dua rentang LocalDateTime.`
  2. Pada JadwalPeminjaman.java sudah ada field List<Peminjaman> daftar dan method tambah() bawaan. Jelaskan untung-ruginya jika saya hanya memakai List tersebut dibanding menambah Map<String, List<Peminjaman>> sebagai field baru.`
  3. Bagaimana cara mengurutkan List<Peminjaman> memakai Comparator.comparing dan mengelompokkan berdasarkan kode aset memakai Collectors.groupingBy tanpa mengubah list asli?`
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  1. AI sempat menyarankan penyimpanan indeks tambahan berupa `Map<String, List<Peminjaman>>` di dalam class untuk mempercepat `perAset()`. Saran ini saya tolak karena metode `tambah(Peminjaman)` dan `daftarMutable()` sudah tersedia dari dosen dan langsung memodifikasi `daftar`; menjaga satu sumber kebenaran (*single source of truth*) di `List` mencegah ketidaksinkronan data.
  2. Untuk pengecekan batas waktu, saya memastikan sendiri tidak memakai negasi `!isAfter` pada titik batas karena itu akan menganggap jadwal bersebelahan (`11:00` dan `11:00`) sebagai bentrok, bertentangan dengan keputusan saya di `A-01`.
- Satu hal yang saya pahami lebih baik sekarang: Cara memanfaatkan Stream API bersama `Comparator.comparing`, `Collectors.groupingBy`, dan `Collection.removeIf` untuk mengolah koleksi objek secara ringkas tanpa mengorbankan enkapsulasi struktur data internal.
