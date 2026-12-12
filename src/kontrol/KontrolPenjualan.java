package kontrol;

// [AI] Dibantu Claude: controller Penjualan. Menyimpan draf nota (keranjang kasir), memvalidasi
// masukan, membentuk Penjualan, lalu menyerahkannya ke PenjualanDAO.

import aturan.JenisHarga;
import basisdata.BarangDAO;
import basisdata.PenjualanDAO;
import eksepsi.BarangTidakDitemukanException;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import eksepsi.StokTidakCukupException;
import model.Barang;
import model.Penjualan;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Controller Penjualan. Tidak boleh menyebut komponen Swing. */
public class KontrolPenjualan {

    // satu baris pada draf nota yang belum disimpan
    private static class ItemDraf {
        Barang barang;
        int jumlah;

        ItemDraf(Barang barang, int jumlah) {
            this.barang = barang;
            this.jumlah = jumlah;
        }
    }

    private final BarangDAO barangDao;
    private final PenjualanDAO penjualanDao;
    private final List<ItemDraf> draf = new ArrayList<>();
    private JenisHarga jenisHarga = JenisHarga.ECER;

    public KontrolPenjualan(BarangDAO barangDao, PenjualanDAO penjualanDao) {
        this.barangDao = barangDao;
        this.penjualanDao = penjualanDao;
    }

    public JenisHarga getJenisHarga() {
        return jenisHarga;
    }

    /** Mengganti jenis harga. Harga seluruh baris di draf otomatis ikut berubah saat pratinjau(). */
    public void setJenisHarga(JenisHarga jenisHarga) {
        this.jenisHarga = jenisHarga;
    }

    /**
     * Menambah satu barang ke draf nota.
     *
     * @throws DataTidakValidException        kode kosong, jumlah bukan angka bulat atau nol, atau barang kedaluwarsa
     * @throws BarangTidakDitemukanException  kode tidak ada di database
     * @throws StokTidakCukupException        jumlah (termasuk yang sudah di draf) melebihi stok
     */
    public void tambahItem(String kodeBarang, String jumlahTeks)
            throws KesalahanBasisDataException, DataTidakValidException,
                   BarangTidakDitemukanException, StokTidakCukupException {
        String kode = kodeBarang == null ? "" : kodeBarang.trim();
        if (kode.isEmpty()) {
            throw new DataTidakValidException("Kode barang", "Pilih atau isi kode barang lebih dulu.");
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(jumlahTeks == null ? "" : jumlahTeks.trim());
        } catch (NumberFormatException e) {
            throw new DataTidakValidException("Jumlah", "Jumlah harus berupa angka bulat, contoh 3.");
        }
        if (jumlah <= 0) {
            throw new DataTidakValidException("Jumlah", "Jumlah harus lebih dari nol.");
        }

        Barang barang = barangDao.cariKode(kode).orElseThrow(() -> new BarangTidakDitemukanException(kode));
        ItemDraf ada = cariDiDraf(kode);
        int butuh = (ada == null ? 0 : ada.jumlah) + jumlah;

        if (butuh > barang.getStok()) {
            throw new StokTidakCukupException(barang.getNama(), barang.getStok(), butuh);
        }
        if (!barang.siapDijual()) {
            throw new DataTidakValidException("Barang", barang.getNama() + " tidak bisa dijual karena sudah kedaluwarsa.");
        }

        if (ada == null) {
            draf.add(new ItemDraf(barang, jumlah));
        } else {
            ada.barang = barang;
            ada.jumlah = butuh;
        }
    }

    public void hapusItem(int indeks) {
        if (indeks >= 0 && indeks < draf.size()) {
            draf.remove(indeks);
        }
    }

    public void kosongkan() {
        draf.clear();
    }

    public boolean drafKosong() {
        return draf.isEmpty();
    }

    /** Nota sementara (belum bernomor) berisi isi draf, lengkap dengan harga dan total saat ini. */
    public Penjualan pratinjau() {
        Penjualan p = new Penjualan("(draf)", LocalDateTime.now(), jenisHarga);
        for (ItemDraf item : draf) {
            p.tambahDetail(item.barang, item.jumlah);
        }
        return p;
    }

    /**
     * Menyimpan draf menjadi nota. Stok berkurang di database dalam satu transaksi
     * bersama notanya. Draf dikosongkan hanya bila penyimpanan berhasil.
     */
    public Penjualan simpan()
            throws KesalahanBasisDataException, DataTidakValidException, StokTidakCukupException {
        if (draf.isEmpty()) {
            throw new DataTidakValidException("Nota", "Nota masih kosong. Tambahkan minimal satu barang.");
        }
        LocalDateTime sekarang = LocalDateTime.now();
        Penjualan p = new Penjualan(buatNomorNota(sekarang.toLocalDate()), sekarang, jenisHarga);
        for (ItemDraf item : draf) {
            p.tambahDetail(item.barang, item.jumlah);
        }
        penjualanDao.simpan(p);
        draf.clear();
        return p;
    }

    public List<Barang> daftarBarang() throws KesalahanBasisDataException {
        return barangDao.semua();
    }

    /** Nota pada rentang tanggal. Masukan berupa teks tahun-bulan-tanggal, contoh 2026-11-21. */
    public List<Penjualan> riwayat(String dariTeks, String sampaiTeks)
            throws KesalahanBasisDataException, DataTidakValidException {
        LocalDate dari = tanggal(dariTeks);
        LocalDate sampai = tanggal(sampaiTeks);
        if (dari.isAfter(sampai)) {
            throw new DataTidakValidException("Tanggal", "Tanggal awal tidak boleh sesudah tanggal akhir.");
        }
        return penjualanDao.antara(dari, sampai);
    }

    private LocalDate tanggal(String teks) throws DataTidakValidException {
        try {
            return LocalDate.parse(teks == null ? "" : teks.trim());
        } catch (DateTimeParseException e) {
            throw new DataTidakValidException("Tanggal",
                    "Tanggal harus berbentuk tahun-bulan-tanggal, contoh 2026-11-21.");
        }
    }

    // contoh hasil: NT-20261110-001
    private String buatNomorNota(LocalDate tanggal) throws KesalahanBasisDataException {
        int urutan = penjualanDao.jumlahNotaPada(tanggal) + 1;
        return String.format("NT-%s-%03d", tanggal.format(DateTimeFormatter.BASIC_ISO_DATE), urutan);
    }

    private ItemDraf cariDiDraf(String kode) {
        for (ItemDraf item : draf) {
            if (item.barang.getKodeBarang().equals(kode)) {
                return item;
            }
        }
        return null;
    }
}
