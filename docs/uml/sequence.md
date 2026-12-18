# Sequence Diagram Akhir: Siklus Pengajuan dan Pengembalian Peminjaman via REST API

Diagram sekuensial ini memodelkan alur terintegrasi dari REST API (`PeminjamanController`) -> Service (`PeminjamanService`) -> Domain (`JadwalPeminjaman`, `LayananDenda`) -> Repository & DAO JDBC (`JdbcPeminjamanRepository`, `JdbcAsetRepository`).

```mermaid
sequenceDiagram
    autonumber
    actor Klien as Klien HTTP
    participant Ctrl as PeminjamanController
    participant Svc as PeminjamanService
    participant AsetRepo as AsetRepository (JDBC)
    participant Jadwal as JadwalPeminjaman
    participant PjmRepo as PeminjamanRepository (JDBC)
    participant Advice as GlobalExceptionHandler

    Klien->>Ctrl: POST /api/peminjaman (PeminjamanRequest)
    activate Ctrl
    Ctrl->>Svc: ajukan(req)
    activate Svc
    Svc->>AsetRepo: cariByKode(req.asetKode())
    AsetRepo-->>Svc: Optional~Aset~
    Svc->>PjmRepo: semua()
    PjmRepo-->>Svc: List~Peminjaman~
    Svc->>Jadwal: ajukan(baru)
    activate Jadwal
    alt Bentrok jadwal / Kuota habis
        Jadwal-->>Svc: throw PeminjamanBentrokException / KuotaHabisException
        Svc-->>Advice: propagasi exception
        Advice-->>Klien: 409 Conflict / 400 Bad Request (KesalahanApi)
    else Valid dan tidak bentrok
        Jadwal-->>Svc: ditambahkan ke jadwal
        deactivate Jadwal
        Svc->>PjmRepo: simpan(baru)
        PjmRepo-->>Svc: tersimpan di PostgreSQL
        Svc-->>Ctrl: PeminjamanResponse (DIAJUKAN)
        deactivate Svc
        Ctrl-->>Klien: 201 Created + PeminjamanResponse
    end
    deactivate Ctrl
```
