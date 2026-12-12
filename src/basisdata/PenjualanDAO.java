package basisdata;

// [AI] Dibantu Claude: antarmuka DAO Penjualan, tanpa istilah JDBC.

import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.Penjualan;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PenjualanDAO {

    /**
     * Menyimpan nota beserta seluruh detailnya DAN mengurangi stok barang,
     * sebagai satu kesatuan. Bila salah satu langkah gagal, semuanya dibatalkan.
     *
     * @throws StokTidakCukupException bila stok di penyimpanan ternyata sudah kurang
     */
    void simpan(Penjualan penjualan) throws KesalahanBasisDataException, StokTidakCukupException;

    Optional<Penjualan> cariNota(String noNota) throws KesalahanBasisDataException;

    /** Seluruh nota, yang terbaru di atas. */
    List<Penjualan> semua() throws KesalahanBasisDataException;

    /** Nota pada rentang tanggal tersebut, batas awal dan akhir sama-sama ikut. */
    List<Penjualan> antara(LocalDate dari, LocalDate sampai) throws KesalahanBasisDataException;

    /** Banyaknya nota pada tanggal tersebut, dipakai untuk membuat nomor nota berikutnya. */
    int jumlahNotaPada(LocalDate tanggal) throws KesalahanBasisDataException;
}
