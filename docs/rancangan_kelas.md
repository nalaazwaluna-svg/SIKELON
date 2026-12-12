# Rancangan Kelas SIKELON (spesifikasi, bukan kode)

Ini panduan isi tiap kotak pada class diagram. Menulis kodenya tugasmu.
Nama dan aturan boleh kamu ubah, asal class diagram, tabel, dan kode tetap sejalan.

## Paket model
| Kelas | Atribut | Method penting (tujuan) |
|---|---|---|
| `Barang` (abstract) | kodeBarang, nama, hargaEcer (int), stok, stokMinimum, kategori, pemasok | `siapDijual()` abstract; `jenis()` abstract (untuk kolom `jenis` di database); `kurangiStok(int)` melempar `StokTidakCukupException`; `tambahStok(int)`; `stokMenipis()` (stok <= stokMinimum); `laporanRingkas()` method berisi yang memanggil `siapDijual()` (dynamic binding, seperti `laporanRingkas` di Job Sheet 3) |
| `BarangMakanan` | tanggalKedaluwarsa (LocalDate) | `siapDijual()`: stok > 0 dan belum kedaluwarsa; mengimplementasikan `BisaKedaluwarsa` |
| `BarangObat` | tanggalKedaluwarsa | sama seperti makanan; boleh punya aturan tambahan sendiri |
| `BarangUmum` | (tidak ada tambahan) | `siapDijual()`: stok > 0; TIDAK memasang `BisaKedaluwarsa` |
| `BisaKedaluwarsa` (interface) | - | `tanggalKedaluwarsa()`, `sudahKedaluwarsa()`; default method `statusKedaluwarsa()` |
| `Kategori` | idKategori, nama | getter |
| `Pemasok` | idPemasok, nama, telepon, alamat | getter |
| `Penjualan` | noNota, tanggal (LocalDateTime), jenisHarga, daftar `DetailPenjualan` | `tambahDetail(...)`; `total()` menjumlahkan seluruh detail (komposisi: detail dibuat di dalam kelas ini) |
| `DetailPenjualan` | barang, jumlah, hargaSatuan | `subtotal()` |

## Paket aturan (Strategy)
| Kelas | Tugas |
|---|---|
| `AturanHarga` (interface) | `hitungHargaSatuan(int hargaEcer, int jumlah)` dan `nama()` |
| `HargaEcer`, `HargaGrosir`, `HargaMember` | satu aturan masing-masing. Dua kemungkinan nyata untuk alasan pattern: aturan grosir berganti saat musim tertentu, program member diganti |

## Paket eksepsi
`TokoException` (induk) dengan `StokTidakCukupException`, `BarangTidakDitemukanException`,
`DataTidakValidException`, dan `KesalahanBasisDataException`. Pesannya berbahasa awam dan
menyebut batas atau contoh yang benar (lihat Job Sheet 6).

## Paket basisdata (DAO)
Tiap entitas utama punya antarmuka DAO dan implementasi MySQL (`PreparedStatement`):
`simpan`, `perbarui`, `hapus`, `cariKode`/`cariId`, `semua`. Antarmuka tidak boleh menyebut JDBC.
Khusus `PenjualanDAO.simpan(...)` adalah transaksi: matikan auto-commit, simpan nota, simpan detail,
kurangi stok barang, lalu commit; bila ada yang gagal, rollback.

## Paket kontrol dan gui
Controller memuat validasi dan logika (kode tidak kosong, harga > 0, stok >= 0, tanggal masuk akal)
dan tidak boleh menyebut komponen Swing. View hanya menyusun komponen, mengumpulkan masukan,
dan menampilkan pesan dari eksepsi. Uji cepat: bila aplikasi dipindah ke console, kelas ini masih
masuk akal? Bila ya, ia bukan view.

## Titik batas yang menarik untuk diuji (JUnit)
Stok tepat sama dengan stok minimum, stok nol, kedaluwarsa hari ini dibanding kemarin,
jumlah grosir tepat 10 dibanding 9, dan menjual melebihi stok (keadaan gagal).
