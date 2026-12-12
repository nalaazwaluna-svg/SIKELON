package model;

// [AI] Dibantu Claude: kerangka kelas Penjualan (komposisi DetailPenjualan, memakai Strategy AturanHarga).

import aturan.AturanHarga;
import aturan.JenisHarga;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Satu nota di kasir. Detail dibuat di dalam kelas ini (komposisi). */
public class Penjualan {
    private final String noNota;
    private final LocalDateTime tanggal;
    private final JenisHarga jenisHarga;
    private final AturanHarga aturan;
    private final List<DetailPenjualan> daftarDetail = new ArrayList<>();

    public Penjualan(String noNota, LocalDateTime tanggal, JenisHarga jenisHarga) {
        this.noNota = noNota;
        this.tanggal = tanggal;
        this.jenisHarga = jenisHarga;
        this.aturan = jenisHarga.aturan();
    }

    /**
     * Menambah barang ke nota. Bila barang yang sama sudah ada, jumlahnya
     * digabung dan harga satuan dihitung ulang dari jumlah gabungan, karena
     * aturan grosir bergantung pada jumlah. Penggabungan ini juga menjaga
     * agar satu barang hanya satu baris per nota (sesuai UNIQUE di database).
     */
    public void tambahDetail(Barang barang, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari nol");
        }
        for (int i = 0; i < daftarDetail.size(); i++) {
            DetailPenjualan lama = daftarDetail.get(i);
            if (lama.getBarang().getKodeBarang().equals(barang.getKodeBarang())) {
                int jmlBaru = lama.getJumlah() + jumlah;
                daftarDetail.set(i, new DetailPenjualan(barang, jmlBaru,
                        aturan.hitungHargaSatuan(barang.getHargaEcer(), jmlBaru)));
                return;
            }
        }
        daftarDetail.add(new DetailPenjualan(barang, jumlah,
                aturan.hitungHargaSatuan(barang.getHargaEcer(), jumlah)));
    }

    /** Dipakai DAO saat membaca nota lama: harga satuan diambil dari database, tidak dihitung ulang. */
    public void tambahDetailTercatat(Barang barang, int jumlah, int hargaSatuan) {
        daftarDetail.add(new DetailPenjualan(barang, jumlah, hargaSatuan));
    }

    public int total() {
        int hasil = 0;
        for (DetailPenjualan d : daftarDetail) {
            hasil += d.subtotal();
        }
        return hasil;
    }

    public int jumlahBarang() {
        int hasil = 0;
        for (DetailPenjualan d : daftarDetail) {
            hasil += d.getJumlah();
        }
        return hasil;
    }

    public String getNoNota() { return noNota; }
    public LocalDateTime getTanggal() { return tanggal; }
    public JenisHarga getJenisHarga() { return jenisHarga; }

    public List<DetailPenjualan> getDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }
}
