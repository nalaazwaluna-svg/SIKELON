package eksepsi;

// [AI] Dibantu Claude: kerangka kelas dan susunan pesan (mengikuti pola Job Sheet 6).

public class StokTidakCukupException extends TokoException {
    private static final long serialVersionUID = 1L;

    public StokTidakCukupException(String namaBarang, int stokTersedia, int diminta) {
        super("Stok " + namaBarang + " tidak cukup. Tersedia " + stokTersedia
                + ", diminta " + diminta + ".");
    }
}
