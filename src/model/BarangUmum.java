package model;

// [AI] Dibantu Claude: turunan Barang tanpa kedaluwarsa. Sengaja TIDAK memasang BisaKedaluwarsa.

public class BarangUmum extends Barang {

    public BarangUmum(String kodeBarang, String nama, int hargaEcer, int stok,
                      int stokMinimum, Kategori kategori, Pemasok pemasok) {
        super(kodeBarang, nama, hargaEcer, stok, stokMinimum, kategori, pemasok);
    }

    @Override
    public boolean siapDijual() {
        return stok > 0;
    }

    @Override
    public String jenis() {
        return "UMUM";
    }
}
