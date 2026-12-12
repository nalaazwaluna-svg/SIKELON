package model;

// [AI] Dibantu Claude: uji total nota terhadap angka di sql/data_contoh.sql dan penggabungan baris kembar.

import static org.junit.jupiter.api.Assertions.*;

import aturan.JenisHarga;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PenjualanTest {
    private static final Kategori KAT = new Kategori(1, "Uji");
    private static final Pemasok PEM = new Pemasok(1, "Pemasok Uji", null, null);

    private BarangMakanan makanan(String kode, int harga) {
        return new BarangMakanan(kode, "Barang " + kode, harga, 500, 5, KAT, PEM, LocalDate.now().plusYears(1));
    }

    @Test
    @DisplayName("Nota grosir contoh: 24 air mineral dan 10 Indomie berjumlah 96300")
    void notaGrosirSesuaiDataContoh() {
        Penjualan p = new Penjualan("NT-UJI", LocalDateTime.now(), JenisHarga.GROSIR);
        p.tambahDetail(makanan("BRG-004", 3000), 24);
        p.tambahDetail(makanan("BRG-001", 3500), 10);
        assertEquals(96300, p.total());
    }

    @Test
    @DisplayName("Nota eceran contoh: 3 Indomie dan 2 teh botol berjumlah 20500")
    void notaEcerSesuaiDataContoh() {
        Penjualan p = new Penjualan("NT-UJI", LocalDateTime.now(), JenisHarga.ECER);
        p.tambahDetail(makanan("BRG-001", 3500), 3);
        p.tambahDetail(makanan("BRG-003", 5000), 2);
        assertEquals(20500, p.total());
    }

    @Test
    @DisplayName("Barang yang sama ditambah dua kali digabung jadi satu baris")
    void barangKembarDigabung() {
        Penjualan p = new Penjualan("NT-UJI", LocalDateTime.now(), JenisHarga.ECER);
        BarangMakanan b = makanan("BRG-001", 3500);
        p.tambahDetail(b, 3);
        p.tambahDetail(b, 4);
        assertEquals(1, p.getDetail().size());
        assertEquals(7, p.getDetail().get(0).getJumlah());
    }

    @Test
    @DisplayName("Dua kali beli 6 buah pada grosir digabung jadi 12 dan mendapat diskon")
    void gabunganMencapaiBatasGrosir() {
        Penjualan p = new Penjualan("NT-UJI", LocalDateTime.now(), JenisHarga.GROSIR);
        BarangMakanan b = makanan("BRG-004", 3000);
        p.tambahDetail(b, 6);
        p.tambahDetail(b, 6);
        assertEquals(2700, p.getDetail().get(0).getHargaSatuan());
        assertEquals(32400, p.total());
    }

    @Test
    @DisplayName("Jumlah nol pada nota ditolak")
    void jumlahNolDitolak() {
        Penjualan p = new Penjualan("NT-UJI", LocalDateTime.now(), JenisHarga.ECER);
        assertThrows(IllegalArgumentException.class, () -> p.tambahDetail(makanan("BRG-001", 3500), 0));
    }
}
