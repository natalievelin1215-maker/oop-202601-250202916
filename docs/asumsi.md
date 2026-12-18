# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok (interval setengah-terbuka `[mulai, selesai)`).
- Alasan: Aset yang selesai dipinjam tepat pukul 11:00 dianggap sudah bebas untuk peminjaman berikutnya yang dimulai pada pukul 11:00 tanpa harus menyisakan jeda. Kondisi tumpang tindih hanya terjadi jika `baru.mulai < ada.selesai` dan `ada.mulai < baru.selesai`.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman baru)` pada `core/src/main/java/id/ac/upb/asetpinjam/jadwal/JadwalPeminjaman.java`.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulai` dan `BatasBentrokTest.mulaiSamaDenganSelesaiUrutanTerbalik` pada `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/BatasBentrokTest.java`.

## A-07: status ditolak/dibatalkan pada jadwal dan diajukan pada kuota
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: Peminjaman berstatus `DITOLAK` dan `DIBATALKAN` **tidak lagi menempati jadwal** (tidak menyebabkan bentrok). Status `DIAJUKAN` **tidak dihitung** dalam kuota laptop; hanya status aktif `DISETUJUI` dan `DIPINJAM` yang dihitung.
- Alasan: Pengajuan yang ditolak atau dibatalkan berarti aset batal digunakan sehingga slot waktu tersebut harus terbuka bagi peminjam lain. Sementara itu, status `DIAJUKAN` masih berupa permohonan yang belum disetujui petugas sehingga belum mengikat kuota aktif peminjam.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` dan `JadwalPeminjaman.ajukan(Peminjaman)` di `core/src/main/java/id/ac/upb/asetpinjam/jadwal/JadwalPeminjaman.java`.
- Tes yang membuktikan: `AturanStatusJadwalTest.peminjamanDitolakTidakMenempatiJadwal`, `AturanStatusJadwalTest.peminjamanDibatalkanTidakMenempatiJadwal`, dan `AturanStatusJadwalTest.statusDiajukanBelumDihitungDalamKuotaLaptop` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/AturanStatusJadwalTest.java`.

## Asumsi lain

## A-08: Rumus Denda Progresif
- Pertanyaan: Bagaimana formula perhitungan denda progresif untuk keterlambatan pengembalian aset?
- Keputusan: Keterlambatan hari 1-7 mengikuti denda flat standar (`aset.hitungDenda(hari)`). Untuk keterlambatan di atas 7 hari (mulai hari ke-8), dikenakan biaya penalti tambahan sebesar 50% dari tarif dasar harian aset (`aset.hitungDenda(1) / 2`) untuk setiap hari kelebihannya. Rumus: `denda = flat + (hariTerlambat - 7) * (tarifHarian / 2)`.
- Alasan: Memberikan masa tarif normal pada minggu pertama (hari 1-7), kemudian meningkatkan beban denda secara proporsional dan progresif agar peminjam segera mengembalikan aset, serta menjamin nilai denda tidak pernah turun dan pada hari ke-30 dipastikan lebih mahal dari denda flat.
- Dampak ke kode: Kelas `DendaProgresif.java` (metode `hitung`).
- Tes yang membuktikan: `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal` dan `PatternDanStrategiTest.layananDendaDapatMenggantiStrategiDanMembuktikanBatasHariKetujuhA08` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/PatternDanStrategiTest.java`.

## A-09: Pemetaan Hierarki Aset ke Satu Tabel dan Join Peminjam di DAO
- Pertanyaan: Bagaimana cara memetakan hierarki `Aset` (`Ruang`, `Laptop`, `AlatLab`) ke tabel database serta cara memuat `Peminjam` pada `JdbcPeminjamanDAO`?
- Keputusan: Mempertahankan strategi **Single Table Inheritance** sesuai skema `sql/schema.sql` (tabel tunggal `aset` dengan kolom diskriminator `jenis` dan kolom atribut spesifik nullable: `kapasitas`, `spesifikasi`, `nomor_inventaris`, `laboratorium`, `tingkat_risiko`). Pada `JdbcPeminjamanDAO.cariById`, data `peminjam` dimuat melalui `JOIN peminjam` dalam satu query, kemudian koneksi ditutup sebelum memuat `Aset` lewat `AsetDAO.cariByKode`.
- Alasan: Skema single-table menghindari join kompleks saat memuat daftar seluruh aset, cocok dengan `AsetFactory.buat(...)` untuk merekonstruksi subclass dari kolom `jenis`, dan menutup `Connection` sebelum memanggil `AsetDAO` mencegah penahanan dua koneksi bersamaan.
- Dampak ke kode: `JdbcAsetDAO` dan `JdbcPeminjamanDAO` di `core/src/main/java/id/ac/upb/asetpinjam/dao/`.
- Tes yang membuktikan: `Minggu11DaoTest` (saat `DB_URL` tersedia) dan `DaoUnitTest` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/DaoUnitTest.java`.

