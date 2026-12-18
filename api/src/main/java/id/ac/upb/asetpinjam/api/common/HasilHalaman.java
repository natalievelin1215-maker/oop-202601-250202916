package id.ac.upb.asetpinjam.api.common;

import java.util.List;

/**
 * Pembungkus hasil halaman generik untuk memotong daftar data menjadi halaman terstruktur
 * tanpa menduplikasi logika paginasi per tipe DTO.
 */
public record HasilHalaman<T>(
        List<T> isi,
        int halaman,
        int ukuran,
        long totalElemen,
        int totalHalaman) {

    public static <T> HasilHalaman<T> dariDaftar(List<T> semua, int halaman, int ukuran) {
        if (semua == null) {
            throw new IllegalArgumentException("Daftar data tidak boleh null");
        }
        if (halaman < 0) {
            throw new IllegalArgumentException("Nomor halaman tidak boleh negatif");
        }
        if (ukuran <= 0) {
            throw new IllegalArgumentException("Ukuran halaman harus lebih dari 0");
        }
        long totalElemen = semua.size();
        int totalHalaman = totalElemen == 0 ? 0 : (int) Math.ceil((double) totalElemen / ukuran);
        int awal = halaman * ukuran;
        if (awal >= semua.size()) {
            return new HasilHalaman<>(List.of(), halaman, ukuran, totalElemen, totalHalaman);
        }
        int akhir = Math.min(awal + ukuran, semua.size());
        return new HasilHalaman<>(List.copyOf(semua.subList(awal, akhir)), halaman, ukuran, totalElemen, totalHalaman);
    }
}
