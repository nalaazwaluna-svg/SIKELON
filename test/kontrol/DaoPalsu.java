package kontrol;

// [AI] Dibantu Claude: DAO berbasis memori untuk uji controller tanpa MySQL
// (pola AlatDAOMemori di tugas Job Sheet 8; membuktikan controller hanya mengenal antarmuka DAO).

import basisdata.BarangDAO;
import basisdata.KategoriDAO;
import basisdata.PenjualanDAO;
import eksepsi.StokTidakCukupException;
import model.Barang;
import model.DetailPenjualan;
import model.Kategori;
import model.Penjualan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class DaoPalsu {
    private DaoPalsu() { }

    static class BarangMemori implements BarangDAO {
        final Map<String, Barang> isi = new LinkedHashMap<>();

        BarangMemori(Barang... awal) {
            for (Barang b : awal) { isi.put(b.getKodeBarang(), b); }
        }

        @Override public void simpan(Barang b) { isi.put(b.getKodeBarang(), b); }
        @Override public void perbarui(Barang b) { isi.put(b.getKodeBarang(), b); }
        @Override public void hapus(String kode) { isi.remove(kode); }
        @Override public Optional<Barang> cariKode(String kode) { return Optional.ofNullable(isi.get(kode)); }
        @Override public List<Barang> semua() { return new ArrayList<>(isi.values()); }

        @Override
        public List<Barang> cariNama(String kata) {
            return isi.values().stream()
                    .filter(b -> b.getNama().toLowerCase().contains(kata.toLowerCase())).toList();
        }

        @Override public String namaSumber() { return "Memori (uji)"; }
    }

    static class KategoriMemori implements KategoriDAO {
        @Override public List<Kategori> semua() { return List.of(new Kategori(1, "Uji")); }
        @Override public Optional<Kategori> cariId(int id) { return Optional.of(new Kategori(id, "Uji")); }
    }

    static class PenjualanMemori implements PenjualanDAO {
        final List<Penjualan> tersimpan = new ArrayList<>();

        @Override
        public void simpan(Penjualan p) throws StokTidakCukupException {
            for (DetailPenjualan d : p.getDetail()) {
                d.getBarang().kurangiStok(d.getJumlah()); // meniru pengurangan stok di database
            }
            tersimpan.add(p);
        }

        @Override public Optional<Penjualan> cariNota(String no) {
            return tersimpan.stream().filter(p -> p.getNoNota().equals(no)).findFirst();
        }
        @Override public List<Penjualan> semua() { return tersimpan; }
        @Override public List<Penjualan> antara(LocalDate dari, LocalDate sampai) { return tersimpan; }
        @Override public int jumlahNotaPada(LocalDate tanggal) { return tersimpan.size(); }
    }
}
