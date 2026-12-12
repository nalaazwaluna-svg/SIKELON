// [AI] Dibantu Claude: uji konsol untuk Checkpoint 1 (hierarki, koleksi, Comparator, Strategy, eksepsi),
// berjalan tanpa MySQL dan tanpa jendela.

import aturan.JenisHarga;
import eksepsi.TokoException;
import model.Barang;
import model.BarangMakanan;
import model.BarangObat;
import model.BarangUmum;
import model.BisaKedaluwarsa;
import model.Kategori;
import model.Pemasok;
import model.Penjualan;
import pembanding.UrutNama;
import pembanding.UrutStok;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UjiKonsol {

    public static void jalankan() {
        Kategori sembako = new Kategori(3, "Sembako");
        Kategori obat = new Kategori(5, "Obat Warung");
        Kategori bersih = new Kategori(4, "Kebersihan");
        Pemasok maju = new Pemasok(1, "UD Maju Jaya", "061-0000001", "Medan");
        Pemasok farma = new Pemasok(4, "Apotek Mitra Farma", "061-0000004", "Medan");

        // satu koleksi bertipe induk menampung tiga jenis barang
        List<Barang> daftar = new ArrayList<>();
        daftar.add(new BarangMakanan("BRG-001", "Indomie Goreng", 3500, 120, 24, sembako, maju, LocalDate.now().plusMonths(4)));
        daftar.add(new BarangMakanan("BRG-007", "Gula Pasir 1 kg", 16000, 5, 5, sembako, maju, LocalDate.now().plusMonths(8)));
        daftar.add(new BarangMakanan("BRG-009", "Susu Kental Manis", 12000, 0, 6, sembako, maju, LocalDate.now().plusMonths(3)));
        daftar.add(new BarangObat("BRG-011", "Antasida strip", 3500, 25, 10, obat, farma, LocalDate.now().minusDays(20)));
        daftar.add(new BarangUmum("BRG-012", "Sabun Mandi Batang", 4000, 60, 20, bersih, maju));

        System.out.println("== 1. Laporan ringkas (dynamic binding, tanpa instanceof) ==");
        for (Barang b : daftar) {
            System.out.println(b.laporanRingkas());
        }

        System.out.println("\n== 2. Kemampuan tambahan BisaKedaluwarsa (hanya makanan dan obat) ==");
        for (Barang b : daftar) {
            if (b instanceof BisaKedaluwarsa k) {
                System.out.println(b.getNama() + " -> " + k.statusKedaluwarsa());
            }
        }

        System.out.println("\n== 3. Pengurutan dengan Comparator ==");
        List<Barang> urutNama = new ArrayList<>(daftar);
        urutNama.sort(new UrutNama());
        System.out.println("Menurut nama     : " + namaSaja(urutNama));
        List<Barang> urutStok = new ArrayList<>(daftar);
        urutStok.sort(new UrutStok());
        System.out.println("Stok tersedikit  : " + namaSaja(urutStok));

        System.out.println("\n== 4. Map kode -> barang dan penyaringan dengan lambda ==");
        Map<String, Barang> peta = new HashMap<>();
        for (Barang b : daftar) {
            peta.put(b.getKodeBarang(), b);
        }
        System.out.println("Cari BRG-012     : " + peta.get("BRG-012").getNama());
        System.out.println("Stok menipis     : " + namaSaja(daftar.stream().filter(Barang::stokMenipis).toList()));

        System.out.println("\n== 5. Strategy harga: 10 buah Indomie ==");
        Barang indomie = peta.get("BRG-001");
        for (JenisHarga jenis : JenisHarga.values()) {
            Penjualan p = new Penjualan("(uji)", LocalDateTime.now(), jenis);
            p.tambahDetail(indomie, 10);
            System.out.printf("%-8s %-40s total Rp %d%n", jenis, jenis.aturan().nama(), p.total());
        }

        System.out.println("\n== 6. Eksepsi: satu catch untuk seluruh kesalahan toko ==");
        try {
            indomie.kurangiStok(500);
        } catch (TokoException e) {
            System.out.println("DITOLAK " + e.getMessage());
        }
    }

    private static String namaSaja(List<Barang> daftar) {
        return daftar.stream().map(Barang::getNama).toList().toString();
    }
}
