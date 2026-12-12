package basisdata;

// [AI] Dibantu Claude: implementasi MySQL, memakai PreparedStatement.

import eksepsi.KesalahanBasisDataException;
import model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class KategoriDAOMySQL implements KategoriDAO {

    private Connection koneksi() throws SQLException {
        return KoneksiDB.getInstance().getKoneksi();
    }

    @Override
    public List<Kategori> semua() throws KesalahanBasisDataException {
        String sql = "SELECT id_kategori, nama FROM kategori ORDER BY nama";
        List<Kategori> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Kategori(rs.getInt("id_kategori"), rs.getString("nama")));
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca daftar kategori", e);
        }
        return hasil;
    }

    @Override
    public Optional<Kategori> cariId(int idKategori) throws KesalahanBasisDataException {
        String sql = "SELECT id_kategori, nama FROM kategori WHERE id_kategori = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Kategori(rs.getInt("id_kategori"), rs.getString("nama")));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari kategori " + idKategori, e);
        }
        return Optional.empty();
    }
}
