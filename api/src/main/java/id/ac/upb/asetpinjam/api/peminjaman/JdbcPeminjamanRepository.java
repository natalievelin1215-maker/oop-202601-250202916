package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

/**
 * Minggu 14: implementasi JDBC untuk PeminjamanRepository memakai JdbcPeminjamanDAO dari modul core.
 */
@Repository
@Primary
@ConditionalOnProperty(name = "asetpinjam.penyimpanan", havingValue = "jdbc", matchIfMissing = true)
public class JdbcPeminjamanRepository implements PeminjamanRepository {

    private record BarisPeminjaman(
            String id,
            String peminjamId,
            String peminjamNama,
            String asetKode,
            LocalDateTime mulai,
            LocalDateTime selesai,
            StatusPeminjaman status) {
    }

    private final Supplier<Connection> sumberKoneksi;
    private final AsetRepository asetRepository;
    private final JdbcPeminjamanDAO dao;

    public JdbcPeminjamanRepository(AsetRepository asetRepository) {
        this(Koneksi::baru, asetRepository, new JdbcAsetDAO(Koneksi::baru));
    }

    public JdbcPeminjamanRepository(
            Supplier<Connection> sumberKoneksi, AsetRepository asetRepository, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetRepository = asetRepository;
        this.dao = new JdbcPeminjamanDAO(sumberKoneksi, asetDao);
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        pastikanPeminjamAda(peminjaman.getPeminjam());
        dao.simpan(peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return dao.cariById(id);
    }

    @Override
    public List<Peminjaman> semua() {
        String sql = "SELECT pj.id, pj.peminjam_id, pm.nama AS peminjam_nama, "
                + "pj.aset_kode, pj.mulai, pj.selesai, pj.status "
                + "FROM peminjaman pj "
                + "JOIN peminjam pm ON pm.id = pj.peminjam_id "
                + "ORDER BY pj.mulai";

        List<BarisPeminjaman> baris = new ArrayList<>();
        try (Connection conn = sumberKoneksi.get();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                baris.add(new BarisPeminjaman(
                        rs.getString("id"),
                        rs.getString("peminjam_id"),
                        rs.getString("peminjam_nama"),
                        rs.getString("aset_kode"),
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime(),
                        StatusPeminjaman.valueOf(rs.getString("status"))));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memuat daftar peminjaman", e);
        }

        List<Peminjaman> hasil = new ArrayList<>();
        for (BarisPeminjaman b : baris) {
            Aset aset = asetRepository.cariByKode(b.asetKode())
                    .orElseThrow(() -> new DataAksesException("Aset tidak ditemukan: " + b.asetKode(), null));
            Peminjaman p = new Peminjaman(
                    b.id(), new Peminjam(b.peminjamId(), b.peminjamNama()), aset, b.mulai(), b.selesai());
            p.setStatusDariPenyimpanan(b.status());
            hasil.add(p);
        }
        return List.copyOf(hasil);
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        return dao.perbaruiStatus(id, status);
    }

    private void pastikanPeminjamAda(Peminjam peminjam) {
        String sql = "INSERT INTO peminjam (id, nama) VALUES (?, ?) ON CONFLICT (id) DO NOTHING";
        try (Connection conn = sumberKoneksi.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, peminjam.id());
            ps.setString(2, peminjam.nama());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memastikan data peminjam: " + peminjam.id(), e);
        }
    }
}
