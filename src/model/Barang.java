package model;

// [AI] Dibantu Claude: kerangka kelas abstract Barang dari rancangan_kelas.md.

import eksepsi.StokTidakCukupException;

/**
 * Induk seluruh barang dagangan. Kelas turunan wajib menentukan sendiri kapan
 * barangnya siap dijual dan apa nilai kolom jenis di database.
 */
public abstract class Barang {
    protected String kodeBarang;
    protected String nama;
    protected int hargaEcer;
    protected int stok;
    protected int stokMinimum;
    protected Kategori kategori;
    protected Pemasok pemasok;

    public Barang(String kodeBarang, String nama, int hargaEcer, int stok,
                  int stokMinimum, Kategori kategori, Pemasok pemasok) {
        this.kodeBarang = kodeBarang;
        this.nama = nama;
        this.hargaEcer = hargaEcer;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.kategori = kategori;
        this.pemasok = pemasok;
    }

    public abstract boolean siapDijual();

    /** Nilai kolom jenis di tabel barang: MAKANAN, OBAT, atau UMUM. */
    public abstract String jenis();

    /**
     * Mengurangi stok setelah barang terjual.
     *
     * @throws StokTidakCukupException bila jumlah melebihi stok; stok tidak berubah
     * @throws IllegalArgumentException bila jumlah nol atau negatif (kesalahan pemrogram)
     */
    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari nol");
        }
        if (jumlah > stok) {
            throw new StokTidakCukupException(nama, stok, jumlah);
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari nol");
        }
        stok += jumlah;
    }

    /**
     * Stok dinyatakan menipis bila sudah SAMA DENGAN atau di bawah stok minimum.
     * Jadi stok 5 dengan minimum 5 sudah menipis dan perlu dipesan ulang.
     */
    public boolean stokMenipis() {
        return stok <= stokMinimum;
    }

    // method berisi yang memanggil method abstract: dynamic binding
    public String laporanRingkas() {
        String status = siapDijual() ? "SIAP" : "TIDAK SIAP";
        return String.format("%-8s %-24s stok %4d  %s", kodeBarang, nama, stok, status);
    }

    public String getKodeBarang() { return kodeBarang; }
    public String getNama() { return nama; }
    public int getHargaEcer() { return hargaEcer; }
    public int getStok() { return stok; }
    public int getStokMinimum() { return stokMinimum; }
    public Kategori getKategori() { return kategori; }
    public Pemasok getPemasok() { return pemasok; }
}
