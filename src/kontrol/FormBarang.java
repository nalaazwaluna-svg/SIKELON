package kontrol;

// [AI] Dibantu Claude: wadah masukan mentah dari form agar view tidak perlu membentuk objek Barang.

import model.Barang;
import model.BisaKedaluwarsa;
import model.Kategori;
import model.Pemasok;

/** Masukan mentah dari form barang. Semua angka masih berupa teks, karena validasinya tugas controller. */
public record FormBarang(String jenis, String kode, String nama, String hargaEcer,
                         String stok, String stokMinimum, String tglKedaluwarsa,
                         Kategori kategori, Pemasok pemasok) {

    /** Mengisi form dari barang yang sudah ada, dipakai saat mengubah data. */
    public static FormBarang dari(Barang b) {
        String tgl = "";
        if (b instanceof BisaKedaluwarsa k) {
            tgl = k.tanggalKedaluwarsa().toString();
        }
        return new FormBarang(b.jenis(), b.getKodeBarang(), b.getNama(),
                String.valueOf(b.getHargaEcer()), String.valueOf(b.getStok()),
                String.valueOf(b.getStokMinimum()), tgl, b.getKategori(), b.getPemasok());
    }
}
