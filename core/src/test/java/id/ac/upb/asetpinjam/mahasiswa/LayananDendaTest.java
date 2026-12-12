package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Laptop;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class LayananDendaTest {

    private final Aset laptop = new Laptop("L-1", "Laptop", "i5", "INV-1");

    @Test
    void asetDanHariDiteruskanKeStrategi() {
        LayananDenda layanan = new LayananDenda((aset, hari) -> {
            assertThat(aset).isSameAs(laptop);
            return hari * 100L;
        });
        assertThat(layanan.hitung(laptop, 3)).isEqualTo(300L);
    }

    @Test
    void aturanNullDitolak() {
        assertThatThrownBy(() -> new LayananDenda(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dendaFlatLaptopDuaKaliTarif() {
        long harapan = 3L * 2 * Varian.aktif().dendaPerHari;
        assertThat(new LayananDenda(new DendaFlat()).hitung(laptop, 3)).isEqualTo(harapan);
    }

    @Test
    void dendaProgresifLebihMahalDariFlatPadaHariKe30() {
        long flat = new LayananDenda(new DendaFlat()).hitung(laptop, 30);
        long progresif = new LayananDenda(new DendaProgresif()).hitung(laptop, 30);
        assertThat(progresif).isGreaterThan(flat);
    }
}