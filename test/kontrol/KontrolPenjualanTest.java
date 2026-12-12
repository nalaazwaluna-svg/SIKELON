package kontrol;

// [AI] Dibantu Claude: kerangka kasus uji keadaan gagal (assertThrows) dan alur simpan nota.

import static org.junit.jupiter.api.Assertions.*;

import aturan.JenisHarga;
import eksepsi.BarangTidakDitemukanException;
import eksepsi.DataTidakValidException;
import eksepsi.StokTidakCukupException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import model.BarangMakanan;
import model.Kategori;
import model.Pemasok;
import model.Penjualan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KontrolPenjualanTest {
    private static final Kategori KAT = new Kategori(1, "Uji");
    private static final Pemasok PEM = new Pemasok(1, "Pemasok Uji", null, null);

    private DaoPalsu.BarangMemori barangDao;
    private DaoPalsu.PenjualanMemori penjualanDao;
    private KontrolPenjualan kontrol;

    private BarangMakanan makanan(String kode, int harga, int stok, LocalDate kedaluwarsa) {
        return new BarangMakanan(kode, "Barang " + kode, harga, stok, 2, KAT, PEM, kedaluwarsa);
    }

    // objek baru di setiap tes, tidak ada keadaan yang dipakai bersama
    @BeforeEach
    void siapkan() {
        LocalDate aman = LocalDate.now().plusYears(1);
        barangDao = new DaoPalsu.BarangMemori(
                makanan("BRG-001", 3500, 50, aman),
                makanan("BRG-005", 72000, 5, aman),
                makanan("BRG-OLD", 4000, 20, LocalDate.now().minusDays(3)));
        penjualanDao = new DaoPalsu.PenjualanMemori();
        kontrol = new KontrolPenjualan(barangDao, penjualanDao);
    }

    @Test
    @DisplayName("Jumlah berupa huruf ditolak dengan pesan yang mudah dipahami")
    void jumlahBukanAngka() {
        DataTidakValidException e = assertThrows(DataTidakValidException.class,
                () -> kontrol.tambahItem("BRG-001", "tiga"));
        assertTrue(e.getMessage().contains("angka bulat"));
    }

    @Test
    @DisplayName("Jumlah nol ditolak")
    void jumlahNol() {
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahItem("BRG-001", "0"));
    }

    @Test
    @DisplayName("Kode barang kosong ditolak")
    void kodeKosong() {
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahItem("  ", "1"));
    }

    @Test
    @DisplayName("Kode yang tidak ada ditolak sebagai barang tidak ditemukan")
    void barangTidakAda() {
        assertThrows(BarangTidakDitemukanException.class, () -> kontrol.tambahItem("BRG-XXX", "1"));
    }

    @Test
    @DisplayName("Menjual melebihi stok ditolak")
    void melebihiStok() {
        assertThrows(StokTidakCukupException.class, () -> kontrol.tambahItem("BRG-005", "6"));
    }

    @Test
    @DisplayName("Menjual tepat sebanyak stok diterima")
    void tepatSebanyakStok() throws Exception {
        kontrol.tambahItem("BRG-005", "5");
        assertEquals(5, kontrol.pratinjau().getDetail().get(0).getJumlah());
    }

    @Test
    @DisplayName("Dua kali tambah yang jumlah akumulasinya melebihi stok ditolak pada tambahan kedua")
    void akumulasiMelebihiStok() throws Exception {
        kontrol.tambahItem("BRG-005", "3");
        assertThrows(StokTidakCukupException.class, () -> kontrol.tambahItem("BRG-005", "3"));
    }

    @Test
    @DisplayName("Barang kedaluwarsa tidak boleh dijual walau stok ada")
    void barangKedaluwarsa() {
        assertThrows(DataTidakValidException.class, () -> kontrol.tambahItem("BRG-OLD", "1"));
    }

    @Test
    @DisplayName("Menyimpan nota kosong ditolak")
    void notaKosong() {
        assertThrows(DataTidakValidException.class, () -> kontrol.simpan());
    }

    @Test
    @DisplayName("Nota grosir tersimpan dengan total benar, stok berkurang, dan draf dikosongkan")
    void simpanNotaGrosir() throws Exception {
        kontrol.setJenisHarga(JenisHarga.GROSIR);
        kontrol.tambahItem("BRG-001", "10");
        Penjualan p = kontrol.simpan();

        assertEquals(31500, p.total());
        assertEquals(40, barangDao.isi.get("BRG-001").getStok());
        assertTrue(kontrol.drafKosong());
        assertEquals(1, penjualanDao.tersimpan.size());
    }

    @Test
    @DisplayName("Nomor nota berbentuk NT-tanggal-urutan tiga angka")
    void formatNomorNota() throws Exception {
        kontrol.tambahItem("BRG-001", "1");
        Penjualan p = kontrol.simpan();
        String tanggal = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        assertEquals("NT-" + tanggal + "-001", p.getNoNota());
    }

    @Test
    @DisplayName("Mengganti jenis harga mengubah harga baris yang sudah ada di draf")
    void gantiJenisHargaMengubahPratinjau() throws Exception {
        kontrol.tambahItem("BRG-001", "10");
        assertEquals(35000, kontrol.pratinjau().total());
        kontrol.setJenisHarga(JenisHarga.GROSIR);
        assertEquals(31500, kontrol.pratinjau().total());
    }

    @Test
    @DisplayName("Rentang tanggal riwayat yang terbalik ditolak")
    void riwayatTerbalik() {
        assertThrows(DataTidakValidException.class, () -> kontrol.riwayat("2026-11-21", "2026-11-01"));
    }

    @Test
    @DisplayName("Tanggal riwayat dengan format salah ditolak")
    void riwayatFormatSalah() {
        assertThrows(DataTidakValidException.class, () -> kontrol.riwayat("21/11/2026", "2026-11-21"));
    }
}
