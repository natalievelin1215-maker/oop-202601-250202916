package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 14: layanan peminjaman yang mengoordinasikan JadwalPeminjaman, PeminjamanRepository,
 * AsetRepository, dan LayananDenda (AturanDenda).
 */
@Service
public class PeminjamanService {

    private final AsetRepository asetRepository;
    private final PeminjamanRepository peminjamanRepository;

    public PeminjamanService(AsetRepository asetRepository, PeminjamanRepository peminjamanRepository) {
        this.asetRepository = asetRepository;
        this.peminjamanRepository = peminjamanRepository;
    }

    public PeminjamanResponse ajukan(PeminjamanRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("Permintaan peminjaman tidak boleh null");
        }
        Aset aset = asetRepository.cariByKode(req.asetKode())
                .orElseThrow(() -> new AsetTidakDitemukanException(req.asetKode()));
        if (aset.getStatus() == StatusAset.RUSAK || aset.getKondisi() == Kondisi.RUSAK_BERAT) {
            throw new IllegalArgumentException("Aset dalam kondisi rusak dan tidak dapat dipinjam: " + aset.getKode());
        }
        if (peminjamanRepository.cariById(req.id()).isPresent()) {
            throw new IllegalArgumentException("ID peminjaman sudah ada: " + req.id());
        }

        Peminjaman baru = new Peminjaman(
                req.id(),
                new Peminjam(req.peminjamId(), req.peminjamNama()),
                aset,
                req.mulai(),
                req.selesai());

        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        for (Peminjaman ada : peminjamanRepository.semua()) {
            jadwal.tambah(ada);
        }
        jadwal.ajukan(baru);

        peminjamanRepository.simpan(baru);
        return PeminjamanResponse.dari(baru);
    }

    public List<PeminjamanResponse> semua() {
        return peminjamanRepository.semua().stream()
                .map(PeminjamanResponse::dari)
                .toList();
    }

    public PeminjamanResponse cari(String id) {
        return PeminjamanResponse.dari(muatPeminjaman(id));
    }

    public PeminjamanResponse setujui(String id) {
        Peminjaman p = muatPeminjaman(id);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public PeminjamanResponse tolak(String id) {
        Peminjaman p = muatPeminjaman(id);
        p.ubahStatus(StatusPeminjaman.DITOLAK);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public PeminjamanResponse batalkan(String id) {
        Peminjaman p = muatPeminjaman(id);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public PeminjamanResponse pinjam(String id) {
        Peminjaman p = muatPeminjaman(id);
        Aset aset = p.getAset();
        if (!aset.bisaDipinjam()) {
            throw new IllegalArgumentException(
                    "Aset tidak siap diserahterimakan (rusak berat atau tidak tersedia): " + aset.getKode());
        }
        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        aset.setStatus(StatusAset.DIPINJAM);
        asetRepository.simpan(aset);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public PeminjamanResponse kembalikan(String id, PengembalianRequest req) {
        Peminjaman p = muatPeminjaman(id);
        int hariTerlambat = tentukanHariTerlambat(p.getSelesai(), req);

        if (hariTerlambat > 0 && p.getStatus() == StatusPeminjaman.DIPINJAM) {
            p.ubahStatus(StatusPeminjaman.TERLAMBAT);
        }
        p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);

        AturanDenda aturan = req != null && "PROGRESIF".equalsIgnoreCase(req.strategiDenda())
                ? new DendaProgresif()
                : new DendaFlat();
        long denda = new LayananDenda(aturan).hitung(p.getAset(), hariTerlambat);

        Aset aset = p.getAset();
        if (req != null && req.kondisiKembali() != null) {
            aset.setKondisi(req.kondisiKembali());
        }
        aset.setStatus(aset.getKondisi() == Kondisi.RUSAK_BERAT ? StatusAset.RUSAK : StatusAset.TERSEDIA);
        asetRepository.simpan(aset);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());

        return PeminjamanResponse.dari(p, denda);
    }

    /** Sesuai A-02 (docs/asumsi.md): pembulatan ke atas per 24 jam keterlambatan. */
    public static int hitungHariTerlambat(LocalDateTime selesai, LocalDateTime waktuKembali) {
        if (selesai == null || waktuKembali == null) {
            throw new IllegalArgumentException("Waktu selesai dan waktu kembali tidak boleh null");
        }
        if (!waktuKembali.isAfter(selesai)) {
            return 0;
        }
        long menitTerlambat = Duration.between(selesai, waktuKembali).toMinutes();
        return (int) ((menitTerlambat + 1439) / 1440);
    }

    private Peminjaman muatPeminjaman(String id) {
        return peminjamanRepository.cariById(id)
                .orElseThrow(() -> new PeminjamanTidakDitemukanException(id));
    }

    private static int tentukanHariTerlambat(LocalDateTime selesai, PengembalianRequest req) {
        if (req != null && req.hariTerlambat() != null) {
            if (req.hariTerlambat() < 0) {
                throw new IllegalArgumentException("Hari terlambat tidak boleh negatif");
            }
            return req.hariTerlambat();
        }
        if (req != null && req.waktuKembali() != null) {
            return hitungHariTerlambat(selesai, req.waktuKembali());
        }
        return hitungHariTerlambat(selesai, LocalDateTime.now());
    }
}
