# Laporan Singkat Minggu 06: UML dan SOLID

1. **Tujuan dan ruang lingkup**:
   Pada minggu ke-6, saya memodelkan arsitektur sistem Aset-Pinjam menggunakan diagram UML yang konsisten dengan kode sumber aktual serta mendokumentasikan penerapan prinsip SOLID. Berkas yang dihasilkan meliputi Class Diagram (`docs/uml/class.md` dan `docs/uml/class.puml`), Sequence Diagram pengajuan peminjaman (`docs/uml/sequence.md` dan `docs/uml/sequence.puml`), serta analisis penerapan prinsip SOLID (`docs/uml/solid.md`).

2. **Desain**:
   - **Class Diagram (`docs/uml/class.md`, `docs/uml/class.puml`)**:
     Memetakan lima paket utama pada modul `core` (`kontrak`, `model`, `denda`, `katalog`, `jadwal`) beserta seluruh kelas abstrak (`Aset`), kelas konkret (`Ruang`, `Laptop`, `AlatLab`, `DendaFlat`, `DendaProgresif`, `KatalogAset`, `JadwalPeminjaman`, `Peminjaman`), record (`Peminjam`), interface (`DapatDipinjam`, `AturanDenda`), dan enum (`StatusAset`, `Kondisi`, `JenisAset`, `TingkatRisiko`, `StatusPeminjaman`). Setiap atribut dan metode dicantumkan lengkap dengan visibility (`+`, `-`, `#`), tipe data, relasi *inheritance*, *realization*, *aggregation* (`o--` pada `KatalogAset` ke `Aset` dan `JadwalPeminjaman` ke `Peminjaman`), serta *multiplicity*.
   - **Sequence Diagram (`docs/uml/sequence.md`, `docs/uml/sequence.puml`)**:
     Memodelkan alur pengajuan peminjaman pada `JadwalPeminjaman.ajukan(Peminjaman baru)` mulai dari pembuatan objek `Peminjaman` (status `DIAJUKAN`), pengecekan kelayakan aset lewat `bisaDipinjam()`, pengecekan tumpang tindih via `bentrok(baru)`, hingga fragmen `alt` untuk memisahkan skenario bentrok (melempar `PeminjamanBentrokException`) dan skenario sukses (menambahkan ke `daftar`).
   - **Analisis Prinsip SOLID (`docs/uml/solid.md`)**:
     Menunjukkan penerapan empat prinsip SOLID beserta alasan desainnya:
     - **SRP**: Pemisahan tanggung jawab antara entitas `Aset`, katalog pencarian `KatalogAset`, dan pengelola waktu pinjam `JadwalPeminjaman`.
     - **OCP**: Ekstensi perhitungan denda melalui interface `AturanDenda` (`DendaFlat`, `DendaProgresif`) tanpa memodifikasi kode yang sudah ada.
     - **LSP**: Substitusi polimorfis `Ruang`, `Laptop`, dan `AlatLab` terhadap superclass `Aset` sambil menjaga kontrak validasi dan `hitungDenda`.
     - **ISP**: Pemisahan interface ramping dan spesifik (`DapatDipinjam` dan `AturanDenda`).

3. **Hasil**:
   Pengujian `Minggu06DokumenTest` melalui `.\scripts\uji.ps1` berjalan hijau:
   - `Minggu06DokumenTest`: 3 tes dijalankan (`classDiagramAda`, `sequenceDiagramAda`, `catatanSolidAda`), 0 gagal, 0 error, 0 dilewati.
   *(Tautan commit: isi sesuai tautan commit `minggu-06` di repositori GitHub Anda.)*

4. **Keputusan dan asumsi**:
   - Memilih format Markdown + Mermaid (`.md`) disertai sumber PlantUML (`.puml`) agar diagram dapat dirender langsung di GitHub/IDE sekaligus mudah diperbarui seiring perubahan kode.
   - Tidak memaksakan seluruh 5 prinsip SOLID secara artifisial; fokus mendokumentasikan SRP, OCP, LSP, dan ISP yang benar-benar tercermin pada kode minggu 1–5 (dengan merujuk catatan di `catatan/minggu-06.md` serta `docs/asumsi.md` untuk keputusan aturan domain).

5. **Kendala dan solusi**:
   - **Kendala**: Menyelaraskan detail nama metode, tipe parameter, visibility, dan relasi *aggregation* agar diagram benar-benar mencerminkan kode aktual yang sudah dikerjakan (bukan sekadar sketsa ideal), serta menyusun fragmen `alt` di Sequence Diagram agar tetap ringkas namun memuat kedua skenario (sukses dan bentrok).
   - **Solusi**: Melakukan inspeksi langsung terhadap seluruh kelas di `core/src/main/java/id/ac/upb/asetpinjam/` sebelum menyusun notasi Mermaid dan PlantUML, lalu membatasi relasi agregasi secara spesifik pada koleksi nyata (`KatalogAset` -> `Aset`, `JadwalPeminjaman` -> `Peminjaman`).

6. **Refleksi**:
   Bila mengulang pengerjaan minggu ini, saya akan langsung menyusun daftar tanda tangan metode dan relasi antarkelas dalam bentuk tabel ringkas terlebih dahulu sebelum menulis kode diagram Mermaid/PlantUML, agar konsistensi antara diagram dan kode lebih cepat diverifikasi.
