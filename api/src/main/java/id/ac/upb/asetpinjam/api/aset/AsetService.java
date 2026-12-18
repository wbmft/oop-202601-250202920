package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Membuat aset dari permintaan lalu menyimpannya.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("Jenis aset wajib diisi");
        }
        if (permintaan.kode() != null && repository.cariByKode(permintaan.kode()).isPresent()) {
            throw new AsetSudahAdaException(permintaan.kode());
        }
        Aset aset = switch (permintaan.jenis()) {
            case RUANG -> {
                if (permintaan.kapasitas() == null) {
                    throw new IllegalArgumentException("Kapasitas wajib diisi untuk jenis RUANG");
                }
                yield AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(),
                        String.valueOf(permintaan.kapasitas()));
            }
            case LAPTOP -> AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(),
                    permintaan.spesifikasi(), permintaan.nomorInventaris());
            case ALAT_LAB -> AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(),
                    permintaan.laboratorium(), permintaan.tingkatRisiko());
        };
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(kode)
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }
}