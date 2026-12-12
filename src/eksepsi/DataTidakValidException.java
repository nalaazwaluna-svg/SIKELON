package eksepsi;

// [AI] Dibantu Claude: kerangka kelas (mengikuti DataTidakValidException di Job Sheet 6).

public class DataTidakValidException extends TokoException {
    private static final long serialVersionUID = 1L;

    private final String namaKolom;

    public DataTidakValidException(String namaKolom, String pesan) {
        super(pesan);
        this.namaKolom = namaKolom;
    }

    public String getNamaKolom() {
        return namaKolom;
    }
}
