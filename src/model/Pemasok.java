package model;

// [AI] Dibantu Claude: kerangka kelas model dari rancangan_kelas.md.

import java.util.Objects;

/** Pihak yang menyuplai barang ke toko. */
public class Pemasok {
    private final int idPemasok;
    private final String nama;
    private final String telepon;
    private final String alamat;

    public Pemasok(int idPemasok, String nama, String telepon, String alamat) {
        this.idPemasok = idPemasok;
        this.nama = nama;
        this.telepon = telepon;
        this.alamat = alamat;
    }

    public int getIdPemasok() { return idPemasok; }
    public String getNama() { return nama; }
    public String getTelepon() { return telepon; }
    public String getAlamat() { return alamat; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Pemasok p && p.idPemasok == idPemasok;
    }

    @Override
    public int hashCode() { return Objects.hash(idPemasok); }

    @Override
    public String toString() { return nama; }
}
