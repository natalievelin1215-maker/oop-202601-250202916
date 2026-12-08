# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Pada minggu ke-9, saya mengimplementasikan penanganan exception domain dan validasi alur peminjaman. Saya memperbarui konstruktor tiga kelas exception (`PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException`) agar menyertakan pesan error kontekstual tanpa placeholder `TODO`. Selain itu, saya mengimplementasikan validasi transisi status di `Peminjaman.ubahStatus(StatusPeminjaman)` sesuai aturan bisnis serta validasi jadwal dan kuota laptop di `JadwalPeminjaman.ajukan(Peminjaman)`. Terakhir, saya mencatat keputusan aturan ambigu `A-07` di `docs/asumsi.md` dan menulis unit test-nya di `AturanStatusJadwalTest.java`.

## Keputusan desain
- **Tabel Transisi Status Deklaratif (`Peminjaman.ubahStatus`)**:
  Aturan perpindahan status dari `docs/aturan-bisnis.md` dimodelkan menggunakan `Map<StatusPeminjaman, Set<StatusPeminjaman>>` berbasis `EnumSet`. Validasi dijalankan sebelum memperbarui field `this.status`, sehingga jika perpindahan tidak sah (atau bernilai `null`), `StatusTidakSahException` dilempar dan state objek `Peminjaman` tetap utuh tidak berubah.
- **Konstruktor Exception Domain Berkonteks**:
  - `PeminjamanBentrokException(String kodeAset)`: menyertakan kode aset yang bentrok.
  - `KuotaHabisException(String idPeminjam, int kuota)`: menyertakan ID peminjam dan batas kuota laptop aktif.
  - `StatusTidakSahException(StatusPeminjaman asal, StatusPeminjaman tujuan)`: menyertakan status asal dan status tujuan.
- **Keputusan Aturan Ambigu `A-07` (`docs/asumsi.md`)**:
  - Peminjaman berstatus `DITOLAK` atau `DIBATALKAN` dilewati dalam pengecekan `JadwalPeminjaman.bentrok` sehingga slot waktunya kembali tersedia untuk peminjam lain.
  - Status `DIAJUKAN` tidak dihitung dalam kuota laptop pada `JadwalPeminjaman.ajukan`; perhitungan kuota hanya menghitung peminjaman laptop berstatus `DISETUJUI` atau `DIPINJAM` milik peminjam yang sama.
- **Konsistensi State Saat Gagal di `ajukan`**:
  Pemeriksaan `bentrok(baru)` dan kuota laptop dilakukan sebelum `daftar.add(baru)` sehingga kegagalan pengajuan tidak meninggalkan data parsial di dalam jadwal.

## Kendala
Kendala utama adalah memastikan seluruh status akhir (`DITOLAK`, `DIBATALKAN`, `DIKEMBALIKAN`) terdaftar pada map transisi dengan himpunan kosong agar tidak menimbulkan `NullPointerException`, serta memastikan urutan pemeriksaan pada `ajukan` tidak membebani peminjam ruang atau peminjam lain ketika kuota laptop milik seseorang sudah penuh. Hal ini diverifikasi melalui `Minggu09ExceptionTest` dan `AturanStatusJadwalTest`.

## Penggunaan AI
- Alat yang dipakai: Gemini
- Bagian yang dibantu AI: Diskusi perancangan tabel transisi status di `Peminjaman.ubahStatus`, struktur parameter konstruktor pada ketiga kelas exception (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`), serta peninjauan alur validasi di `JadwalPeminjaman.ajukan`.
- Prompt utama:
  1. Saya sudah menentukan aturan di docs/asumsi.md (A-07) bahwa status DITOLAK dan DIBATALKAN tidak lagi menempati jadwal dan DIAJUKAN tidak dihitung ke kuota laptop. Jelaskan cara yang bersih di Java 21 untuk memodelkan tabel perpindahan status yang sah di Peminjaman.ubahStatus agar status tidak berubah jika gagal.`
  2. Bantu tinjau implementasi ajukan(Peminjaman baru) di JadwalPeminjaman: urutan pengecekan bentrok sebelum kuota laptop, dan bagaimana menghitung peminjam yang memegang laptop berstatus DISETUJUI atau DIPINJAM.`
  3. Bagaimana sebaiknya merancang konstruktor PeminjamanBentrokException, KuotaHabisException, dan StatusTidakSahException agar pesan error informatif dan langsung memuat data konteksnya (kode aset, id peminjam & kuota, serta status asal & tujuan)?`
- Yang saya ubah atau tolak dari saran AI, dan alasannya:
  1. AI awalnya menyarankan `switch` bertingkat yang mengembalikan boolean untuk tiap kombinasi status di `Peminjaman.ubahStatus`; saya ubah menjadi `Map<StatusPeminjaman, Set<StatusPeminjaman>>` dengan `EnumSet` agar aturan transisi dari `docs/aturan-bisnis.md` lebih ringkas, deklaratif, dan mudah diperiksa kesesuaiannya.
  2. AI sempat menyarankan agar status `DIAJUKAN` ikut dihitung ke dalam kuota laptop untuk mencegah pengajuan ganda sebelum disetujui; saran tersebut saya tolak karena bertentangan dengan keputusan saya di `A-07` dan spesifikasi `JadwalPeminjaman` yang hanya menghitung status aktif `DISETUJUI` dan `DIPINJAM`.
  3. Saya menambahkan pengecualian status `DITOLAK` dan `DIBATALKAN` di dalam `JadwalPeminjaman.bentrok` sesuai tes di `AturanStatusJadwalTest`, karena sebelumnya `bentrok` memeriksa semua entri tanpa memandang statusnya.
- Satu hal yang saya pahami lebih baik sekarang: Pentingnya menjaga atomicity dan konsistensi state objek saat melempar exception—seluruh validasi wajib diselesaikan sebelum mutasi state—serta manfaat merancang exception domain dengan pesan kontekstual yang jelas.
