package kontrol;

// [AI] Dibantu Claude: controller Pemasok (validasi dan CRUD).

import basisdata.PemasokDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import model.Pemasok;

import java.util.List;
import java.util.regex.Pattern;

/** Controller Pemasok. Tidak boleh menyebut komponen Swing. */
public class KontrolPemasok {
    // angka, spasi, tanda plus, dan tanda hubung; panjang 5 sampai 20
    private static final Pattern POLA_TELEPON = Pattern.compile("[0-9+\\- ]{5,20}");

    private final PemasokDAO dao;

    public KontrolPemasok(PemasokDAO dao) {
        this.dao = dao;
    }

    public List<Pemasok> semua() throws KesalahanBasisDataException {
        return dao.semua();
    }

    public List<Pemasok> cari(String kata) throws KesalahanBasisDataException {
        if (kata == null || kata.isBlank()) {
            return dao.semua();
        }
        return dao.cariNama(kata.trim());
    }

    public void tambah(String nama, String telepon, String alamat)
            throws KesalahanBasisDataException, DataTidakValidException {
        dao.simpan(periksa(0, nama, telepon, alamat));
    }

    public void perbarui(int idPemasok, String nama, String telepon, String alamat)
            throws KesalahanBasisDataException, DataTidakValidException {
        dao.perbarui(periksa(idPemasok, nama, telepon, alamat));
    }

    public void hapus(int idPemasok) throws KesalahanBasisDataException {
        dao.hapus(idPemasok);
    }

    private Pemasok periksa(int id, String nama, String telepon, String alamat)
            throws DataTidakValidException {
        String n = nama == null ? "" : nama.trim();
        if (n.isEmpty()) {
            throw new DataTidakValidException("Nama", "Nama pemasok tidak boleh kosong.");
        }
        if (n.length() > 80) {
            throw new DataTidakValidException("Nama", "Nama pemasok maksimal 80 karakter.");
        }
        String t = telepon == null ? "" : telepon.trim();
        if (!t.isEmpty() && !POLA_TELEPON.matcher(t).matches()) {
            throw new DataTidakValidException("Telepon",
                    "Telepon hanya boleh berisi angka, spasi, plus, dan tanda hubung (5 sampai 20 karakter), contoh 061-0000001.");
        }
        String a = alamat == null ? "" : alamat.trim();
        if (a.length() > 120) {
            throw new DataTidakValidException("Alamat", "Alamat maksimal 120 karakter.");
        }
        return new Pemasok(id, n, t.isEmpty() ? null : t, a.isEmpty() ? null : a);
    }
}
