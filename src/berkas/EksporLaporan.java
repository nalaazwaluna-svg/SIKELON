package berkas;

// [AI] Dibantu Claude: ekspor laporan CSV (try-with-resources, tanda kutip untuk nilai bertanda koma,
// pengelompokan per hari memakai Map). Pola dari Job Sheet 7 dan tugas mandirinya.

import model.Barang;
import model.Penjualan;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Menulis laporan ke berkas CSV. Dipilih CSV, bukan serialisasi, karena laporan
 * dibaca manusia dan dibuka di Excel; serialisasi hanya bisa dibaca program Java.
 */
public class EksporLaporan {

    // Penanda urutan byte UTF-8 supaya Excel membaca huruf Indonesia dengan benar
    private static final char BOM = '\uFEFF';

    /** Daftar barang yang stoknya sudah sama dengan atau di bawah minimum. */
    public void tulisBarangMenipis(String namaBerkas, List<Barang> daftar) throws IOException {
        try (PrintWriter tulis = bukaTulis(namaBerkas)) {
            tulis.println("kode,nama,jenis,stok,stok_minimum,pemasok,telepon");
            for (Barang b : daftar) {
                tulis.println(String.join(",",
                        csv(b.getKodeBarang()), csv(b.getNama()), csv(b.jenis()),
                        String.valueOf(b.getStok()), String.valueOf(b.getStokMinimum()),
                        csv(b.getPemasok().getNama()), csv(b.getPemasok().getTelepon())));
            }
        }
    }

    /** Rekap penjualan per hari: banyaknya nota dan jumlah uangnya, ditutup baris total. */
    public void tulisRekapPenjualan(String namaBerkas, List<Penjualan> daftar) throws IOException {
        Map<LocalDate, List<Penjualan>> perHari = daftar.stream().collect(
                Collectors.groupingBy(p -> p.getTanggal().toLocalDate(), TreeMap::new, Collectors.toList()));

        try (PrintWriter tulis = bukaTulis(namaBerkas)) {
            tulis.println("tanggal,jumlah_nota,total_rupiah");
            int jmlNota = 0;
            int jmlUang = 0;
            for (Map.Entry<LocalDate, List<Penjualan>> hari : perHari.entrySet()) {
                int uangHari = hari.getValue().stream().mapToInt(Penjualan::total).sum();
                tulis.println(hari.getKey() + "," + hari.getValue().size() + "," + uangHari);
                jmlNota += hari.getValue().size();
                jmlUang += uangHari;
            }
            tulis.println("TOTAL," + jmlNota + "," + jmlUang);
        }
    }

    private PrintWriter bukaTulis(String namaBerkas) throws IOException {
        BufferedWriter penyangga = Files.newBufferedWriter(Paths.get(namaBerkas), StandardCharsets.UTF_8);
        PrintWriter tulis = new PrintWriter(penyangga);
        tulis.print(BOM);
        return tulis;
    }

    /** Nilai yang memuat koma, kutip, atau baris baru dibungkus tanda kutip; kutip di dalamnya digandakan. */
    static String csv(String nilai) {
        if (nilai == null) {
            return "";
        }
        if (nilai.contains(",") || nilai.contains("\"") || nilai.contains("\n")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }
}
