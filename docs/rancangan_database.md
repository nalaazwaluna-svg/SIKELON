# Rancangan Database SIKELON (nama database: `sikelon`)

Rancangan ini mengikuti class diagram awal. Kamu yang menulis `CREATE TABLE`-nya
dari tabel di bawah (contoh bentuknya ada di Job Sheet 8, tabel `alat`).
Engine InnoDB, charset utf8mb4 (seperti `sipalab.sql`).

## Tabel `kategori`
| Kolom | Tipe | Aturan |
|---|---|---|
| id_kategori | INT | PK, AUTO_INCREMENT |
| nama | VARCHAR(50) | NOT NULL, UNIQUE |

## Tabel `pemasok`
| Kolom | Tipe | Aturan |
|---|---|---|
| id_pemasok | INT | PK, AUTO_INCREMENT |
| nama | VARCHAR(80) | NOT NULL |
| telepon | VARCHAR(20) | NULL |
| alamat | VARCHAR(120) | NULL |

## Tabel `barang`
| Kolom | Tipe | Aturan |
|---|---|---|
| kode_barang | VARCHAR(12) | PK (contoh BRG-001) |
| nama | VARCHAR(80) | NOT NULL |
| jenis | VARCHAR(10) | NOT NULL, nilai: MAKANAN, OBAT, UMUM |
| harga_ecer | INT | NOT NULL, CHECK (harga_ecer > 0) |
| stok | INT | NOT NULL, DEFAULT 0, CHECK (stok >= 0) |
| stok_minimum | INT | NOT NULL, DEFAULT 5, CHECK (stok_minimum >= 0) |
| tgl_kedaluwarsa | DATE | NULL (kosong untuk jenis UMUM) |
| id_kategori | INT | NOT NULL, FK ke kategori(id_kategori) |
| id_pemasok | INT | NOT NULL, FK ke pemasok(id_pemasok) |

## Tabel `penjualan`
| Kolom | Tipe | Aturan |
|---|---|---|
| no_nota | VARCHAR(20) | PK (contoh NT-20261110-001) |
| tanggal | DATETIME | NOT NULL |
| jenis_harga | VARCHAR(10) | NOT NULL, DEFAULT 'ECER', nilai: ECER, GROSIR, MEMBER |
| total | INT | NOT NULL, DEFAULT 0 |

## Tabel `detail_penjualan`
| Kolom | Tipe | Aturan |
|---|---|---|
| id_detail | INT | PK, AUTO_INCREMENT |
| no_nota | VARCHAR(20) | NOT NULL, FK ke penjualan(no_nota), ON DELETE CASCADE |
| kode_barang | VARCHAR(12) | NOT NULL, FK ke barang(kode_barang) |
| jumlah | INT | NOT NULL, CHECK (jumlah > 0) |
| harga_satuan | INT | NOT NULL |
| (tambahan) | | UNIQUE (no_nota, kode_barang): satu barang satu baris per nota |

## Alasan keputusan rancangan (siapkan untuk tanya jawab)
1. **Satu tabel `barang` untuk semua turunan.** Kolom `jenis` menjadi penanda untuk memilih
   `BarangMakanan`, `BarangObat`, atau `BarangUmum` saat membaca dari database
   (sama seperti `bentukAlat` di Job Sheet 8). `tgl_kedaluwarsa` boleh NULL karena
   jenis UMUM tidak punya.
2. **`harga_satuan` disalin ke detail.** Harga barang bisa berubah, tetapi nota lama
   tidak boleh ikut berubah. Harga yang tercatat adalah harga saat transaksi.
3. **`ON DELETE CASCADE` hanya di detail.** Detail tidak ada tanpa notanya (komposisi pada class
   diagram). Barang, kategori, dan pemasok tidak ikut terhapus dengan cara itu, sehingga data
   yang masih dipakai tidak bisa dihapus begitu saja (aplikasi harus menangkap kesalahannya).
4. **`total` disimpan di `penjualan`.** Ini penyederhanaan agar laporan mudah. Nilainya
   hasil penjumlahan `jumlah x harga_satuan` seluruh detail.
5. **`jenis_harga` menentukan Strategy.** ECER, GROSIR, MEMBER dipetakan ke `HargaEcer`,
   `HargaGrosir`, `HargaMember` pada paket `aturan`.

## Pemetaan syarat Sistem Informasi
- Tiga entitas utama berelasi: barang, pemasok, penjualan (+ kategori dan detail).
- Transaksi yang mengubah data lain: menyimpan penjualan mengurangi `barang.stok`
  (jalankan dalam satu transaksi: commit bila semua berhasil, rollback bila gagal).
- Laporan ekspor: rekap penjualan per hari atau daftar barang hampir habis.

## Catatan perubahan pada model
Kerangka `model` perlu kelas ketiga: `BarangUmum` (sudah ditambahkan sebagai berkas kosong).
Interface `BisaKedaluwarsa` hanya dipasang pada `BarangMakanan` dan `BarangObat`.
Itu justru alasan nyata interface-nya ada (sabun tidak kedaluwarsa).
