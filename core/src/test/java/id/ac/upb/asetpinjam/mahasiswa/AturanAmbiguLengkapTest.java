package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Membuktikan keputusan aturan ambigu A-03, A-04, A-05, dan A-06 di docs/asumsi.md pada modul core.
 */
@Tag("week14")
class AturanAmbiguLengkapTest {

    @Test
    void peminjamSamaBolehMeminjamAsetSamaDuaKaliDiHariSamaJikaTidakBentrokA03() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam p1 = peminjam("P-1");
        Aset r1 = ruang("R-1");

        jadwal.ajukan(pinjam("PJ-1", p1, r1, 8, 10));
        assertThatCode(() -> jadwal.ajukan(pinjam("PJ-2", p1, r1, 13, 15)))
                .doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void asetRusakBeratSaatKembaliTidakBisaDipinjamLagiA04() {
        Aset r1 = ruang("R-1");
        r1.setKondisi(Kondisi.RUSAK_BERAT);
        r1.setStatus(StatusAset.RUSAK);

        assertThat(r1.bisaDipinjam()).isFalse();
    }

    @Test
    void pengajuanDisetujuiBisaDibatalkanJikaAsetRusakBeratA05() {
        Aset r1 = ruang("R-1");
        Peminjaman p = pinjam("PJ-1", peminjam("P-1"), r1, 9, 11);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);

        r1.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(r1.bisaDipinjam()).isFalse();

        assertThatCode(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN)).doesNotThrowAnyException();
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }

    @Test
    void diajukanTidakBolehLangsungDibatalkanTetapiDisetujuiBolehDibatalkanA06() {
        Peminjaman p = pinjam("PJ-1", peminjam("P-1"), ruang("R-1"), 9, 11);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);

        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        assertThatCode(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN)).doesNotThrowAnyException();
    }
}
