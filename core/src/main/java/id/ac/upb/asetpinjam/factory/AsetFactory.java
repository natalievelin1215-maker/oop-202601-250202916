package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * TODO minggu 10: buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut aset tidak boleh null");
        }
        return switch (jenis) {
            case RUANG -> buatRuang(kode, nama, atribut);
            case LAPTOP -> buatLaptop(kode, nama, atribut);
            case ALAT_LAB -> buatAlatLab(kode, nama, atribut);
        };
    }

    private static Ruang buatRuang(String kode, String nama, String[] atribut) {
        periksaJumlahAtribut(JenisAset.RUANG, atribut, 1);
        int kapasitas = parseKapasitas(atribut[0]);
        return new Ruang(kode, nama, kapasitas);
    }

    private static Laptop buatLaptop(String kode, String nama, String[] atribut) {
        periksaJumlahAtribut(JenisAset.LAPTOP, atribut, 2);
        return new Laptop(kode, nama, atribut[0], atribut[1]);
    }

    private static AlatLab buatAlatLab(String kode, String nama, String[] atribut) {
        periksaJumlahAtribut(JenisAset.ALAT_LAB, atribut, 2);
        TingkatRisiko risiko = parseTingkatRisiko(atribut[1]);
        return new AlatLab(kode, nama, atribut[0], risiko);
    }

    private static void periksaJumlahAtribut(JenisAset jenis, String[] atribut, int diharapkan) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException(
                    "Jumlah atribut untuk " + jenis + " harus " + diharapkan + ", diterima " + atribut.length);
        }
    }

    private static int parseKapasitas(String teks) {
        if (teks == null || teks.isBlank()) {
            throw new IllegalArgumentException("Kapasitas ruang tidak boleh kosong");
        }
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas ruang tidak valid: " + teks, e);
        }
    }

    private static TingkatRisiko parseTingkatRisiko(String teks) {
        if (teks == null || teks.isBlank()) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh kosong");
        }
        try {
            return TingkatRisiko.valueOf(teks.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak dikenal: " + teks, e);
        }
    }
}
