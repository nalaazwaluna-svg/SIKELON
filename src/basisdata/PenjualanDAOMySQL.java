package basisdata;

// [AI] Dibantu Claude: implementasi MySQL, terutama transaksi simpan() (auto-commit dimatikan,
// commit bila semua berhasil, rollback bila gagal) dan pengurangan stok yang dijaga kondisi.

import aturan.JenisHarga;
import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.DetailPenjualan;
import model.Penjualan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PenjualanDAOMySQL implements PenjualanDAO {

    private Connection koneksi() throws SQLException {
        return KoneksiDB.getInstance().getKoneksi();
    }

    @Override
    public void simpan(Penjualan p) throws KesalahanBasisDataException, StokTidakCukupException {
        // Transaksi memakai koneksi tersendiri, supaya pembacaan dari thread lain
        // (misalnya pemantau stok) tidak ikut masuk ke dalam transaksi ini.
        Connection k = null;
        try {
            k = KoneksiDB.getInstance().bukaKoneksiBaru();
            k.setAutoCommit(false);

            tulisNota(k, p);
            for (DetailPenjualan d : p.getDetail()) {
                tulisDetail(k, p.getNoNota(), d);
                kurangiStokDiDB(k, d);
            }
            k.commit();
        } catch (StokTidakCukupException e) {
            batalkan(k, e);
            throw e;
        } catch (SQLException e) {
            batalkan(k, e);
            throw Galat.dari(e, "Nota " + p.getNoNota() + " gagal disimpan. Tidak ada data yang berubah.",
                    "Nota " + p.getNoNota() + " gagal disimpan karena nomor nota sudah ada atau barangnya tidak terdaftar.");
        } finally {
            tutup(k);
        }
    }

    private void tulisNota(Connection k, Penjualan p) throws SQLException {
        String sql = "INSERT INTO penjualan (no_nota, tanggal, jenis_harga, total) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, p.getNoNota());
            ps.setTimestamp(2, Timestamp.valueOf(p.getTanggal()));
            ps.setString(3, p.getJenisHarga().name());
            ps.setInt(4, p.total());
            ps.executeUpdate();
        }
    }

    private void tulisDetail(Connection k, String noNota, DetailPenjualan d) throws SQLException {
        String sql = "INSERT INTO detail_penjualan (no_nota, kode_barang, jumlah, harga_satuan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, noNota);
            ps.setString(2, d.getBarang().getKodeBarang());
            ps.setInt(3, d.getJumlah());
            ps.setInt(4, d.getHargaSatuan());
            ps.executeUpdate();
        }
    }

    /**
     * Syarat "stok >= ?" ikut di perintah UPDATE. Bila stok di database sudah
     * berkurang oleh transaksi lain, tidak ada baris yang berubah dan kita tahu stoknya kurang.
     */
    private void kurangiStokDiDB(Connection k, DetailPenjualan d) throws SQLException, StokTidakCukupException {
        String sql = "UPDATE barang SET stok = stok - ? WHERE kode_barang = ? AND stok >= ?";
        try (PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setInt(1, d.getJumlah());
            ps.setString(2, d.getBarang().getKodeBarang());
            ps.setInt(3, d.getJumlah());
            if (ps.executeUpdate() == 0) {
                throw new StokTidakCukupException(d.getBarang().getNama(),
                        stokSaatIni(k, d.getBarang().getKodeBarang()), d.getJumlah());
            }
        }
    }

    private int stokSaatIni(Connection k, String kode) throws SQLException {
        try (PreparedStatement ps = k.prepareStatement("SELECT stok FROM barang WHERE kode_barang = ?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("stok") : 0;
            }
        }
    }

    private void batalkan(Connection k, Exception asal) {
        if (k == null) { return; }
        try {
            k.rollback();
        } catch (SQLException e2) {
            asal.addSuppressed(e2); // galat rollback tidak dibuang, ditempelkan ke galat asal
        }
    }

    private void tutup(Connection k) {
        if (k == null) { return; }
        try {
            k.close();
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi transaksi: " + e.getMessage());
        }
    }

    @Override
    public Optional<Penjualan> cariNota(String noNota) throws KesalahanBasisDataException {
        String sql = "SELECT no_nota, tanggal, jenis_harga FROM penjualan WHERE no_nota = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, noNota);
            List<Penjualan> hasil = ambilNota(ps);
            return hasil.isEmpty() ? Optional.empty() : Optional.of(hasil.get(0));
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari nota " + noNota, e);
        }
    }

    @Override
    public List<Penjualan> semua() throws KesalahanBasisDataException {
        String sql = "SELECT no_nota, tanggal, jenis_harga FROM penjualan ORDER BY tanggal DESC, no_nota DESC";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            return ambilNota(ps);
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca riwayat penjualan", e);
        }
    }

    @Override
    public List<Penjualan> antara(LocalDate dari, LocalDate sampai) throws KesalahanBasisDataException {
        // batas atas dibuat eksklusif (awal hari berikutnya) supaya seluruh hari terakhir ikut
        String sql = "SELECT no_nota, tanggal, jenis_harga FROM penjualan "
                   + "WHERE tanggal >= ? AND tanggal < ? ORDER BY tanggal, no_nota";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(dari.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(sampai.plusDays(1).atStartOfDay()));
            return ambilNota(ps);
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal membaca penjualan per tanggal", e);
        }
    }

    @Override
    public int jumlahNotaPada(LocalDate tanggal) throws KesalahanBasisDataException {
        String sql = "SELECT COUNT(*) FROM penjualan WHERE tanggal >= ? AND tanggal < ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(tanggal.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(tanggal.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menghitung nota hari ini", e);
        }
    }

    private List<Penjualan> ambilNota(PreparedStatement psHeader) throws SQLException {
        List<Penjualan> hasil = new ArrayList<>();
        try (ResultSet rs = psHeader.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Penjualan(rs.getString("no_nota"),
                        rs.getTimestamp("tanggal").toLocalDateTime(),
                        JenisHarga.valueOf(rs.getString("jenis_harga"))));
            }
        }
        for (Penjualan p : hasil) {
            muatDetail(p);
        }
        return hasil;
    }

    private void muatDetail(Penjualan p) throws SQLException {
        String sql = "SELECT d.jumlah, d.harga_satuan, " + BarangDAOMySQL.KOLOM_BARANG
                   + "FROM detail_penjualan d "
                   + "JOIN barang b ON b.kode_barang = d.kode_barang "
                   + "JOIN kategori k ON k.id_kategori = b.id_kategori "
                   + "JOIN pemasok p ON p.id_pemasok = b.id_pemasok "
                   + "WHERE d.no_nota = ? ORDER BY d.id_detail";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, p.getNoNota());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    p.tambahDetailTercatat(BarangDAOMySQL.bentukBarang(rs),
                            rs.getInt("jumlah"), rs.getInt("harga_satuan"));
                }
            }
        }
    }
}
