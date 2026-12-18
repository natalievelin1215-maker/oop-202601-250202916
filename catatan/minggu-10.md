# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Pada minggu ke-10, saya mengimplementasikan pola Factory pada `AsetFactory.buat(JenisAset, String, String, String...)` untuk membuat instansi `Ruang`, `Laptop`, dan `AlatLab` secara terpusat lengkap dengan validasi jumlah dan format atributnya. Saya juga mengimplementasikan konteks pola Strategy pada `LayananDenda` dengan menyuntikkan `AturanDenda` melalui konstruktor dan menyimpannya pada field `final`. Selain itu, saya menambahkan 7 unit test baru di folder `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` (`PatternDanStrategiTest` dan `KeamananJadwalDanPeminjamanTest`) sehingga total terdapat 12 tes di folder `mahasiswa/`, serta menyusun laporan singkat di `docs/laporan-minggu-10.md`.

## Keputusan desain
- **Pemisahan Helper Parsing di `AsetFactory`**:
  Logika pembuatan tiap jenis aset dan validasi input dipisahkan ke metode helper privat (`buatRuang`, `buatLaptop`, `buatAlatLab`, `periksaJumlahAtribut`, `parseKapasitas`, `parseTingkatRisiko`). Setiap masukan tidak valid (jenis `null`, atribut `null`, jumlah atribut kurang/berlebih, angka tidak valid, atau enum tidak dikenal) diseragamkan agar melempar `IllegalArgumentException` dengan pesan spesifik.
- **Immutability Strategi di `LayananDenda`**:
  Field `aturan` dibuat `private final` dan diisi melalui konstruktor dengan penolakan `null`, sehingga strategi denda tidak berubah di tengah pemakaian dan mudah diuji dengan lambda maupun implementasi `DendaFlat`/`DendaProgresif`.
- **Pemilihan Tes Terpenting (dirangkum di `docs/laporan-minggu-10.md`)**:
  Tes diprioritaskan pada kasus batas dan keputusan bisnis di `docs/asumsi.md`, yaitu batas waktu bentrok (`A-01`), pembebasan slot jadwal dan kuota (`A-07`), transisi hari ke-7 ke ke-8 pada `DendaProgresif` (`A-08`), serta penolakan atribut berlebih/negatif di `AsetFactory` dan konsistensi state saat `ajukan` atau `ubahStatus` gagal.

## Kendala
Kendala yang sempat dihadapi adalah memastikan jumlah `@Test` di folder `mahasiswa/` memenuhi syarat `Minggu10PatternTest.minimalDelapanTesBuatanSendiri` (minimal 8 tes buatan sendiri di luar contoh bawaan, dengan total >= 9 anotasi `@Test`) sekaligus benar-benar menguji skenario penting dan bukan sekadar tes pengisi jumlah. Selain itu, perlu ketelitian saat membedakan `NumberFormatException` dan null/blank pada `AsetFactory` agar semua pesan error tetap jelas dan bertipe `IllegalArgumentException`.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Review struktur `switch` expression dan helper parsing pada `AsetFactory.java`, diskusi konsep dependency injection pada `LayananDenda.java`, serta pengecekan cakupan skenario tes di folder `mahasiswa/`.
- Prompt utama:
  1. `Saya sudah merancang test case di PatternDanStrategiTest untuk menguji atribut berlebih, angka kapasitas non-numerik, dan enum TingkatRisiko yang salah di AsetFactory. Tolong tinjau struktur switch expression Java 21 di AsetFactory.buat agar seluruh kasus gagalnya seragam melempar IllegalArgumentException.`
  2. `Jelaskan mengapa LayananDenda sebaiknya menerima AturanDenda lewat konstruktor (Dependency Injection) daripada membuat instance DendaFlat/DendaProgresif di dalam method hitung, terutama hubungannya dengan kemudahan unit testing.`
  3. `Bantu cek apakah cakupan tes buatan saya di folder mahasiswa/ sudah menguji skenario batas (boundary) dan atomicity state secara memadai untuk keputusan A-01, A-07, dan A-08 di docs/asumsi.md.`
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  1. AI sempat menyarankan agar `AsetFactory.buat` memberi nilai default kapasitas `1` bila argumen `atribut` kosong dan langsung mengubah huruf kecil ke huruf besar pada enum; saran nilai default saya tolak tegas karena melanggar aturan pasti minggu 10 yang mewajibkan jumlah atribut salah melempar `IllegalArgumentException`, dan tetap memakai pencocokan nama enum `TingkatRisiko.valueOf(...)` secara ketat.
  2. AI sempat menyarankan menambahkan method `setAturan(AturanDenda)` pada `LayananDenda`; saran ini saya tolak karena `LayananDenda` dirancang menggunakan field `final` yang disuntikkan lewat konstruktor agar dependensi strateginya tetap konsisten dan tidak berubah-ubah.
  3. Saya menambahkan pengujian spesifik perpindahan hari ke-7 ke hari ke-8 pada `DendaProgresif` di `PatternDanStrategiTest` sesuai asumsi `A-08` milik saya sendiri, bukan hanya mengecek hari ke-30 seperti contoh tes dosen.
- Satu hal yang saya pahami lebih baik sekarang: Menggabungkan pola *Factory* (menyembunyikan detail instansiasi subclass) dan pola *Strategy* dengan *constructor injection* membuat kode jauh lebih mudah diuji secara terisolasi tanpa ketergantungan kaku antar kelas konkret.
