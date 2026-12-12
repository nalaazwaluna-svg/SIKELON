package gui;

// [AI] Dibantu Claude: tampilan kasir. View hanya mengumpulkan masukan (kode, jumlah, jenis harga)
// dan memanggil KontrolPenjualan; seluruh pemeriksaan dilakukan di controller.

import aturan.JenisHarga;
import kontrol.KontrolPenjualan;
import model.Barang;
import model.Penjualan;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class PanelPenjualan extends JPanel {
    private final KontrolPenjualan kontrol;
    private final Runnable setelahTersimpan;
    private final JComboBox<Barang> pilihBarang = new JComboBox<>();
    private final JTextField isiJumlah = new JTextField("1", 5);
    private final JComboBox<JenisHarga> pilihJenis = new JComboBox<>(JenisHarga.values());
    private final TableModelDetail modelTabel = new TableModelDetail();
    private final JTable tabel = new JTable(modelTabel);
    private final JLabel labelTotal = new JLabel("Total: Rp 0");

    /** @param setelahTersimpan dijalankan setelah nota tersimpan, misalnya untuk memuat ulang tabel stok */
    public PanelPenjualan(KontrolPenjualan kontrol, Runnable setelahTersimpan) {
        this.kontrol = kontrol;
        this.setelahTersimpan = setelahTersimpan;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        pilihBarang.setPrototypeDisplayValue(null);
        pilihBarang.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks,
                                                          boolean dipilih, boolean fokus) {
                Component c = super.getListCellRendererComponent(list, nilai, indeks, dipilih, fokus);
                if (nilai instanceof Barang b) {
                    setText(b.getKodeBarang() + "  " + b.getNama() + "  (stok " + b.getStok() + ")");
                }
                return c;
            }
        });

        JButton tombolTambah = new JButton("Tambah ke Nota");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Barang"));
        atas.add(pilihBarang);
        atas.add(new JLabel("Jumlah"));
        atas.add(isiJumlah);
        atas.add(new JLabel("Jenis harga"));
        atas.add(pilihJenis);
        atas.add(tombolTambah);

        JButton tombolHapusBaris = new JButton("Hapus Baris");
        JButton tombolKosong = new JButton("Kosongkan");
        JButton tombolSimpan = new JButton("Simpan Nota");
        labelTotal.setFont(labelTotal.getFont().deriveFont(Font.BOLD, 18f));
        JPanel bawah = new JPanel(new BorderLayout());
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        kiri.add(tombolHapusBaris);
        kiri.add(tombolKosong);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        kanan.add(labelTotal);
        kanan.add(tombolSimpan);
        bawah.add(kiri, BorderLayout.WEST);
        bawah.add(kanan, BorderLayout.EAST);

        tabel.setRowHeight(24);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tombolTambah.addActionListener(e -> aksiTambah());
        isiJumlah.addActionListener(e -> aksiTambah());
        pilihJenis.addActionListener(e -> aksiGantiJenis());
        tombolHapusBaris.addActionListener(e -> aksiHapusBaris());
        tombolKosong.addActionListener(e -> { kontrol.kosongkan(); segarkanNota(); });
        tombolSimpan.addActionListener(e -> aksiSimpan());
    }

    /** Memuat daftar barang untuk pilihan kasir. Dipanggil saat awal dan setiap stok berubah. */
    public void muatBarang() {
        Kerja.jalankan(this, kontrol::daftarBarang, this::isiPilihan);
    }

    private void isiPilihan(List<Barang> daftar) {
        Object dipilih = pilihBarang.getSelectedItem();
        pilihBarang.removeAllItems();
        for (Barang b : daftar) {
            pilihBarang.addItem(b);
        }
        // pertahankan pilihan kasir sebelumnya bila barangnya masih ada
        if (dipilih instanceof Barang lama) {
            for (Barang b : daftar) {
                if (b.getKodeBarang().equals(lama.getKodeBarang())) {
                    pilihBarang.setSelectedItem(b);
                    break;
                }
            }
        }
    }

    private void aksiTambah() {
        Barang b = (Barang) pilihBarang.getSelectedItem();
        String kode = (b == null) ? "" : b.getKodeBarang();
        String jumlah = isiJumlah.getText();
        Kerja.jalankan(this, () -> { kontrol.tambahItem(kode, jumlah); return Boolean.TRUE; },
                ok -> {
                    isiJumlah.setText("1");
                    segarkanNota();
                });
    }

    private void aksiGantiJenis() {
        kontrol.setJenisHarga((JenisHarga) pilihJenis.getSelectedItem());
        segarkanNota();
    }

    private void aksiHapusBaris() {
        int baris = tabel.getSelectedRow();
        if (baris >= 0) {
            kontrol.hapusItem(tabel.convertRowIndexToModel(baris));
            segarkanNota();
        }
    }

    private void aksiSimpan() {
        Kerja.jalankan(this, kontrol::simpan, this::notaTersimpan);
    }

    private void notaTersimpan(Penjualan p) {
        segarkanNota();
        Tampil.info(this, "Nota " + p.getNoNota() + " tersimpan.\nTotal " + Tampil.rupiah(p.total()));
        muatBarang();
        setelahTersimpan.run();
    }

    // menampilkan ulang isi draf; harga mengikuti jenis harga yang sedang dipilih
    private void segarkanNota() {
        Penjualan p = kontrol.pratinjau();
        modelTabel.muat(p.getDetail());
        labelTotal.setText("Total: " + Tampil.rupiah(p.total()));
    }
}
