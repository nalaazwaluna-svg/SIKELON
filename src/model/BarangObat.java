package model;

// [AI] Dibantu Claude: turunan Barang untuk obat warung (bisa kedaluwarsa).

import java.time.LocalDate;
import java.util.Objects;

public class BarangObat extends Barang implements BisaKedaluwarsa {
    private final LocalDate tanggalKedaluwarsa;

    public BarangObat(String kodeBarang, String nama, int hargaEcer, int stok,
                      int stokMinimum, Kategori kategori, Pemasok pemasok,
                      LocalDate tanggalKedaluwarsa) {
        super(kodeBarang, nama, hargaEcer, stok, stokMinimum, kategori, pemasok);
        this.tanggalKedaluwarsa = Objects.requireNonNull(tanggalKedaluwarsa);
    }

    @Override
    public LocalDate tanggalKedaluwarsa() {
        return tanggalKedaluwarsa;
    }

    @Override
    public boolean siapDijual() {
        return stok > 0 && !sudahKedaluwarsa();
    }

    @Override
    public String jenis() {
        return "OBAT";
    }
}
