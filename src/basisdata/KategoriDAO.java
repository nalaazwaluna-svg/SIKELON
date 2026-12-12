package basisdata;

// [AI] Dibantu Claude: DAO tambahan karena barang memerlukan kategori (tidak ada di kerangka awal).

import eksepsi.KesalahanBasisDataException;
import model.Kategori;

import java.util.List;
import java.util.Optional;

public interface KategoriDAO {
    List<Kategori> semua() throws KesalahanBasisDataException;

    Optional<Kategori> cariId(int idKategori) throws KesalahanBasisDataException;
}
