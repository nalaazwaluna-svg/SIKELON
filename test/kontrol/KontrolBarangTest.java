package kontrol;

// [AI] Dibantu Claude: kerangka kasus uji validasi form barang.

import static org.junit.jupiter.api.Assertions.*;

import eksepsi.DataTidakValidException;
import model.Barang;
import model.BarangUmum;
import model.BisaKedaluwarsa;
import model.Kategori;
import model.Pemasok;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KontrolBarangTest {
    private static final Kategori KAT = new Kategori(1, "Uji");
    private static final Pemasok PEM = new Pemasok(1, "Pemasok Uji", null, null);

    private DaoPalsu.BarangMemori dao;
    private KontrolBarang kontrol;

    @BeforeEach
    void siapkan() {
        dao = new DaoPalsu.BarangMemori(new BarangUmum("BRG-012", "Sabun", 4000, 60, 20, KAT, PEM));
        kontrol = new KontrolBarang(dao, new DaoPalsu.KategoriMemori());
    }

    private FormBarang form(String jenis, String kode, String harga, String stok, String tgl) {
        return new FormBarang(jenis, kode, "Barang Uji", harga, stok, "5", tgl, KAT, PEM);
    }

    @Test
    @DisplayName("Harga nol ditolak")
    void hargaNol() {
        assertThrows(DataTidakValidException.class, () -> kontrol.bentuk(form("UMUM", "BRG-100", "0", "10", "")));
    }

    @Test
    @DisplayName("Stok negatif ditolak")
    void stokNegatif() {
        assertThrows(DataTidakValidException.class, () -> kontrol.bentuk(form("UMUM", "BRG-100", "1000", "-1", "")));
    }

    @Test
    @DisplayName("Stok nol diterima karena barang boleh baru didaftarkan tanpa persediaan")
    void stokNolDiterima() throws Exception {
        assertEquals(0, kontrol.bentuk(form("UMUM", "BRG-100", "1000", "0", "")).getStok());
    }

    @Test
    @DisplayName("Harga berupa huruf ditolak")
    void hargaHuruf() {
        assertThrows(DataTidakValidException.class, () -> kontrol.bentuk(form("UMUM", "BRG-100", "murah", "10", "")));
    }

    @Test
    @DisplayName("Makanan tanpa tanggal kedaluwarsa ditolak")
    void makananTanpaTanggal() {
        assertThrows(DataTidakValidException.class, () -> kontrol.bentuk(form("MAKANAN", "BRG-100", "1000", "10", "")));
    }

    @Test
    @DisplayName("Makanan dengan tanggal berformat salah ditolak")
    void tanggalFormatSalah() {
        assertThrows(DataTidakValidException.class,
                () -> kontrol.bentuk(form("MAKANAN", "BRG-100", "1000", "10", "15-03-2027")));
    }

    @Test
    @DisplayName("Barang umum tidak memerlukan tanggal dan tidak bisa kedaluwarsa")
    void umumTanpaTanggal() throws Exception {
        Barang b = kontrol.bentuk(form("UMUM", "BRG-100", "1000", "10", ""));
        assertFalse(b instanceof BisaKedaluwarsa);
    }

    @Test
    @DisplayName("Jenis yang tidak dikenal ditolak")
    void jenisAsing() {
        assertThrows(DataTidakValidException.class, () -> kontrol.bentuk(form("ELEKTRONIK", "BRG-100", "1000", "10", "")));
    }

    @Test
    @DisplayName("Kode barang yang sudah dipakai ditolak saat menambah")
    void kodeKembar() {
        assertThrows(DataTidakValidException.class,
                () -> kontrol.tambah(form("UMUM", "BRG-012", "1000", "10", "")));
    }

    @Test
    @DisplayName("Kode 13 karakter ditolak, 12 karakter diterima")
    void batasPanjangKode() throws Exception {
        assertThrows(DataTidakValidException.class,
                () -> kontrol.bentuk(form("UMUM", "1234567890123", "1000", "10", "")));
        assertEquals("123456789012", kontrol.bentuk(form("UMUM", "123456789012", "1000", "10", "")).getKodeBarang());
    }

    @Test
    @DisplayName("Stok masuk menambah stok barang yang ada")
    void stokMasuk() throws Exception {
        kontrol.tambahStok("BRG-012", "40");
        assertEquals(100, dao.isi.get("BRG-012").getStok());
    }

    @Test
    @DisplayName("Stok masuk berjumlah nol ditolak")
    void stokMasukNol() {
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahStok("BRG-012", "0"));
    }
}
