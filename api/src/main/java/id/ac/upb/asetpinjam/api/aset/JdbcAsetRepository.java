package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

/**
 * Minggu 14: implementasi JDBC untuk AsetRepository memakai JdbcAsetDAO dari modul core.
 * Aktif secara default (asetpinjam.penyimpanan=jdbc); profil test memakai penyimpanan in-memory.
 */
@Repository
@Primary
@ConditionalOnProperty(name = "asetpinjam.penyimpanan", havingValue = "jdbc", matchIfMissing = true)
public class JdbcAsetRepository implements AsetRepository {

    private final JdbcAsetDAO dao;

    public JdbcAsetRepository() {
        this(Koneksi::baru);
    }

    public JdbcAsetRepository(Supplier<Connection> sumberKoneksi) {
        this.dao = new JdbcAsetDAO(sumberKoneksi);
    }

    @Override
    public void simpan(Aset aset) {
        if (dao.cariByKode(aset.getKode()).isPresent()) {
            dao.perbarui(aset);
        } else {
            dao.simpan(aset);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return dao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return dao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return dao.hapus(kode);
    }
}
