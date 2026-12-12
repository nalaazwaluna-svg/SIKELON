# SIKELON

Sistem Informasi Kasir dan Stok Toko Kelontong dengan Harga Eceran, Grosir, dan Member.

## Deskripsi

SIKELON adalah aplikasi desktop berbasis Java Swing dan MySQL untuk membantu pemilik toko kelontong
mencatat penjualan di kasir serta memantau persediaan barang. Sebelum aplikasi ini ada, pencatatan
nota dan stok dilakukan manual sehingga stok sering tidak sesuai dan barang kedaluwarsa baru
diketahui setelah terlambat. Aplikasi ini dibuat sebagai proyek mandiri mata kuliah Praktik
Pemrograman Berorientasi Objek II, Prodi D-4 Teknologi Rekayasa Perangkat Lunak, Politeknik Negeri Medan.

## Fitur

- Kasir dengan tiga jenis harga (eceran, grosir, member) yang dihitung memakai pattern Strategy.
- Penyimpanan nota dalam satu transaksi: nota, detail, dan pengurangan stok berhasil bersama atau dibatalkan bersama.
- Pengelolaan barang (tambah, ubah, hapus, cari, urut) untuk tiga jenis: makanan, obat, dan umum.
- Penanda baris stok menipis (kuning) dan barang kedaluwarsa atau habis (merah), serta pemantauan berkala di bilah status.
- Pengelolaan pemasok dan riwayat penjualan per rentang tanggal.
- Ekspor laporan barang menipis dan rekap penjualan harian ke berkas CSV.
- Validasi masukan dengan pesan berbahasa awam; aplikasi tidak berhenti mendadak ketika terjadi kesalahan.

## Cara Menjalankan

1. Pasang JDK 17 dan MySQL 8.0.16 atau lebih baru.
2. Jalankan `sql/sikelon.sql`, lalu `sql/data_contoh.sql`, di MySQL Workbench atau terminal.
3. Unduh MySQL Connector/J, simpan sebagai `lib/mysql-connector-j.jar`, dan tambahkan juga ke Libraries di IDE.
4. Bila pengguna atau sandi MySQL bukan `root` tanpa sandi, atur variabel lingkungan
   `SIKELON_DB_USER` dan `SIKELON_DB_PASS` (opsional `SIKELON_DB_URL`) sebelum menjalankan.
5. Jalankan lewat IDE (kelas `Main` pada default package), atau bangun JAR:
   `./build.sh` (macOS/Linux) atau `build.bat` (Windows), lalu `java -jar dist/SIKELON.jar`.
6. Uji tanpa basis data dan tanpa jendela: `java -jar dist/SIKELON.jar konsol`.
7. Pengujian: jalankan kelas pada folder `test` memakai JUnit 5 dari IDE (Test Packages pada NetBeans).

## Struktur Paket

| Paket | Isi |
|---|---|
| `model` | `Barang` (abstract), `BarangMakanan`, `BarangObat`, `BarangUmum`, `BisaKedaluwarsa`, `Kategori`, `Pemasok`, `Penjualan`, `DetailPenjualan` |
| `aturan` | Strategy harga: `AturanHarga`, `HargaEcer`, `HargaGrosir`, `HargaMember`, `JenisHarga` |
| `eksepsi` | `TokoException` beserta empat turunannya |
| `basisdata` | `KoneksiDB` (Singleton), antarmuka DAO dan implementasi MySQL |
| `kontrol` | `KontrolBarang`, `KontrolPemasok`, `KontrolPenjualan`, `PemantauStok`, `FormBarang` |
| `gui` | `JendelaUtama`, panel tiap tab, dialog, dan TableModel |
| `pembanding` | `UrutNama`, `UrutStok` |
| `berkas` | `EksporLaporan` |
| `test` | Pengujian JUnit 5 |
| `docs` | Class diagram, rancangan database, dan catatan rancangan |

## Atribusi AI

Dibantu Claude (Anthropic). Setiap berkas sumber memuat komentar atribusi pada bagian atasnya.
Bagian yang dibantu:

- Class diagram awal, rancangan kelas, rancangan database, dan data contoh (`docs/`, `sql/data_contoh.sql`).
- Kerangka folder, daftar periksa, dan tampilan rancangan (`docs/pratinjau_aplikasi.html`).
- Kode seluruh paket `model`, `aturan`, `eksepsi`, `basisdata`, `kontrol`, `gui`, `pembanding`, `berkas`,
  `Main`, dan `UjiKonsol`, beserta skema `sql/sikelon.sql`, berkas pengujian pada `test/`, dan skrip build.
- Pengujian integrasi terhadap basis data dan uji mutasi dijalankan oleh Claude pada lingkungan terpisah
  (MariaDB), bukan MySQL; hasilnya perlu dicoba ulang oleh penulis pada MySQL sendiri.
