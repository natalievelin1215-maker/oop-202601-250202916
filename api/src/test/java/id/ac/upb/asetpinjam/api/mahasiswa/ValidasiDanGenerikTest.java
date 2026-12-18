package id.ac.upb.asetpinjam.api.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.upb.asetpinjam.api.common.HasilHalaman;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tes keputusan A-11 (validasi bergantung jenis) dan komponen generik HasilHalaman.
 */
@Tag("week13")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ValidasiDanGenerikTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void hasilHalamanMemotongDaftarSecaraGenerik() {
        List<String> data = List.of("A", "B", "C", "D", "E");
        HasilHalaman<String> halamanPertama = HasilHalaman.dariDaftar(data, 0, 2);
        HasilHalaman<String> halamanTerakhir = HasilHalaman.dariDaftar(data, 2, 2);
        HasilHalaman<String> diLuarBatas = HasilHalaman.dariDaftar(data, 5, 2);

        assertThat(halamanPertama.isi()).containsExactly("A", "B");
        assertThat(halamanPertama.totalElemen()).isEqualTo(5);
        assertThat(halamanPertama.totalHalaman()).isEqualTo(3);
        assertThat(halamanTerakhir.isi()).containsExactly("E");
        assertThat(diLuarBatas.isi()).isEmpty();
    }

    @Test
    void hasilHalamanMenolakParameterTidakValid() {
        assertThatThrownBy(() -> HasilHalaman.dariDaftar(List.of("A"), -1, 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> HasilHalaman.dariDaftar(List.of("A"), 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void endpointHalamanMengembalikanDataTerpaginasi() throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"R-1\",\"nama\":\"A\",\"kapasitas\":10}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"R-2\",\"nama\":\"B\",\"kapasitas\":20}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"R-3\",\"nama\":\"C\",\"kapasitas\":30}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/aset/halaman?halaman=1&ukuran=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isi", hasSize(1)))
                .andExpect(jsonPath("$.isi[0].kode").value("R-3"))
                .andExpect(jsonPath("$.totalElemen").value(3))
                .andExpect(jsonPath("$.totalHalaman").value(2));
    }

    @Test
    void atributKhususJenisLainBolehNullTetapiWajibUntukJenisnyaA11() throws Exception {
        // LAPTOP tanpa kapasitas harus lolos (A-11)
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"LAPTOP\",\"kode\":\"L-1\",\"nama\":\"Laptop\",\"spesifikasi\":\"i5\",\"nomorInventaris\":\"INV-1\"}"))
                .andExpect(status().isCreated());

        // LAPTOP tanpa spesifikasi ditolak aturan domain dengan HTTP 400 berbentuk KesalahanApi
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"LAPTOP\",\"kode\":\"L-2\",\"nama\":\"Laptop\",\"nomorInventaris\":\"INV-2\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.pesan").exists());
    }
}
