package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/** Badan permintaan untuk mengajukan peminjaman aset. */
public record PeminjamanRequest(
        @NotBlank(message = "ID peminjaman tidak boleh kosong")
        @Size(max = 40, message = "ID peminjaman maksimal 40 karakter")
        String id,

        @NotBlank(message = "ID peminjam tidak boleh kosong")
        @Size(max = 30, message = "ID peminjam maksimal 30 karakter")
        String peminjamId,

        @NotBlank(message = "Nama peminjam tidak boleh kosong")
        @Size(max = 100, message = "Nama peminjam maksimal 100 karakter")
        String peminjamNama,

        @NotBlank(message = "Kode aset tidak boleh kosong")
        @Size(max = 30, message = "Kode aset maksimal 30 karakter")
        String asetKode,

        @NotNull(message = "Waktu mulai wajib diisi")
        LocalDateTime mulai,

        @NotNull(message = "Waktu selesai wajib diisi")
        LocalDateTime selesai) {
}
