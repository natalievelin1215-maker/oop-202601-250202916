package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk Factory, Strategy (LayananDenda), dan keputusan A-08 (DendaProgresif).
 */
@Tag("week10")
class PatternDanStrategiTest {

    @Test
    void factoryMenolakKapasitasRuangNolAtauNegatif() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-0", "Ruang Nol", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Ruang Negatif", "-5"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakAtributBerlebihUntukSemuaJenis() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "20", "ekstra"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5", "INV-1", "ekstra"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Mikroskop", "Lab Bio", "SEDANG", "ekstra"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMenolakAsetNullDanHariNegatif() {
        LayananDenda layanan = new LayananDenda(new DendaFlat());
        assertThatThrownBy(() -> layanan.hitung(null, 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> layanan.hitung(ruang("R-1"), -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaDapatMenggantiStrategiDanMembuktikanBatasHariKetujuhA08() {
        Aset alat = new AlatLab("T-1", "Osiloskop", "Lab Elektro", TingkatRisiko.SEDANG);
        LayananDenda layananFlat = new LayananDenda(new DendaFlat());
        LayananDenda layananProgresif = new LayananDenda(new DendaProgresif());

        // Sesuai keputusan A-08 di docs/asumsi.md: hari 1-7 masih sama dengan flat, hari ke-8 mulai ada tambahan 50%
        assertThat(layananProgresif.hitung(alat, 7)).isEqualTo(layananFlat.hitung(alat, 7));
        long flatHari8 = layananFlat.hitung(alat, 8);
        long tarifHarian = alat.hitungDenda(1);
        assertThat(layananProgresif.hitung(alat, 8)).isEqualTo(flatHari8 + (tarifHarian / 2));
    }
}
