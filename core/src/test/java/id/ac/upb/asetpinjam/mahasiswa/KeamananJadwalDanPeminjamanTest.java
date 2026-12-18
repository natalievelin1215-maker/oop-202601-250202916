package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk menjaga konsistensi state jadwal dan transisi status akhir peminjaman.
 */
@Tag("week10")
class KeamananJadwalDanPeminjamanTest {

    @Test
    void ajukanGagalKuotaTidakMenambahJadwal() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam peminjam = peminjam("P-1");
        for (int i = 1; i <= kuota; i++) {
            Peminjaman aktif = pinjam("a" + i, peminjam, laptop("L-" + i), 8, 9);
            aktif.ubahStatus(StatusPeminjaman.DISETUJUI);
            jadwal.tambah(aktif);
        }

        Peminjaman ditolak = pinjam("lebih", peminjam, laptop("L-EXTRA"), 10, 11);
        assertThatThrownBy(() -> jadwal.ajukan(ditolak))
                .isInstanceOf(KuotaHabisException.class);
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota);
    }

    @Test
    void hapusLaluAjukanUlangSlotSamaBerhasil() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.ajukan(pinjam("PJM-1", peminjam("P1"), ruang("R-1"), 9, 11));

        assertThat(jadwal.hapus("PJM-1")).isTrue();
        assertThatCode(() -> jadwal.ajukan(pinjam("PJM-2", peminjam("P2"), ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).extracting(Peminjaman::getId).containsExactly("PJM-2");
    }

    @Test
    void ubahStatusGagalPadaStatusAkhirTidakMengubahStatus() {
        Peminjaman selesai = pinjam("PJM-3", peminjam("P1"), ruang("R-1"), 9, 11);
        selesai.ubahStatus(StatusPeminjaman.DISETUJUI);
        selesai.ubahStatus(StatusPeminjaman.DIPINJAM);
        selesai.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);

        assertThatThrownBy(() -> selesai.ubahStatus(StatusPeminjaman.DIPINJAM))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(selesai.getStatus()).isEqualTo(StatusPeminjaman.DIKEMBALIKAN);
    }
}
