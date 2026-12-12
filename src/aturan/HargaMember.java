package aturan;

// [AI] Dibantu Claude: implementasi Strategy harga member (persen diambil dari data_contoh.sql).

public class HargaMember implements AturanHarga {
    public static final int PERSEN_BAYAR = 95; // diskon 5 persen

    /** Member selalu mendapat potongan 5 persen berapa pun jumlahnya. */
    @Override
    public int hitungHargaSatuan(int hargaEcer, int jumlah) {
        return hargaEcer * PERSEN_BAYAR / 100;
    }

    @Override
    public String nama() {
        return "Harga member (diskon 5%)";
    }
}
