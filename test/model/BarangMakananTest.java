package model;

// [AI] Dibantu Claude: kerangka kasus uji nilai batas (stok = minimum, kedaluwarsa hari ini) dan keadaan gagal.

import static org.junit.jupiter.api.Assertions.*;

import eksepsi.StokTidakCukupException;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BarangMakananTest {
    private static final Kategori KAT = new Kategori(1, "Uji");
    private static final Pemasok PEM = new Pemasok(1, "Pemasok Uji", null, null);

    private BarangMakanan makanan(int stok, int minimum, LocalDate kedaluwarsa) {
        return new BarangMakanan("BRG-UJI", "Barang Uji", 5000, stok, minimum, KAT, PEM, kedaluwarsa);
    }

    @Test
    @DisplayName("Stok tepat sama dengan minimum sudah menipis")
    void stokSamaDenganMinimumMenipis() {
        assertTrue(makanan(5, 5, LocalDate.now().plusDays(30)).stokMenipis());
    }

    @Test
    @DisplayName("Stok satu di atas minimum belum menipis")
    void stokDiAtasMinimumBelumMenipis() {
        assertFalse(makanan(6, 5, LocalDate.now().plusDays(30)).stokMenipis());
    }

    @Test
    @DisplayName("Stok satu di bawah minimum menipis")
    void stokDiBawahMinimumMenipis() {
        assertTrue(makanan(4, 5, LocalDate.now().plusDays(30)).stokMenipis());
    }

    @Test
    @DisplayName("Tanggal kedaluwarsa hari ini sudah dianggap kedaluwarsa")
    void kedaluwarsaHariIni() {
        LocalDate hariIni = LocalDate.of(2026, 11, 21);
        assertTrue(makanan(10, 5, hariIni).sudahKedaluwarsa(hariIni));
    }

    @Test
    @DisplayName("Sehari sebelum tanggal kedaluwarsa belum kedaluwarsa")
    void kedaluwarsaKemarinBelum() {
        LocalDate tgl = LocalDate.of(2026, 11, 21);
        assertFalse(makanan(10, 5, tgl).sudahKedaluwarsa(tgl.minusDays(1)));
    }

    @Test
    @DisplayName("Sehari sesudah tanggal kedaluwarsa sudah kedaluwarsa")
    void kedaluwarsaBesok() {
        LocalDate tgl = LocalDate.of(2026, 11, 21);
        assertTrue(makanan(10, 5, tgl).sudahKedaluwarsa(tgl.plusDays(1)));
    }

    @Test
    @DisplayName("Stok nol tidak siap dijual walau belum kedaluwarsa")
    void stokNolTidakSiap() {
        assertFalse(makanan(0, 5, LocalDate.now().plusDays(30)).siapDijual());
    }

    @Test
    @DisplayName("Makanan berstok dan belum kedaluwarsa siap dijual")
    void makananSiapDijual() {
        assertTrue(makanan(1, 5, LocalDate.now().plusDays(30)).siapDijual());
    }

    @Test
    @DisplayName("Makanan kedaluwarsa tidak siap dijual walau stok banyak")
    void makananKedaluwarsaTidakSiap() {
        assertFalse(makanan(100, 5, LocalDate.now().minusDays(1)).siapDijual());
    }

    @Test
    @DisplayName("Mengurangi stok melebihi persediaan ditolak dan stok tidak berubah")
    void kurangiStokMelebihiPersediaan() {
        BarangMakanan b = makanan(5, 2, LocalDate.now().plusDays(30));
        assertThrows(StokTidakCukupException.class, () -> b.kurangiStok(6));
        assertEquals(5, b.getStok());
    }

    @Test
    @DisplayName("Mengurangi stok tepat sebanyak persediaan berhasil dan stok menjadi nol")
    void kurangiStokTepatHabis() throws Exception {
        BarangMakanan b = makanan(5, 2, LocalDate.now().plusDays(30));
        b.kurangiStok(5);
        assertEquals(0, b.getStok());
    }

    @Test
    @DisplayName("BarangUmum tidak memiliki kemampuan kedaluwarsa")
    void umumTidakBisaKedaluwarsa() {
        Object sabun = new BarangUmum("BRG-012", "Sabun", 4000, 60, 20, KAT, PEM);
        assertFalse(sabun instanceof BisaKedaluwarsa);
    }

    @Test
    @DisplayName("BarangUmum siap dijual selama stok lebih dari nol")
    void umumSiapSelamaAdaStok() {
        assertTrue(new BarangUmum("BRG-012", "Sabun", 4000, 1, 20, KAT, PEM).siapDijual());
        assertFalse(new BarangUmum("BRG-012", "Sabun", 4000, 0, 20, KAT, PEM).siapDijual());
    }
}
