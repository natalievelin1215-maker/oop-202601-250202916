package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;

/** Bentuk JSON respons untuk transaksi peminjaman. */
public record PeminjamanResponse(
        String id,
        String peminjamId,
        String peminjamNama,
        String asetKode,
        LocalDateTime mulai,
        LocalDateTime selesai,
        StatusPeminjaman status,
        long denda) {

    public static PeminjamanResponse dari(Peminjaman p) {
        return dari(p, 0L);
    }

    public static PeminjamanResponse dari(Peminjaman p, long denda) {
        return new PeminjamanResponse(
                p.getId(),
                p.getPeminjam().id(),
                p.getPeminjam().nama(),
                p.getAset().getKode(),
                p.getMulai(),
                p.getSelesai(),
                p.getStatus(),
                denda);
    }
}
