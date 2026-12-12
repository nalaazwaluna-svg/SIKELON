package aturan;

// [AI] Dibantu Claude: kerangka interface Strategy dan teks alasan pemilihan pattern.

/**
 * Pattern Strategy untuk penentuan harga satuan.
 *
 * Alasan dipilih: kebijakan harga adalah aturan yang paling sering berubah di
 * toko, sedangkan kelas Penjualan sebaiknya tidak ikut disunting setiap kali
 * kebijakan berganti. Dengan Strategy, tiap kebijakan menjadi kelas sendiri dan
 * Penjualan hanya memanggil hitungHargaSatuan tanpa tahu aturan mana yang dipakai.
 * Menambah jenis harga baru cukup dengan menulis satu kelas baru.
 *
 * Dua kemungkinan nyata yang membuat pattern ini perlu: (1) batas grosir atau
 * persen diskonnya berganti pada musim tertentu, misalnya menjelang Lebaran;
 * (2) program member diganti, misalnya menjadi bertingkat perak dan emas.
 */
public interface AturanHarga {

    /**
     * Menghitung harga satuan (bukan subtotal) yang berlaku.
     *
     * @param hargaEcer harga eceran normal per satuan, dalam rupiah
     * @param jumlah    banyaknya satuan yang dibeli pada baris nota ini
     * @return harga per satuan setelah aturan diterapkan, dalam rupiah
     */
    int hitungHargaSatuan(int hargaEcer, int jumlah);

    String nama();
}
