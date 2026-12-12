package model;

// [AI] Dibantu Claude: kerangka kelas model dari rancangan_kelas.md.

/** Satu baris pada nota. Harga satuan disalin saat transaksi agar nota lama tidak berubah. */
public class DetailPenjualan {
    private final Barang barang;
    private final int jumlah;
    private final int hargaSatuan;

    public DetailPenjualan(Barang barang, int jumlah, int hargaSatuan) {
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }

    public int subtotal() {
        return jumlah * hargaSatuan;
    }

    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public int getHargaSatuan() { return hargaSatuan; }
}
