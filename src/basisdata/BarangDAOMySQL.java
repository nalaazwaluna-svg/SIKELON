package basisdata;

// [AI] Dibantu Claude: implementasi MySQL, termasuk pemilihan kelas turunan dari kolom jenis
// (pola bentukAlat di Job Sheet 8). Seluruh perintah memakai PreparedStatement.

import eksepsi.KesalahanBasisDataException;
import model.Barang;
import model.BarangMakanan;
import model.BarangObat;
import model.BarangUmum;
import model.BisaKedaluwarsa;
import model.Kategori;
import model.Pemasok;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BarangDAOMySQL implements BarangDAO {

    // dipakai juga oleh PenjualanDAOMySQL, jadi tidak private
    static final String KOLOM_BARANG =
            "b.kode_barang, b.nama, b.jenis, b.harga_ecer, b.stok, b.stok_minimum, b.tgl_kedaluwarsa, "
          + "k.id_kategori, k.nama AS nama_kategori, "
          + "p.id_pemasok, p.nama AS nama_pemasok, p.telepon, p.alamat ";

    static final String DARI_BARANG =
            "FROM barang b JOIN kategori k ON k.id_kategori = b.id_kategori "
          + "JOIN pemasok p ON p.id_pemasok = b.id_pemasok ";

    private static final String SELECT = "SELECT " + KOLOM_BARANG + DARI_BARANG;

    private Connection koneksi() throws SQLException {
        return KoneksiDB.getInstance().getKoneksi();
    }

    /** Mengubah satu baris hasil query menjadi objek turunan Barang yang tepat. */
    static Barang bentukBarang(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode_barang");
        String nama = rs.getString("nama");
        String jenis = rs.getString("jenis");
        int harga = rs.getInt("harga_ecer");
        int stok = rs.getInt("stok");
        int minimum = rs.getInt("stok_minimum");
        Kategori kategori = new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori"));
        Pemasok pemasok = new Pemasok(rs.getInt("id_pemasok"), rs.getString("nama_pemasok"),
                rs.getString("telepon"), rs.getString("alamat"));
        Date tgl = rs.getDate("tgl_kedaluwarsa");

        if (jenis.equals("UMUM")) {
            return new BarangUmum(kode, nama, harga, stok, minimum, kategori, pemasok);
        }
        if (tgl == null) {
            throw new SQLException("Barang " + kode + " berjenis " + jenis
                    + " tetapi tanggal kedaluwarsanya kosong");
        }
        LocalDate kedaluwarsa = tgl.toLocalDate();
        return switch (jenis) {
            case "MAKANAN" -> new BarangMakanan(kode, nama, harga, stok, minimum, kategori, pemasok, kedaluwarsa);
            case "OBAT" -> new BarangObat(kode, nama, harga, stok, minimum, kategori, pemasok, kedaluwarsa);
            default -> throw new SQLException("Jenis barang tidak dikenal: " + jenis);
        };
    }

    private void isiTanggal(PreparedStatement ps, int urutan, Barang b) throws SQLException {
        // instanceof di sini hanya menyaring kemampuan tambahan (BisaKedaluwarsa)
        if (b instanceof BisaKedaluwarsa k) {
            ps.setDate(urutan, Date.valueOf(k.tanggalKedaluwarsa()));
        } else {
            ps.setNull(urutan, Types.DATE);
        }
    }

    @Override
    public void simpan(Barang b) throws KesalahanBasisDataException {
        String sql = "INSERT INTO barang (kode_barang, nama, jenis, harga_ecer, stok, stok_minimum, "
                   + "tgl_kedaluwarsa, id_kategori, id_pemasok) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang());
            ps.setString(2, b.getNama());
            ps.setString(3, b.jenis());
            ps.setInt(4, b.getHargaEcer());
            ps.setInt(5, b.getStok());
            ps.setInt(6, b.getStokMinimum());
            isiTanggal(ps, 7, b);
            ps.setInt(8, b.getKategori().getIdKategori());
            ps.setInt(9, b.getPemasok().getIdPemasok());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Galat.dari(e, "Gagal menyimpan barang " + b.getKodeBarang(),
                    "Barang " + b.getKodeBarang() + " tidak bisa disimpan. Kode sudah dipakai, atau kategori dan pemasoknya tidak ada.");
        }
    }

    @Override
    public void perbarui(Barang b) throws KesalahanBasisDataException {
        String sql = "UPDATE barang SET nama = ?, jenis = ?, harga_ecer = ?, stok = ?, stok_minimum = ?, "
                   + "tgl_kedaluwarsa = ?, id_kategori = ?, id_pemasok = ? WHERE kode_barang = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, b.getNama());
            ps.setString(2, b.jenis());
            ps.setInt(3, b.getHargaEcer());
            ps.setInt(4, b.getStok());
            ps.setInt(5, b.getStokMinimum());
            isiTanggal(ps, 6, b);
            ps.setInt(7, b.getKategori().getIdKategori());
            ps.setInt(8, b.getPemasok().getIdPemasok());
            ps.setString(9, b.getKodeBarang());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Galat.dari(e, "Gagal memperbarui barang " + b.getKodeBarang(),
                    "Barang " + b.getKodeBarang() + " tidak bisa diperbarui. Kategori atau pemasoknya tidak ada.");
        }
    }

    @Override
    public void hapus(String kodeBarang) throws KesalahanBasisDataException {
        String sql = "DELETE FROM barang WHERE kode_barang = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, kodeBarang);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw Galat.dari(e, "Gagal menghapus barang " + kodeBarang,
                    "Barang " + kodeBarang + " tidak bisa dihapus karena sudah tercatat di nota penjualan.");
        }
    }

    @Override
    public Optional<Barang> cariKode(String kodeBarang) throws KesalahanBasisDataException {
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "WHERE b.kode_barang = ?")) {
            ps.setString(1, kodeBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(bentukBarang(rs));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari barang " + kodeBarang, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Barang> semua() throws KesalahanBasisDataException {
        List<Barang> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(SELECT + "ORDER BY b.kode_barang");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(bentukBarang(rs));
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca daftar barang", e);
        }
        return hasil;
    }

    @Override
    public List<Barang> cariNama(String kata) throws KesalahanBasisDataException {
        List<Barang> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(
                SELECT + "WHERE b.nama LIKE ? OR b.kode_barang LIKE ? ORDER BY b.kode_barang")) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(bentukBarang(rs));
                }
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari barang", e);
        }
        return hasil;
    }

    @Override
    public String namaSumber() {
        return "MySQL (basis data sikelon)";
    }
}
