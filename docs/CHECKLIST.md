# Checklist Proyek Mandiri SIKELON

Dirangkum dari Panduan Proyek Mandiri dan tugas mandiri tiap job sheet.
Centang sendiri setelah benar-benar jalan dan kamu bisa menjelaskannya.

## Checkpoint 1: hierarki kelas, koleksi, eksepsi (syarat 1 sampai 4)
- [ ] abstract class `Barang` dengan minimal dua turunan yang meng-override method
- [ ] satu interface dipakai minimal dua kelas, dipasang hanya pada kelas yang memerlukannya
- [ ] koleksi bertipe induk (`List<Barang>`) diproses tanpa rantai `instanceof`
- [ ] minimal lima kelas domain dengan relasi sesuai class diagram
- [ ] `List` dan `Map` bertipe jelas; satu pengurutan/penyaringan dengan Comparator atau lambda
- [ ] `TokoException` + minimal tiga turunan, pesan mudah dipahami, tidak ada catch kosong

## Checkpoint 2: lapisan data (syarat 5)
- [ ] skrip `sql/sikelon.sql` (tabel + data contoh)
- [ ] CRUD lewat DAO dengan `PreparedStatement`; data tetap ada setelah aplikasi ditutup
- [ ] minimal tiga entitas utama berelasi di basis data, CRUD lengkap + pencarian
- [ ] satu transaksi yang mengubah data lain (stok berkurang saat penjualan)
- [ ] satu laporan yang bisa diekspor ke berkas

## Checkpoint 3: GUI (syarat 6)
- [ ] GUI Swing tersambung ke DAO, validasi masukan jalan
- [ ] pekerjaan berat memakai SwingWorker atau thread yang aman dihentikan

## Job Sheet 11, tugas mandiri
- [ ] satu design pattern dipilih sendiri (rencana awal: Strategy `AturanHarga`)
- [ ] komentar di atas berkas: alasan minimal tiga kalimat
- [ ] sebut dua kemungkinan nyata yang membuat pattern itu perlu
- [ ] periksa pelanggaran MVC (tiga jenis di E.2), perbaiki yang ditemukan
- [ ] commit dan unggah tautan repositori

## Job Sheet 12, tugas mandiri
- [ ] minimal lima kasus uji JUnit
- [ ] minimal dua menguji nilai batas, minimal satu menguji keadaan gagal (`assertThrows`)
- [ ] rusak satu baris kode, pastikan ada tes yang gagal, lalu kembalikan
- [ ] periksa mutu kode dengan daftar E.5, perbaiki tiga temuan
- [ ] commit

## Job Sheet 13 dan penyerahan (checkpoint 4 + demo day)
- [ ] JavaDoc di lima method, menjelaskan aturan yang tidak terlihat dari nama
- [ ] README dengan lima bagian Panduan: deskripsi, fitur, cara menjalankan, struktur paket, atribusi AI (+ README.md untuk GitHub)
- [ ] class diagram akhir sesuai kode (simpan di `docs/`)
- [ ] JAR bisa dijalankan dengan `java -jar`, tag `v1.0`, diunggah ke GitHub Releases
- [ ] `git ls-files` tidak menampilkan berkas hasil kompilasi
- [ ] showcase: deskripsi 2-3 paragraf, 5 tangkapan layar berdata, thumbnail 1200 x 630, video demo maks 3 menit, tautan repositori
- [ ] latihan presentasi 7 menit, minimal dua kali

## Berlaku terus
- [ ] komentar atribusi tepat di atas kode yang dibantu AI, dirangkum di README
- [ ] commit bertahap sejak Minggu 10 dengan pesan yang bermakna
- [ ] tidak ada `instanceof` di perulangan pemroses koleksi; interface/pattern selalu punya alasan
