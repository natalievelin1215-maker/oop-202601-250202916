package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes keputusan batas waktu bentrok (A-01 di docs/asumsi.md).
 *
 * <p>Keputusan: peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama TIDAK bentrok
 * (menggunakan interval setengah-terbuka [mulai, selesai)).
 */
@Tag("week7")
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulai() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman berikutnya = pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13);

        assertThat(jadwal.bentrok(berikutnya)).isFalse();
    }

    @Test
    void mulaiSamaDenganSelesaiUrutanTerbalik() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 11, 13));
        Peminjaman sebelumnya = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);

        assertThat(jadwal.bentrok(sebelumnya)).isFalse();
    }
}
