package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import java.time.LocalDateTime;

/** Badan permintaan opsional saat pengembalian aset. */
public record PengembalianRequest(
        Integer hariTerlambat,
        LocalDateTime waktuKembali,
        String strategiDenda,
        Kondisi kondisiKembali) {
}
