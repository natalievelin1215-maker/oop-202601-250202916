package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Unit test offline untuk memverifikasi kontrak DAO (try-with-resources, pembungkusan SQLException
 * menjadi DataAksesException, dan pemetaan baris lewat AsetFactory) tanpa ketergantungan server DB.
 */
@Tag("week11")
class DaoUnitTest {

    @Test
    void jdbcAsetDaoMembungkusSqlExceptionDanMenutupResource() {
        AtomicBoolean statementTertutup = new AtomicBoolean(false);
        AtomicBoolean koneksiTertutup = new AtomicBoolean(false);

        PreparedStatement ps = (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[] {PreparedStatement.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "executeUpdate" -> throw new SQLException("duplikat primary key");
                    case "close" -> {
                        statementTertutup.set(true);
                        yield null;
                    }
                    default -> null;
                });

        Connection conn = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "prepareStatement" -> ps;
                    case "close" -> {
                        koneksiTertutup.set(true);
                        yield null;
                    }
                    default -> null;
                });

        JdbcAsetDAO dao = new JdbcAsetDAO(() -> conn);
        assertThatThrownBy(() -> dao.simpan(new Ruang("R-1", "Aula", 50)))
                .isInstanceOf(DataAksesException.class)
                .hasCauseInstanceOf(SQLException.class);
        assertThat(statementTertutup).isTrue();
        assertThat(koneksiTertutup).isTrue();
    }

    @Test
    void jdbcAsetDaoMemetakanBarisDanMemulihkanStatusKondisi() {
        AtomicInteger panggilanNext = new AtomicInteger(0);
        ResultSet rs = (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[] {ResultSet.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "next" -> panggilanNext.getAndIncrement() == 0;
                    case "getString" -> switch ((String) args[0]) {
                        case "kode" -> "R-9";
                        case "nama" -> "Ruang Seminar";
                        case "jenis" -> "RUANG";
                        case "status" -> "DIPINJAM";
                        case "kondisi" -> "RUSAK_RINGAN";
                        default -> null;
                    };
                    case "getInt" -> 120;
                    default -> null;
                });

        PreparedStatement ps = (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[] {PreparedStatement.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "executeQuery" -> rs;
                    default -> null;
                });

        Connection conn = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "prepareStatement" -> ps;
                    default -> null;
                });

        JdbcAsetDAO dao = new JdbcAsetDAO(() -> conn);
        Aset hasil = dao.cariByKode("R-9").orElseThrow();

        assertThat(hasil).isInstanceOf(Ruang.class);
        assertThat(((Ruang) hasil).getKapasitas()).isEqualTo(120);
        assertThat(hasil.getStatus()).isEqualTo(StatusAset.DIPINJAM);
        assertThat(hasil.getKondisi()).isEqualTo(Kondisi.RUSAK_RINGAN);
    }

    @Test
    void jdbcPeminjamanDaoMenolakArgumenNull() {
        JdbcAsetDAO asetDao = new JdbcAsetDAO(() -> null);
        JdbcPeminjamanDAO peminjamanDao = new JdbcPeminjamanDAO(() -> null, asetDao);

        assertThatThrownBy(() -> peminjamanDao.simpan(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> peminjamanDao.perbaruiStatus("PJ-1", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(peminjamanDao.perbaruiStatus(null, StatusPeminjaman.DISETUJUI)).isFalse();
    }
}
