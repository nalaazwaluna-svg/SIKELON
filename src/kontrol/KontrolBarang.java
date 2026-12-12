package kontrol;

// [AI] Dibantu Claude: controller Barang (validasi, CRUD, pencarian, penyaringan dengan lambda).

import basisdata.BarangDAO;
import basisdata.KategoriDAO;
import eksepsi.BarangTidakDitemukanException;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import model.Barang;
import model.BarangMakanan;
import model.BarangObat;
import model.BarangUmum;
import model.BisaKedaluwarsa;
import model.Kategori;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Controller Barang. Tidak boleh menyebut komponen Swing. */
public class KontrolBarang {
    private static final int TAHUN_TERENDAH = 2000;
    private static final int TAHUN_TERJAUH_KE_DEPAN = 10;

    private final BarangDAO dao;
    private final KategoriDAO kategoriDao;

    public KontrolBarang(BarangDAO dao, KategoriDAO kategoriDao) {
        this.dao = dao;
        this.kategoriDao = kategoriDao;
    }

    // ---------- pembacaan ----------

    public List<Barang> semua() throws KesalahanBasisDataException {
        return dao.semua();
    }

    /** Kata kosong berarti tampilkan semuanya. */
    public List<Barang> cari(String kata) throws KesalahanBasisDataException {
        if (kata == null || kata.isBlank()) {
            return dao.semua();
        }
        return dao.cariNama(kata.trim());
    }

    public Barang ambil(String kode) throws KesalahanBasisDataException, BarangTidakDitemukanException {
        return dao.cariKode(kode).orElseThrow(() -> new BarangTidakDitemukanException(kode));
    }

    public List<Kategori> daftarKategori() throws KesalahanBasisDataException {
        return kategoriDao.semua();
    }

    /** Mengurutkan salinan daftar, daftar aslinya tidak diubah. */
    public List<Barang> urut(List<Barang> daftar, Comparator<Barang> pembanding) {
        List<Barang> salinan = new ArrayList<>(daftar);
        salinan.sort(pembanding);
        return salinan;
    }

    public List<Barang> daftarMenipis() throws KesalahanBasisDataException {
        return dao.semua().stream().filter(Barang::stokMenipis).toList();
    }

    public List<Barang> daftarKedaluwarsa() throws KesalahanBasisDataException {
        // instanceof hanya untuk menyaring kemampuan tambahan, bukan menanyakan jenis
        return dao.semua().stream()
                .filter(b -> b instanceof BisaKedaluwarsa k && k.sudahKedaluwarsa())
                .toList();
    }

    // ---------- perubahan data ----------

    public void tambah(FormBarang form) throws KesalahanBasisDataException, DataTidakValidException {
        Barang baru = bentuk(form);
        if (dao.cariKode(baru.getKodeBarang()).isPresent()) {
            throw new DataTidakValidException("Kode barang",
                    "Kode " + baru.getKodeBarang() + " sudah dipakai barang lain. Gunakan kode yang berbeda.");
        }
        dao.simpan(baru);
    }

    public void perbarui(FormBarang form)
            throws KesalahanBasisDataException, DataTidakValidException, BarangTidakDitemukanException {
        Barang diubah = bentuk(form);
        ambil(diubah.getKodeBarang()); // pastikan memang ada
        dao.perbarui(diubah);
    }

    public void hapus(String kode) throws KesalahanBasisDataException, BarangTidakDitemukanException {
        ambil(kode);
        dao.hapus(kode);
    }

    /** Stok masuk dari pemasok. */
    public void tambahStok(String kode, String jumlahTeks)
            throws KesalahanBasisDataException, BarangTidakDitemukanException, DataTidakValidException {
        int jumlah = angka("Jumlah stok masuk", jumlahTeks, "50");
        if (jumlah <= 0) {
            throw new DataTidakValidException("Jumlah stok masuk", "Jumlah stok masuk harus lebih dari nol.");
        }
        Barang b = ambil(kode);
        b.tambahStok(jumlah);
        dao.perbarui(b);
    }

