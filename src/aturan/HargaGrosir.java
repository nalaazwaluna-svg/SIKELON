package aturan;

// [AI] Dibantu Claude: implementasi Strategy harga grosir (batas dan persen diambil dari data_contoh.sql).

public class HargaGrosir implements AturanHarga {
    public static final int BATAS_JUMLAH = 10;
    public static final int PERSEN_BAYAR = 90; // diskon 10 persen

    /**
     * Potongan 10 persen berlaku bila jumlah sudah mencapai batas grosir,
     * yaitu tepat 10 atau lebih. Di bawah itu harga tetap eceran.
     * Hasil dibulatkan ke bawah karena memakai pembagian bilangan bulat.
     */
    @Override
    public int hitungHargaSatuan(int hargaEcer, int jumlah) {
        if (jumlah >= BATAS_JUMLAH) {
            return hargaEcer * PERSEN_BAYAR / 100;
        }
        return hargaEcer;
    }

    @Override
    public String nama() {
        return "Harga grosir (diskon 10% mulai 10 buah)";
    }
}
