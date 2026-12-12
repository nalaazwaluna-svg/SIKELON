package basisdata;

// [AI] Dibantu Claude: antarmuka DAO Pemasok, tanpa istilah JDBC.

import eksepsi.KesalahanBasisDataException;
import model.Pemasok;

import java.util.List;
import java.util.Optional;

public interface PemasokDAO {
    /** Nomor id dibuat otomatis oleh basis data; id pada objek yang dikirim diabaikan. */
    void simpan(Pemasok pemasok) throws KesalahanBasisDataException;

    void perbarui(Pemasok pemasok) throws KesalahanBasisDataException;

    void hapus(int idPemasok) throws KesalahanBasisDataException;

    Optional<Pemasok> cariId(int idPemasok) throws KesalahanBasisDataException;

    List<Pemasok> semua() throws KesalahanBasisDataException;

    List<Pemasok> cariNama(String kata) throws KesalahanBasisDataException;
}
