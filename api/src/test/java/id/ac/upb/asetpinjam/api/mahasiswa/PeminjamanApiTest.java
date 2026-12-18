package id.ac.upb.asetpinjam.api.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.upb.asetpinjam.api.aset.JdbcAsetRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanService;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Ruang;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tes alur peminjaman terintegrasi (ajukan, setujui, pinjam, kembalikan),
 * keputusan A-02/A-04/A-05, serta delegasi JdbcAsetRepository.
 */
@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PeminjamanApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void siklusPeminjamanSampaiPengembalianDenganDendaProgresifBerhasil() throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"R-14\",\"nama\":\"Ruang Rapat\",\"kapasitas\":20}"))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-14",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Budi",
                                  "asetKode":"R-14",
                                  "mulai":"2026-12-01T09:00:00",
                                  "selesai":"2026-12-01T11:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"));

        mvc.perform(post("/api/peminjaman/PJ-14/setujui"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"));

        mvc.perform(post("/api/peminjaman/PJ-14/pinjam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        mvc.perform(get("/api/aset/R-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        long ekspektasiDenda = new Ruang("R-14", "Ruang Rapat", 20).hitungDenda(30);
        mvc.perform(post("/api/peminjaman/PJ-14/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hariTerlambat\":30,\"strategiDenda\":\"PROGRESIF\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.denda").value(org.hamcrest.Matchers.greaterThan((int) ekspektasiDenda)));

        mvc.perform(get("/api/aset/R-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TERSEDIA"));
    }

    @Test
    void pengajuanBentrokMengembalikan409() throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"R-14B\",\"nama\":\"Aula\",\"kapasitas\":50}"))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-1",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Budi",
                                  "asetKode":"R-14B",
                                  "mulai":"2026-12-01T09:00:00",
                                  "selesai":"2026-12-01T11:00:00"
                                }
                                """))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-2",
                                  "peminjamId":"P-02",
                                  "peminjamNama":"Ani",
                                  "asetKode":"R-14B",
                                  "mulai":"2026-12-01T10:00:00",
                                  "selesai":"2026-12-01T12:00:00"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void pembulatanKeterlambatanSatuMenitDanDuaPuluhLimaJamA02() {
        LocalDateTime selesai = LocalDateTime.of(2026, 12, 1, 11, 0);
        assertThat(PeminjamanService.hitungHariTerlambat(selesai, selesai)).isZero();
        assertThat(PeminjamanService.hitungHariTerlambat(selesai, selesai.plusMinutes(1))).isEqualTo(1);
        assertThat(PeminjamanService.hitungHariTerlambat(selesai, selesai.plusHours(24))).isEqualTo(1);
        assertThat(PeminjamanService.hitungHariTerlambat(selesai, selesai.plusHours(25))).isEqualTo(2);
    }

    @Test
    void pengembalianDenganKondisiRusakBeratMengubahStatusAsetA04() throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"LAPTOP\",\"kode\":\"L-14\",\"nama\":\"Laptop\",\"spesifikasi\":\"i5\",\"nomorInventaris\":\"INV-14\"}"))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-L14",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Budi",
                                  "asetKode":"L-14",
                                  "mulai":"2026-12-01T09:00:00",
                                  "selesai":"2026-12-01T11:00:00"
                                }
                                """))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/peminjaman/PJ-L14/setujui")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-L14/pinjam")).andExpect(status().isOk());

        long tarifLaptop = Varian.aktif().dendaPerHari * 2L;
        mvc.perform(post("/api/peminjaman/PJ-L14/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"waktuKembali\":\"2026-12-01T11:05:00\",\"kondisiKembali\":\"RUSAK_BERAT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.denda").value((int) tarifLaptop));

        mvc.perform(get("/api/aset/L-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RUSAK"))
                .andExpect(jsonPath("$.kondisi").value("RUSAK_BERAT"));
    }

    @Test
    void serahTerimaDitolakBilaAsetRusakBeratSebelumPinjamA05() throws Exception {
        mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"R-RUSAK\",\"nama\":\"Ruang\",\"kapasitas\":10}"))
                .andExpect(status().isCreated());

        // Pinjam dulu dengan PJ-A lalu kembalikan dalam kondisi RUSAK_BERAT setelah PJ-B disetujui
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-A",
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Budi",
                                  "asetKode":"R-RUSAK",
                                  "mulai":"2026-12-01T08:00:00",
                                  "selesai":"2026-12-01T09:00:00"
                                }
                                """))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman/PJ-A/setujui")).andExpect(status().isOk());
        mvc.perform(post("/api/peminjaman/PJ-A/pinjam")).andExpect(status().isOk());

        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id":"PJ-B",
                                  "peminjamId":"P-02",
                                  "peminjamNama":"Ani",
                                  "asetKode":"R-RUSAK",
                                  "mulai":"2026-12-01T10:00:00",
                                  "selesai":"2026-12-01T12:00:00"
                                }
                                """))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman/PJ-B/setujui")).andExpect(status().isOk());

        mvc.perform(post("/api/peminjaman/PJ-A/kembalikan").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"hariTerlambat\":0,\"kondisiKembali\":\"RUSAK_BERAT\"}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/peminjaman/PJ-B/pinjam"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.pesan").exists());
    }

    @Test
    void jdbcAsetRepositoryMemanggilDaoUntukInsertDanUpdate() {
        AtomicReference<String> sqlTerakhir = new AtomicReference<>();
        ResultSet rsKosong = (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[] {ResultSet.class},
                (p, m, a) -> "next".equals(m.getName()) ? false : null);
        PreparedStatement ps = (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[] {PreparedStatement.class},
                (p, m, a) -> switch (m.getName()) {
                    case "executeQuery" -> rsKosong;
                    case "executeUpdate" -> 1;
                    default -> null;
                });
        Connection conn = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class},
                (p, m, a) -> {
                    if ("prepareStatement".equals(m.getName())) {
                        sqlTerakhir.set((String) a[0]);
                        return ps;
                    }
                    return null;
                });

        JdbcAsetRepository repo = new JdbcAsetRepository(() -> conn);
        Aset r = new Ruang("R-99", "Aula Baru", 40);
        repo.simpan(r);
        assertThat(sqlTerakhir.get()).startsWith("INSERT INTO aset");
    }
}
