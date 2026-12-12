package basisdata;

// [AI] Dibantu Claude: implementasi MySQL, seluruh perintah memakai PreparedStatement.

import eksepsi.KesalahanBasisDataException;
import model.Pemasok;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PemasokDAOMySQL implements PemasokDAO {
    private static final String KOLOM = "SELECT id_pemasok, nama, telepon, alamat FROM pemasok ";

    private Connection koneksi() throws SQLException {
        return KoneksiDB.getInstance().getKoneksi();
    }

    private Pemasok bentuk(ResultSet rs) throws SQLException {
        return new Pemasok(rs.getInt("id_pemasok"), rs.getString("nama"),
                rs.getString("telepon"), rs.getString("alamat"));
    }

    @Override
    public void simpan(Pemasok p) throws KesalahanBasisDataException {
        String sql = "INSERT INTO pemasok (nama, telepon, alamat) VALUES (?, ?, ?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getTelepon());
            ps.setString(3, p.getAlamat());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menyimpan pemasok " + p.getNama(), e);
        }
    }

    @Override
    public void perbarui(Pemasok p) throws KesalahanBasisDataException {
        String sql = "UPDATE pemasok SET nama = ?, telepon = ?, alamat = ? WHERE id_pemasok = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getTelepon());
            ps.setString(3, p.getAlamat());
            ps.setInt(4, p.getIdPemasok());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memperbarui pemasok " + p.getNama(), e);
        }
    }

    @Override
    public void hapus(int idPemasok) throws KesalahanBasisDataException {
        String sql = "DELETE FROM pemasok WHERE id_pemasok = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setInt(1, idPemasok);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Galat.dari(e, "Gagal menghapus pemasok",
                    "Pemasok tidak bisa dihapus karena masih menyuplai barang. Ubah pemasok barangnya lebih dulu.");
        }
    }

    @Override
    public Optional<Pemasok> cariId(int idPemasok) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(KOLOM + "WHERE id_pemasok = ?")) {
            ps.setInt(1, idPemasok);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(bentuk(rs));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari pemasok " + idPemasok, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Pemasok> semua() throws KesalahanBasisDataException {
        List<Pemasok> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(KOLOM + "ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(bentuk(rs));
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca daftar pemasok", e);
        }
        return hasil;
    }

    @Override
    public List<Pemasok> cariNama(String kata) throws KesalahanBasisDataException {
        List<Pemasok> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(KOLOM + "WHERE nama LIKE ? ORDER BY nama")) {
            ps.setString(1, "%" + kata + "%"); // tanda % ikut sebagai nilai, bukan bagian perintah
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(bentuk(rs));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari pemasok", e);
        }
        return hasil;
    }
}
