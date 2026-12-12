package eksepsi;

// [AI] Dibantu Claude: kerangka kelas (mengikuti Job Sheet 8).

/** Pembungkus SQLException. Penyebab aslinya sengaja disimpan agar jejak galat tidak putus. */
public class KesalahanBasisDataException extends TokoException {
    private static final long serialVersionUID = 1L;

    public KesalahanBasisDataException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