## A-10: Pemetaan AsetRequest ke Atribut AsetFactory (Penanganan Null)
- Pertanyaan: Bagaimana cara memetakan `AsetRequest` (yang memuat field gabungan seluruh jenis aset dan bisa bernilai `null`) ke parameter varargs `AsetFactory.buat(...)`?
- Keputusan: `AsetService.petakanAtribut` memvalidasi `permintaan != null` dan `permintaan.jenis() != null` terlebih dahulu (melempar `IllegalArgumentException`, bukan `NullPointerException`), lalu memilih hanya field milik jenis terkait menggunakan `switch (permintaan.jenis())`. Untuk `RUANG`, `Integer kapasitas` yang `null` diteruskan sebagai `null` (bukan string `"null"` lewat `String.valueOf`) agar pesan error validasi dari `AsetFactory` tetap akurat.
- Alasan: Field milik jenis aset lain pada `AsetRequest` memang wajar bernilai `null` pada payload JSON, sehingga hanya atribut sesuai `jenis` yang diteruskan ke `AsetFactory` dan kegagalan tetap ditangani seragam dengan `IllegalArgumentException`.
- Dampak ke kode: `AsetService.buat` dan `AsetService.petakanAtribut` di `api/src/main/java/id/ac/upb/asetpinjam/api/aset/AsetService.java`.
- Tes yang membuktikan: `AsetRequestPemetaanTest` di `api/src/test/java/id/ac/upb/asetpinjam/api/mahasiswa/AsetRequestPemetaanTest.java`.

## A-11: Anotasi Validasi Jakarta untuk Atribut Bergantung Jenis pada AsetRequest
- Pertanyaan: Anotasi validasi Jakarta mana yang dipasang pada `AsetRequest` untuk atribut yang bergantung pada jenis (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`)?
- Keputusan: Anotasi wajib keberadaan (`@NotNull`, `@NotBlank`) hanya dipasang pada field universal (`jenis`, `kode`, `nama`). Field yang bergantung pada jenis hanya diberi batas panjang `@Size(max = ...)` (yang membolehkan `null`), sedangkan kewajiban pengisian dan batas nilai per jenis (seperti `kapasitas > 0` untuk `RUANG`) divalidasi oleh `AsetFactory` dan konstruktor model (melempar `IllegalArgumentException` -> HTTP 400 lewat `GlobalExceptionHandler`).
- Alasan: Karena `AsetRequest` menampung seluruh atribut gabungan dalam satu DTO, memberi `@NotNull`/`@NotBlank` langsung pada `kapasitas` atau `spesifikasi` akan menggagalkan pembuatan jenis aset lain.
- Dampak ke kode: `AsetRequest.java`, `AsetController.buat` (`@Valid`), dan `GlobalExceptionHandler.java`.
- Tes yang membuktikan: `ValidasiDanGenerikTest.atributKhususJenisLainBolehNullTetapiWajibUntukJenisnyaA11` di `api/src/test/java/id/ac/upb/asetpinjam/api/mahasiswa/ValidasiDanGenerikTest.java`.
