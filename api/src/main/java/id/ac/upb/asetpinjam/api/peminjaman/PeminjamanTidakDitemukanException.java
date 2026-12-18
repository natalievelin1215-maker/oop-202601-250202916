package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.exception.AsetPinjamException;

/** Minggu 14: exception bila peminjaman dengan id tertentu tidak ditemukan. */
public class PeminjamanTidakDitemukanException extends AsetPinjamException {

    public PeminjamanTidakDitemukanException(String id) {
        super("Peminjaman dengan id " + id + " tidak ditemukan");
    }
}
