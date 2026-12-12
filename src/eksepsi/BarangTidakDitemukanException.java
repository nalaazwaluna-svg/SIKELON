package eksepsi;

// [AI] Dibantu Claude: kerangka kelas dan susunan pesan (mengikuti pola Job Sheet 6).

public class BarangTidakDitemukanException extends TokoException {
    private static final long serialVersionUID = 1L;

    public BarangTidakDitemukanException(String kodeBarang) {
        super("Barang dengan kode " + kodeBarang + " tidak ditemukan. Periksa kembali kodenya.");
    }
}
