package berkas;

// [AI] Dibantu Claude: kerangka kasus uji tanda kutip CSV dan isi berkas rekap.

import static org.junit.jupiter.api.Assertions.*;

import aturan.JenisHarga;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import model.BarangUmum;
import model.Kategori;
import model.Pemasok;
import model.Penjualan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EksporLaporanTest {

    @Test
    @DisplayName("Nama yang memuat koma dibungkus tanda kutip")
    void komaDikutip() {
        assertEquals("\"Sabun, batang\"", EksporLaporan.csv("Sabun, batang"));
    }

    @Test
    @DisplayName("Tanda kutip di dalam nilai digandakan")
    void kutipDigandakan() {
        assertEquals("\"Susu \"\"Cap A\"\"\"", EksporLaporan.csv("Susu \"Cap A\""));
    }

    @Test
    @DisplayName("Nilai biasa dan null tidak diubah")
    void nilaiBiasa() {
        assertEquals("Indomie", EksporLaporan.csv("Indomie"));
        assertEquals("", EksporLaporan.csv(null));
    }

    @Test
    @DisplayName("Rekap harian menjumlahkan nota pada hari yang sama dan menutup dengan baris TOTAL")
    void rekapHarian(@TempDir Path folder) throws Exception {
        BarangUmum b = new BarangUmum("BRG-012", "Sabun", 4000, 60, 20, new Kategori(1, "Uji"),
                new Pemasok(1, "Pemasok Uji", null, null));
        Penjualan a = new Penjualan("NT-1", LocalDateTime.of(2026, 11, 10, 9, 0), JenisHarga.ECER);
        a.tambahDetail(b, 2);   // 8000
        Penjualan c = new Penjualan("NT-2", LocalDateTime.of(2026, 11, 10, 15, 0), JenisHarga.ECER);
        c.tambahDetail(b, 1);   // 4000
        Penjualan d = new Penjualan("NT-3", LocalDateTime.of(2026, 11, 12, 10, 0), JenisHarga.ECER);
        d.tambahDetail(b, 3);   // 12000

        Path berkas = folder.resolve("rekap.csv");
        new EksporLaporan().tulisRekapPenjualan(berkas.toString(), List.of(a, c, d));

        List<String> baris = Files.readAllLines(berkas, StandardCharsets.UTF_8);
        assertTrue(baris.get(0).endsWith("tanggal,jumlah_nota,total_rupiah"));
        assertEquals(LocalDate.of(2026, 11, 10) + ",2,12000", baris.get(1));
        assertEquals(LocalDate.of(2026, 11, 12) + ",1,12000", baris.get(2));
        assertEquals("TOTAL,3,24000", baris.get(3));
    }
}
