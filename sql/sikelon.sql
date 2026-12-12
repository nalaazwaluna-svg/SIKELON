-- Skema basis data SIKELON. Jalankan berkas ini lebih dulu,
-- lalu jalankan sql/data_contoh.sql untuk mengisi data uji.
-- Memerlukan MySQL 8.0.16 ke atas agar CHECK ikut ditegakkan.
-- Dibuat dengan bantuan AI (kerangka CREATE TABLE dari docs/rancangan_database.md).

CREATE DATABASE IF NOT EXISTS sikelon
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE sikelon;

DROP TABLE IF EXISTS detail_penjualan;
DROP TABLE IF EXISTS penjualan;
DROP TABLE IF EXISTS barang;
DROP TABLE IF EXISTS pemasok;
DROP TABLE IF EXISTS kategori;

CREATE TABLE kategori (
  id_kategori INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nama        VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE pemasok (
  id_pemasok INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  nama       VARCHAR(80) NOT NULL,
  telepon    VARCHAR(20) NULL,
  alamat     VARCHAR(120) NULL
) ENGINE=InnoDB;

CREATE TABLE barang (
  kode_barang     VARCHAR(12) NOT NULL PRIMARY KEY,
  nama            VARCHAR(80) NOT NULL,
  jenis           VARCHAR(10) NOT NULL,
  harga_ecer      INT NOT NULL,
  stok            INT NOT NULL DEFAULT 0,
  stok_minimum    INT NOT NULL DEFAULT 5,
  tgl_kedaluwarsa DATE NULL,
  id_kategori     INT NOT NULL,
  id_pemasok      INT NOT NULL,
  CONSTRAINT ck_barang_jenis   CHECK (jenis IN ('MAKANAN', 'OBAT', 'UMUM')),
  CONSTRAINT ck_barang_harga   CHECK (harga_ecer > 0),
  CONSTRAINT ck_barang_stok    CHECK (stok >= 0),
  CONSTRAINT ck_barang_minimum CHECK (stok_minimum >= 0),
  CONSTRAINT fk_barang_kategori FOREIGN KEY (id_kategori) REFERENCES kategori (id_kategori),
  CONSTRAINT fk_barang_pemasok  FOREIGN KEY (id_pemasok)  REFERENCES pemasok (id_pemasok)
) ENGINE=InnoDB;

CREATE TABLE penjualan (
  no_nota     VARCHAR(20) NOT NULL PRIMARY KEY,
  tanggal     DATETIME NOT NULL,
  jenis_harga VARCHAR(10) NOT NULL DEFAULT 'ECER',
  total       INT NOT NULL DEFAULT 0,
  CONSTRAINT ck_penjualan_jenis CHECK (jenis_harga IN ('ECER', 'GROSIR', 'MEMBER'))
) ENGINE=InnoDB;

CREATE TABLE detail_penjualan (
  id_detail    INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  no_nota      VARCHAR(20) NOT NULL,
  kode_barang  VARCHAR(12) NOT NULL,
  jumlah       INT NOT NULL,
  harga_satuan INT NOT NULL,
  CONSTRAINT ck_detail_jumlah CHECK (jumlah > 0),
  CONSTRAINT uq_detail_nota_barang UNIQUE (no_nota, kode_barang),
  CONSTRAINT fk_detail_nota   FOREIGN KEY (no_nota) REFERENCES penjualan (no_nota) ON DELETE CASCADE,
  CONSTRAINT fk_detail_barang FOREIGN KEY (kode_barang) REFERENCES barang (kode_barang)
) ENGINE=InnoDB;
