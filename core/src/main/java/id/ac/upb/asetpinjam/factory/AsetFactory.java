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
        return switch (jenis) {
            case RUANG -> {
                periksaJumlah(jenis, atribut, 1);
                yield new Ruang(kode, nama, bacaKapasitas(atribut[0]));
            }
            case LAPTOP -> {
                periksaJumlah(jenis, atribut, 2);
                yield new Laptop(kode, nama, atribut[0], atribut[1]);
            }
            case ALAT_LAB -> {
                periksaJumlah(jenis, atribut, 2);
                yield new AlatLab(kode, nama, atribut[0], bacaRisiko(atribut[1]));
            }
        };
    }

    private static void periksaJumlah(JenisAset jenis, String[] atribut, int jumlah) {
        if (atribut == null || atribut.length != jumlah) {
            throw new IllegalArgumentException("Jenis " + jenis + " membutuhkan " + jumlah + " atribut");
        }
    }

    private static int bacaKapasitas(String nilai) {
        try {
            return Integer.parseInt(nilai);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas harus berupa angka: " + nilai, e);
        }
    }

    private static TingkatRisiko bacaRisiko(String nilai) {
        for (TingkatRisiko risiko : TingkatRisiko.values()) {
            if (risiko.name().equals(nilai)) {
                return risiko;
            }
        }
        throw new IllegalArgumentException("Tingkat risiko tidak dikenal: " + nilai);
    }
}