# Perubahan terhadap rancangan awal

Class diagram awal (`class_diagram_awal.svg`) perlu diperbarui menjadi class diagram akhir
sebelum Checkpoint 4. Berikut selisih antara rancangan awal dan kode.

| Perubahan | Alasan |
|---|---|
| `BarangUmum` ditambahkan sebagai turunan `Barang` | Sabun dan deterjen tidak kedaluwarsa, sehingga tidak memasang `BisaKedaluwarsa` |
| `aturan.JenisHarga` (enum) | Menghubungkan kolom `jenis_harga` dengan kelas Strategy; `Penjualan` memegang satu `AturanHarga` |
| `basisdata.KategoriDAO` dan `KategoriDAOMySQL` | Form barang memerlukan daftar kategori |
| `basisdata.Galat` (internal paket) | Menerjemahkan pelanggaran kunci asing menjadi pesan awam |
| `kontrol.FormBarang` (record) | Wadah masukan mentah dari form; angka masih teks karena validasi tugas controller |
| `kontrol.PemantauStok` | Thread berkala (AtomicBoolean, daemon) pelapor stok menipis dan barang kedaluwarsa |
| `gui.Kerja`, `gui.Tampil`, `gui.TableModelDetail`, `PanelStok`, `PanelPemasok`, `PanelRiwayat` | Pembagian tampilan per tab dan pembungkus SwingWorker |
| `UjiKonsol` | Uji Checkpoint 1 tanpa basis data: `java -jar dist/SIKELON.jar konsol` |
| `KoneksiDB.bukaKoneksiBaru()` | Transaksi penjualan memakai koneksi tersendiri agar terisolasi dari thread lain |

## Keputusan aturan yang perlu kamu pahami (akan ditanyakan dosen)
1. Barang dianggap kedaluwarsa mulai tanggal kedaluwarsanya itu sendiri (bukan sehari sesudahnya).
2. Stok menipis bila stok sama dengan atau di bawah stok minimum.
3. Grosir: diskon 10 persen bila jumlah 10 atau lebih; member: diskon 5 persen. Pembulatan ke bawah.
4. Barang yang sama ditambahkan dua kali pada satu nota digabung, lalu harga dihitung ulang dari jumlah gabungan.
5. Pengurangan stok di database dijaga dengan `WHERE stok >= ?`, sehingga stok tidak bisa negatif walau dua kasir menjual bersamaan.
