-- Data contoh SIKELON (hanya INSERT). Jalankan SETELAH tabel kamu buat sendiri.
-- Asumsi harga contoh: GROSIR diskon 10% bila jumlah >= 10, MEMBER diskon 5%.
-- Sesuaikan bila aturan di kelas aturan.* kamu berbeda.
-- Dibuat dengan bantuan AI (data uji). Cantumkan di README bagian Atribusi AI.
USE sikelon;

INSERT INTO kategori (id_kategori, nama) VALUES
 (1, 'Makanan Instan'), (2, 'Minuman'), (3, 'Sembako'), (4, 'Kebersihan'), (5, 'Obat Warung');

INSERT INTO pemasok (id_pemasok, nama, telepon, alamat) VALUES
 (1, 'UD Maju Jaya', '061-0000001', 'Jl. Contoh No. 1, Medan'),
 (2, 'CV Sumatera Niaga', '061-0000002', 'Jl. Contoh No. 2, Medan'),
 (3, 'Grosir Sinar Baru', '061-0000003', 'Jl. Contoh No. 3, Medan'),
 (4, 'Apotek Mitra Farma', '061-0000004', 'Jl. Contoh No. 4, Medan');

-- Catatan uji: BRG-007 stok = minimum (batas), BRG-009 stok 0,
-- BRG-008 hampir kedaluwarsa, BRG-011 sudah kedaluwarsa (per 21 Nov 2026).
INSERT INTO barang (kode_barang, nama, jenis, harga_ecer, stok, stok_minimum, tgl_kedaluwarsa, id_kategori, id_pemasok) VALUES
 ('BRG-001', 'Indomie Goreng', 'MAKANAN', 3500, 120, 24, '2027-03-15', 1, 1),
 ('BRG-002', 'Mie Sedaap Soto', 'MAKANAN', 3300, 80, 24, '2027-02-20', 1, 1),
 ('BRG-003', 'Teh Botol 450 ml', 'MAKANAN', 5000, 48, 12, '2027-01-10', 2, 2),
 ('BRG-004', 'Air Mineral 600 ml', 'MAKANAN', 3000, 96, 24, '2027-06-30', 2, 2),
 ('BRG-005', 'Beras Premium 5 kg', 'MAKANAN', 72000, 15, 5, '2027-05-01', 3, 3),
 ('BRG-006', 'Minyak Goreng 1 L', 'MAKANAN', 18000, 30, 10, '2027-04-12', 3, 3),
 ('BRG-007', 'Gula Pasir 1 kg', 'MAKANAN', 16000, 5, 5, '2027-08-01', 3, 3),
 ('BRG-008', 'Roti Tawar', 'MAKANAN', 15000, 6, 5, '2026-11-25', 1, 4),
 ('BRG-009', 'Susu Kental Manis', 'MAKANAN', 12000, 0, 6, '2027-02-05', 1, 2),
 ('BRG-010', 'Paracetamol 500 mg strip', 'OBAT', 4000, 40, 10, '2027-09-01', 5, 4),
 ('BRG-011', 'Antasida strip', 'OBAT', 3500, 25, 10, '2026-10-30', 5, 4),
 ('BRG-012', 'Sabun Mandi Batang', 'UMUM', 4000, 60, 20, NULL, 4, 1),
 ('BRG-013', 'Deterjen Bubuk 800 g', 'UMUM', 14000, 20, 8, NULL, 4, 1),
 ('BRG-014', 'Sikat Gigi', 'UMUM', 7000, 35, 10, NULL, 4, 1);

INSERT INTO penjualan (no_nota, tanggal, jenis_harga, total) VALUES
 ('NT-20261110-001', '2026-11-10 09:15:00', 'ECER', 20500),
 ('NT-20261112-001', '2026-11-12 14:30:00', 'GROSIR', 96300),
 ('NT-20261115-001', '2026-11-15 18:05:00', 'MEMBER', 53200);

INSERT INTO detail_penjualan (no_nota, kode_barang, jumlah, harga_satuan) VALUES
 ('NT-20261110-001', 'BRG-001', 3, 3500),
 ('NT-20261110-001', 'BRG-003', 2, 5000),
 ('NT-20261112-001', 'BRG-004', 24, 2700),
 ('NT-20261112-001', 'BRG-001', 10, 3150),
 ('NT-20261115-001', 'BRG-006', 2, 17100),
 ('NT-20261115-001', 'BRG-012', 3, 3800),
 ('NT-20261115-001', 'BRG-010', 2, 3800);