    // ---------- validasi ----------

    /** Memeriksa masukan form lalu membentuk objek turunan Barang yang sesuai jenisnya. */
    public Barang bentuk(FormBarang f) throws DataTidakValidException {
        String kode = f.kode() == null ? "" : f.kode().trim();
        if (kode.isEmpty()) {
            throw new DataTidakValidException("Kode barang", "Kode barang tidak boleh kosong, contoh BRG-001.");
        }
        if (kode.length() > 12) {
            throw new DataTidakValidException("Kode barang", "Kode barang maksimal 12 karakter, contoh BRG-001.");
        }
        String nama = f.nama() == null ? "" : f.nama().trim();
        if (nama.isEmpty()) {
            throw new DataTidakValidException("Nama", "Nama barang tidak boleh kosong.");
        }
        if (nama.length() > 80) {
            throw new DataTidakValidException("Nama", "Nama barang maksimal 80 karakter.");
        }

        int harga = angka("Harga eceran", f.hargaEcer(), "3500");
        if (harga <= 0) {
            throw new DataTidakValidException("Harga eceran", "Harga eceran harus lebih dari nol.");
        }
        int stok = angka("Stok", f.stok(), "20");
        if (stok < 0) {
            throw new DataTidakValidException("Stok", "Stok tidak boleh negatif.");
        }
        int minimum = angka("Stok minimum", f.stokMinimum(), "5");
        if (minimum < 0) {
            throw new DataTidakValidException("Stok minimum", "Stok minimum tidak boleh negatif.");
        }
        if (f.kategori() == null) {
            throw new DataTidakValidException("Kategori", "Pilih kategori barang lebih dulu.");
        }
        if (f.pemasok() == null) {
            throw new DataTidakValidException("Pemasok", "Pilih pemasok barang lebih dulu.");
        }

        String jenis = f.jenis() == null ? "" : f.jenis().trim().toUpperCase();
        return switch (jenis) {
            case "MAKANAN" -> new BarangMakanan(kode, nama, harga, stok, minimum,
                    f.kategori(), f.pemasok(), tanggal(f.tglKedaluwarsa()));
            case "OBAT" -> new BarangObat(kode, nama, harga, stok, minimum,
                    f.kategori(), f.pemasok(), tanggal(f.tglKedaluwarsa()));
            case "UMUM" -> new BarangUmum(kode, nama, harga, stok, minimum, f.kategori(), f.pemasok());
            default -> throw new DataTidakValidException("Jenis",
                    "Jenis barang harus MAKANAN, OBAT, atau UMUM.");
        };
    }

    private int angka(String kolom, String teks, String contoh) throws DataTidakValidException {
        try {
            return Integer.parseInt(teks == null ? "" : teks.trim());
        } catch (NumberFormatException e) {
            throw new DataTidakValidException(kolom, kolom + " harus berupa angka bulat, contoh " + contoh + ".");
        }
    }

    private LocalDate tanggal(String teks) throws DataTidakValidException {
        LocalDate hasil;
        try {
            hasil = LocalDate.parse(teks == null ? "" : teks.trim());
        } catch (DateTimeParseException e) {
            throw new DataTidakValidException("Tanggal kedaluwarsa",
                    "Tanggal kedaluwarsa harus berbentuk tahun-bulan-tanggal, contoh 2027-03-15.");
        }
        int batasAkhir = LocalDate.now().getYear() + TAHUN_TERJAUH_KE_DEPAN;
        if (hasil.getYear() < TAHUN_TERENDAH || hasil.getYear() > batasAkhir) {
            throw new DataTidakValidException("Tanggal kedaluwarsa",
                    "Tahun kedaluwarsa harus di antara " + TAHUN_TERENDAH + " dan " + batasAkhir + ".");
        }
        return hasil;
    }
}
