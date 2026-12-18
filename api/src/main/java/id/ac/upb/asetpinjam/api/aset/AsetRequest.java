package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Badan permintaan untuk membuat aset. Atribut yang dipakai bergantung pada jenis:
 * RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko.
 *
 * <p>Minggu 13: anotasi validasi Jakarta pada field umum; validasi khusus jenis dan domain
 * dijalankan oleh AsetService + AsetFactory (lihat keputusan A-11 di docs/asumsi.md).
 */
public record AsetRequest(
        @NotNull(message = "Jenis aset wajib diisi")
        JenisAset jenis,

        @NotBlank(message = "Kode aset tidak boleh kosong")
        @Size(max = 30, message = "Kode aset maksimal 30 karakter")
        String kode,

        @NotBlank(message = "Nama aset tidak boleh kosong")
        @Size(max = 100, message = "Nama aset maksimal 100 karakter")
        String nama,

        Integer kapasitas,

        @Size(max = 200, message = "Spesifikasi maksimal 200 karakter")
        String spesifikasi,

        @Size(max = 50, message = "Nomor inventaris maksimal 50 karakter")
        String nomorInventaris,

        @Size(max = 100, message = "Nama laboratorium maksimal 100 karakter")
        String laboratorium,

        @Size(max = 20, message = "Tingkat risiko maksimal 20 karakter")
        String tingkatRisiko) {
}
