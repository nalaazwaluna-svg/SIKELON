package model;

// [AI] Dibantu Claude: kerangka kelas model dari rancangan_kelas.md.

import java.util.Objects;

/** Kelompok barang, misalnya Minuman atau Sembako. */
public class Kategori {
    private final int idKategori;
    private final String nama;

    public Kategori(int idKategori, String nama) {
        this.idKategori = idKategori;
        this.nama = nama;
    }

    public int getIdKategori() { return idKategori; }
    public String getNama() { return nama; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Kategori k && k.idKategori == idKategori;
    }

    @Override
    public int hashCode() { return Objects.hash(idKategori); }

    // dipakai langsung oleh JComboBox
    @Override
    public String toString() { return nama; }
}
