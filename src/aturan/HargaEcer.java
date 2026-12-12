package aturan;

// [AI] Dibantu Claude: implementasi Strategy harga eceran.

public class HargaEcer implements AturanHarga {

    @Override
    public int hitungHargaSatuan(int hargaEcer, int jumlah) {
        return hargaEcer;
    }

    @Override
    public String nama() {
        return "Harga eceran";
    }
}
