package aturan;

// [AI] Dibantu Claude: enum penghubung kolom jenis_harga di database dengan kelas Strategy.

/** Jenis harga yang dipilih kasir. Nilainya sama dengan isi kolom jenis_harga. */
public enum JenisHarga {
    ECER("Eceran"),
    GROSIR("Grosir"),
    MEMBER("Member");

    private final String label;

    JenisHarga(String label) {
        this.label = label;
    }

    /** Membuat aturan harga yang sesuai dengan jenis ini. */
    public AturanHarga aturan() {
        return switch (this) {
            case ECER -> new HargaEcer();
            case GROSIR -> new HargaGrosir();
            case MEMBER -> new HargaMember();
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
