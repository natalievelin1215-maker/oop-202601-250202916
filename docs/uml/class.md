# Class Diagram Akhir Sistem Aset-Pinjam (Core + API)

Berikut adalah diagram kelas UML akhir yang merepresentasikan struktur kode aktual pada modul `core` dan `api`, termasuk lapisan DAO/JDBC, Factory, Strategy, dan REST API.

```mermaid
classDiagram
    direction TB

    package id.ac.upb.asetpinjam.kontrak {
        class DapatDipinjam {
            <<interface>>
            +bisaDipinjam() boolean
        }
        class AturanDenda {
            <<interface>>
            +hitung(aset: Aset, hariTerlambat: int) long
        }
    }

    package id.ac.upb.asetpinjam.model {
        class Aset {
            <<abstract>>
            -String kode
            -String nama
            -StatusAset status
            -Kondisi kondisi
            +bisaDipinjam() boolean
            +getJenis()* JenisAset
            +hitungDenda(hariTerlambat: int)* long
        }
        class Ruang {
            -int kapasitas
            +getKapasitas() int
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat: int) long
        }
        class Laptop {
            -String spesifikasi
            -String nomorInventaris
            +getSpesifikasi() String
            +getNomorInventaris() String
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat: int) long
        }
        class AlatLab {
            -String laboratorium
            -TingkatRisiko tingkatRisiko
            +getLaboratorium() String
            +getTingkatRisiko() TingkatRisiko
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat: int) long
        }
        class Peminjam {
            <<record>>
            -String id
            -String nama
        }
        class Peminjaman {
            -String id
            -Peminjam peminjam
            -Aset aset
            -LocalDateTime mulai
            -LocalDateTime selesai
            -StatusPeminjaman status
            +setStatusDariPenyimpanan(status: StatusPeminjaman) void
            +ubahStatus(baru: StatusPeminjaman) void
        }
    }

    package id.ac.upb.asetpinjam.denda {
        class DendaFlat {
            +hitung(aset: Aset, hariTerlambat: int) long
        }
        class DendaProgresif {
            +hitung(aset: Aset, hariTerlambat: int) long
        }
        class LayananDenda {
            -AturanDenda aturan
            +LayananDenda(aturan: AturanDenda)
            +hitung(aset: Aset, hariTerlambat: int) long
        }
    }

    package id.ac.upb.asetpinjam.factory {
        class AsetFactory {
            +buat(jenis: JenisAset, kode: String, nama: String, atribut: String...) Aset$
        }
    }

    package id.ac.upb.asetpinjam.jadwal {
        class JadwalPeminjaman {
            -List~Peminjaman~ daftar
            -int kuotaLaptop
            +bentrok(baru: Peminjaman) boolean
            +semuaUrutMulai() List~Peminjaman~
            +perAset() Map~String, List~Peminjaman~~
            +hapus(id: String) boolean
            +ajukan(baru: Peminjaman) void
        }
    }

    package id.ac.upb.asetpinjam.dao {
        class AsetDAO {
            <<interface>>
            +simpan(aset: Aset) void
            +cariByKode(kode: String) Optional~Aset~
            +semua() List~Aset~
            +perbarui(aset: Aset) void
            +hapus(kode: String) boolean
        }
        class PeminjamanDAO {
            <<interface>>
            +simpan(peminjaman: Peminjaman) void
            +cariById(id: String) Optional~Peminjaman~
            +perbaruiStatus(id: String, status: StatusPeminjaman) boolean
        }
        class JdbcAsetDAO {
            -Supplier~Connection~ sumberKoneksi
        }
        class JdbcPeminjamanDAO {
            -Supplier~Connection~ sumberKoneksi
            -AsetDAO asetDao
        }
    }

    package id.ac.upb.asetpinjam.api.aset {
        class AsetRepository {
            <<interface>>
            +simpan(aset: Aset) void
            +cariByKode(kode: String) Optional~Aset~
            +semua() List~Aset~
            +hapus(kode: String) boolean
        }
        class JdbcAsetRepository {
            -JdbcAsetDAO dao
        }
        class InMemoryAsetRepository
        class AsetService {
            -AsetRepository repository
            +buat(permintaan: AsetRequest) AsetResponse
            +cari(kode: String) AsetResponse
            +semua() List~AsetResponse~
            +halaman(halaman: int, ukuran: int) HasilHalaman~AsetResponse~
            +hapus(kode: String) void
        }
        class AsetController {
            -AsetService service
        }
    }

    package id.ac.upb.asetpinjam.api.peminjaman {
        class PeminjamanRepository {
            <<interface>>
            +simpan(peminjaman: Peminjaman) void
            +cariById(id: String) Optional~Peminjaman~
            +semua() List~Peminjaman~
            +perbaruiStatus(id: String, status: StatusPeminjaman) boolean
        }
        class JdbcPeminjamanRepository {
            -JdbcPeminjamanDAO dao
            -AsetRepository asetRepository
        }
        class InMemoryPeminjamanRepository
        class PeminjamanService {
            -AsetRepository asetRepository
            -PeminjamanRepository peminjamanRepository
            +ajukan(req: PeminjamanRequest) PeminjamanResponse
            +setujui(id: String) PeminjamanResponse
            +tolak(id: String) PeminjamanResponse
            +batalkan(id: String) PeminjamanResponse
            +pinjam(id: String) PeminjamanResponse
            +kembalikan(id: String, req: PengembalianRequest) PeminjamanResponse
        }
        class PeminjamanController {
            -PeminjamanService service
        }
    }

    package id.ac.upb.asetpinjam.api.laporan {
        class LaporanController {
            -AsetRepository repository
            +asetPerJenis() Map~String, Long~
        }
    }

    package id.ac.upb.asetpinjam.api.common {
        class HasilHalaman~T~ {
            <<record>>
            +dariDaftar(semua: List~T~, halaman: int, ukuran: int)$ HasilHalaman~T~
        }
    }

    package id.ac.upb.asetpinjam.api.error {
        class GlobalExceptionHandler {
            +tanganiTidakDitemukan(ex: RuntimeException) ResponseEntity~KesalahanApi~
            +tanganiKonflik(ex: RuntimeException) ResponseEntity~KesalahanApi~
            +tanganiValidasi(ex: MethodArgumentNotValidException) ResponseEntity~KesalahanApi~
            +tanganiArgumenTidakValid(ex: RuntimeException) ResponseEntity~KesalahanApi~
        }
    }

    DapatDipinjam <|.. Aset
    Aset <|-- Ruang
    Aset <|-- Laptop
    Aset <|-- AlatLab

    AturanDenda <|.. DendaFlat
    AturanDenda <|.. DendaProgresif
    LayananDenda o-- AturanDenda

    AsetDAO <|.. JdbcAsetDAO
    PeminjamanDAO <|.. JdbcPeminjamanDAO
    JdbcPeminjamanDAO --> AsetDAO
    JdbcAsetDAO ..> AsetFactory

    AsetRepository <|.. JdbcAsetRepository
    AsetRepository <|.. InMemoryAsetRepository
    JdbcAsetRepository *-- JdbcAsetDAO

    PeminjamanRepository <|.. JdbcPeminjamanRepository
    PeminjamanRepository <|.. InMemoryPeminjamanRepository
    JdbcPeminjamanRepository *-- JdbcPeminjamanDAO
    JdbcPeminjamanRepository --> AsetRepository

    AsetController --> AsetService
    AsetService --> AsetRepository
    AsetService ..> AsetFactory
    AsetService ..> HasilHalaman

    PeminjamanController --> PeminjamanService
    PeminjamanService --> AsetRepository
    PeminjamanService --> PeminjamanRepository
    PeminjamanService ..> JadwalPeminjaman
    PeminjamanService ..> LayananDenda

    LaporanController --> AsetRepository
    Peminjaman "1" --> "1" Peminjam
    Peminjaman "1" --> "1" Aset
    JadwalPeminjaman "1" o-- "*" Peminjaman
```
