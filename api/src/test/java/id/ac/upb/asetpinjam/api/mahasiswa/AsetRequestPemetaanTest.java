package id.ac.upb.asetpinjam.api.mahasiswa;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.upb.asetpinjam.api.aset.AsetRequest;
import id.ac.upb.asetpinjam.api.aset.AsetService;
import id.ac.upb.asetpinjam.api.aset.InMemoryAsetRepository;
import id.ac.upb.asetpinjam.model.JenisAset;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tes keputusan A-10 (docs/asumsi.md): pemetaan AsetRequest ke AsetFactory termasuk atribut null.
 */
@Tag("week12")
@SpringBootTest
@AutoConfigureMockMvc
class AsetRequestPemetaanTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void membuatLaptopDenganFieldJenisLainNullBerhasil() throws Exception {
        String json = """
                {"jenis":"LAPTOP","kode":"L-12M","nama":"Laptop Lab","spesifikasi":"i7/16GB","nomorInventaris":"INV-12M"}
                """;
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kode").value("L-12M"))
                .andExpect(jsonPath("$.jenis").value("LAPTOP"));
    }

    @Test
    void membuatAlatLabDenganFieldJenisLainNullBerhasil() throws Exception {
        String json = """
                {"jenis":"ALAT_LAB","kode":"T-12M","nama":"Osiloskop","laboratorium":"Lab Elektro","tingkatRisiko":"SEDANG"}
                """;
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kode").value("T-12M"))
                .andExpect(jsonPath("$.jenis").value("ALAT_LAB"));
    }

    @Test
    void atributWajibNullPadaAsetRequestDitolakDenganIllegalArgumentException() {
        AsetService service = new AsetService(new InMemoryAsetRepository());
        AsetRequest tanpaJenis = new AsetRequest(null, "X-1", "Aset", 10, null, null, null, null);
        AsetRequest ruangTanpaKapasitas = new AsetRequest(
                JenisAset.RUANG, "R-X", "Ruang", null, null, null, null, null);

        assertThatThrownBy(() -> service.buat(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.buat(tanpaJenis))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.buat(ruangTanpaKapasitas))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
