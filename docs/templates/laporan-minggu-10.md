# Laporan Singkat Minggu 10: Design Pattern dan Testing

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-10, saya mengimplementasikan dua pola desain utama pada modul `core`, yaitu pola **Factory** (`AsetFactory.buat`) untuk sentralisasi pembuatan objek turunan `Aset`, serta pola **Strategy** melalui dependency injection pada `LayananDenda` yang menerima kontrak `AturanDenda`. Selain itu, saya menulis rangkaian unit test buatan sendiri di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` untuk memverifikasi validasi input, aturan batas, dan keputusan asumsi bisnis.

2. **Desain**:
   - **Static Factory Method (`AsetFactory`)**: `AsetFactory.buat(JenisAset, String, String, String...)` menjadi satu pintu untuk menginstansiasi `Ruang`, `Laptop`, dan `AlatLab` berdasarkan enum `JenisAset`. Masing-masing cabang memvalidasi jumlah atribut varargs, mengonversi string kapasitas (`Integer.parseInt`) atau `TingkatRisiko.valueOf(...)`, serta melempar `IllegalArgumentException` jika jenis `null`, jumlah atribut tidak sesuai, atau format nilai tidak valid. Pemisahan method bantu (`buatRuang`, `buatLaptop`, `buatAlatLab`, `parseKapasitas`, `parseTingkatRisiko`) menjaga kode tetap ringkas dan mudah dibaca.
   - **Strategy & Dependency Injection (`LayananDenda`)**: `LayananDenda` menyimpan `AturanDenda` pada field `private final` yang disuntikkan melalui konstruktor. Konstruktor menolak nilai `null`, dan `hitung(Aset, int)` mendelegasikan perhitungan ke `aturan.hitung(aset, hariTerlambat)`. Dengan cara ini, strategi perhitungan (`DendaFlat`, `DendaProgresif`, atau lambda pengujian) dapat ditukar tanpa mengubah `LayananDenda`.
   - **Tes Buatan Sendiri yang Paling Penting (`mahasiswa/`)**:
     1. `BatasBentrokTest.selesaiSamaDenganMulai`: paling krusial karena membuktikan keputusan batas waktu (`A-01`) bahwa dua peminjaman bersebelahan (`09:00-11:00` dan `11:00-13:00`) tidak dianggap bentrok. Tanpa tes ini, perubahan operator `<` menjadi `<=` saat refactor bisa merusak aturan jadwal secara diam-diam.
     2. `PatternDanStrategiTest.layananDendaDapatMenggantiStrategiDanMembuktikanBatasHariKetujuhA08`: memastikan `LayananDenda` dapat mengganti strategi pada aset yang sama sekaligus mengunci batas rumus progresif (`A-08`) di transisi hari ke-7 ke hari ke-8.
     3. `AturanStatusJadwalTest` & `KeamananJadwalDanPeminjamanTest`: menjaga konsistensi state ketika pengajuan gagal karena kuota habis, memastikan status `DITOLAK`/`DIBATALKAN` membebaskan slot jadwal (`A-07`), dan memastikan status akhir (`DIKEMBALIKAN`) tidak dapat diubah lagi.

3. **Hasil**:
   Eksekusi skrip `.\scripts\uji.ps1` untuk grup `week1` hingga `week10` menghasilkan `BUILD SUCCESS`:
   ```text
   Running id.ac.upb.asetpinjam.mahasiswa.AturanStatusJadwalTest         -> Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
   Running id.ac.upb.asetpinjam.mahasiswa.BatasBentrokTest               -> Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
   Running id.ac.upb.asetpinjam.mahasiswa.KeamananJadwalDanPeminjamanTest-> Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
   Running id.ac.upb.asetpinjam.mahasiswa.PatternDanStrategiTest         -> Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
   Running id.ac.upb.asetpinjam.Minggu01Test - Minggu10PatternTest       -> seluruhnya hijau
   Total asetpinjam-core: Tests run: 71, Failures: 0, Errors: 0, Skipped: 0
   ```
   *(Tautan commit: akan ditambahkan setelah proses commit & push dilakukan.)*

4. **Keputusan dan asumsi**:
   Seluruh tes buatan di `mahasiswa/` mengacu pada keputusan yang tercatat di `docs/asumsi.md`:
   - `A-01`: batas waktu selesai sama dengan mulai tidak bentrok (`BatasBentrokTest`).
   - `A-07`: `DITOLAK` dan `DIBATALKAN` tidak menempati jadwal, serta `DIAJUKAN` tidak dihitung dalam kuota (`AturanStatusJadwalTest`).
   - `A-08`: rumus `DendaProgresif` menyamai `DendaFlat` pada hari 1–7 lalu menambah penalti 50% tarif harian per hari sejak hari ke-8 (`PatternDanStrategiTest`).

5. **Kendala, solusi, dan manfaat testing yang dirasakan**:
   - **Kendala & solusi**: Kesulitan awal muncul saat memetakan beragam variasi input gagal pada `AsetFactory.buat` (seperti array `atribut` kosong, berlebih, `null`, kapasitas `0`/negatif, atau nama enum `TingkatRisiko` yang tidak dikenal) agar semuanya konsisten melempar `IllegalArgumentException` yang informatif. Solusinya adalah mengekstrak validasi jumlah atribut dan parsing ke helper tersendiri sebelum konstruktor subclass dipanggil.
   - **Manfaat testing yang dirasakan**: Menulis unit test sendiri membuat batas perilaku setiap fitur menjadi eksplisit dan terdokumentasi sebagai kode yang dapat dijalankan ulang kapan saja. Saat melakukan refactoring kecil atau menambah fitur baru, seluruh 71 tes memberi umpan balik instan bila ada regresi pada aturan lama (misalnya aturan status atau batas bentrok).

6. **Refleksi**:
   Bila mengulang pengerjaan dari awal, saya akan menulis test kasus gagal dan kondisi batas (*edge cases*) lebih dulu sebelum menulis implementasi method utama, sehingga desain parameter validasi dan pesan error langsung terbentuk rapi sejak awal.
