package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes keputusan aturan ambigu A-07 (docs/asumsi.md):
 * 1. Peminjaman DITOLAK / DIBATALKAN tidak lagi menempati jadwal.
 * 2. Peminjaman berstatus DIAJUKAN belum dihitung dalam kuota laptop.
 */
@Tag("week9")
class AturanStatusJadwalTest {

    @Test
    void peminjamanDitolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman ditolak = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman pengganti = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(pengganti)).isFalse();
        assertThatCode(() -> jadwal.ajukan(pengganti)).doesNotThrowAnyException();
    }

    @Test
    void peminjamanDibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman dibatalkan = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        dibatalkan.ubahStatus(StatusPeminjaman.DISETUJUI);
        dibatalkan.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(dibatalkan);

        Peminjaman pengganti = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(pengganti)).isFalse();
        assertThatCode(() -> jadwal.ajukan(pengganti)).doesNotThrowAnyException();
    }

    @Test
    void statusDiajukanBelumDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam peminjam = peminjam("P1");

        for (int i = 1; i <= kuota; i++) {
            jadwal.ajukan(pinjam("d" + i, peminjam, laptop("L-" + i), 8, 9));
        }

        Peminjaman tambahan = pinjam("d-extra", peminjam, laptop("L-EXTRA"), 8, 9);
        assertThatCode(() -> jadwal.ajukan(tambahan)).doesNotThrowAnyException();
    }
}
