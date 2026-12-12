package basisdata;

// [AI] Dibantu Claude: antarmuka DAO Barang, tanpa istilah JDBC.

import eksepsi.KesalahanBasisDataException;
import model.Barang;

import java.util.List;
import java.util.Optional;

public interface BarangDAO {
    void simpan(Barang barang) throws KesalahanBasisDataException;

    void perbarui(Barang barang) throws KesalahanBasisDataException;

    void hapus(String kodeBarang) throws KesalahanBasisDataException;

    Optional<Barang> cariKode(String kodeBarang) throws KesalahanBasisDataException;

    List<Barang> semua() throws KesalahanBasisDataException;

    /** Mencari barang yang namanya memuat kata tersebut. */
    List<Barang> cariNama(String kata) throws KesalahanBasisDataException;

    String namaSumber();
}
