package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Penyimpanan peminjaman di memori untuk pengujian tanpa database. */
@Repository
public class InMemoryPeminjamanRepository implements PeminjamanRepository {

    private final Map<String, Peminjaman> data = new ConcurrentHashMap<>();

    @Override
    public void simpan(Peminjaman peminjaman) {
        data.put(peminjaman.getId(), peminjaman);
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Peminjaman> semua() {
        return data.values().stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai))
                .toList();
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        Peminjaman ada = data.get(id);
        if (ada == null) {
            return false;
        }
        ada.setStatusDariPenyimpanan(status);
        return true;
    }
}
