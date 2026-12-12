package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class AsetFactoryTest {

    @Test
    void laptopMenyimpanSpesifikasiSesuaiUrutanAtribut() {
        Laptop laptop = (Laptop) AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5/16GB", "INV-1");
        assertThat(laptop.getSpesifikasi()).isEqualTo("i5/16GB");
        assertThat(laptop.getNomorInventaris()).isEqualTo("INV-1");
    }

    @Test
    void jenisNullDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "R-1", "Aula", "10"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void kapasitasNolDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void kapasitasBukanAngkaDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "sepuluh"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void atributBerlebihDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "10", "20"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void tingkatRisikoTidakDikenalDitolak() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", "EKSTREM"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}