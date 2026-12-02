package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BatasWaktuMinggu09Test {

    private JadwalPeminjaman jadwal;

    @BeforeEach
    void siapkan() {
        jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
    }

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void selesaiSatuMenitSetelahMulaiBentrok() {
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = new Peminjaman("2", peminjam("P2"), ruang("R-1"),
                pinjam("x", peminjam("P2"), ruang("R-1"), 10, 11).getMulai().plusMinutes(59),
                pinjam("x", peminjam("P2"), ruang("R-1"), 12, 13).getMulai());
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        Peminjaman lama = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        lama.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(lama);
        assertThatCode(() -> jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        Peminjaman lama = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        lama.ubahStatus(StatusPeminjaman.DISETUJUI);
        lama.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(lama);
        assertThatCode(() -> jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11)))
                .doesNotThrowAnyException();
    }

    @Test
    void diajukanMenempatiJadwal() {
        jadwal.ajukan(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        assertThatThrownBy(() -> jadwal.ajukan(pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12)))
                .isInstanceOf(PeminjamanBentrokException.class);
    }

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        Peminjam budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            jadwal.tambah(pinjam("k" + i, budi, laptop("L-" + i), 8, 9));
        }
        assertThatCode(() -> jadwal.ajukan(pinjam("lagi", budi, laptop("L-LAGI"), 8, 9)))
                .doesNotThrowAnyException();
    }

    @Test
    void laptopDibatalkanMembebaskanKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        Peminjam budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("k" + i, budi, laptop("L-" + i), 8, 9);
            p.ubahStatus(StatusPeminjaman.DISETUJUI);
            p.ubahStatus(StatusPeminjaman.DIBATALKAN);
            jadwal.tambah(p);
        }
        assertThatCode(() -> jadwal.ajukan(pinjam("lagi", budi, laptop("L-LAGI"), 8, 9)))
                .doesNotThrowAnyException();
    }

    @Test
    void statusAkhirTidakBisaBerpindahLagi() {
        Peminjaman p = pinjam("1", peminjam("P1"), ruang("R-1"), 8, 9);
        p.ubahStatus(StatusPeminjaman.DITOLAK);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DISETUJUI))
                .hasMessageContaining("DITOLAK")
                .hasMessageContaining("DISETUJUI");
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DITOLAK);
    }
}