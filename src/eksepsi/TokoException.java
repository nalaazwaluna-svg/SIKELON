package eksepsi;

// [AI] Dibantu Claude: kerangka kelas induk eksepsi (mengikuti SipalabException di Job Sheet 6).

/**
 * Induk seluruh kesalahan aturan toko. Cukup satu blok catch untuk
 * TokoException di lapisan view guna menangkap semua jenis kesalahan SIKELON.
 */
public class TokoException extends Exception {
    private static final long serialVersionUID = 1L;

    public TokoException(String pesan) {
        super(pesan);
    }

    public TokoException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
