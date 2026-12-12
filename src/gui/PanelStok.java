package gui;

// [AI] Dibantu Claude: panel daftar stok barang (tabel, cari, urut, CRUD, ekspor barang menipis).

import berkas.EksporLaporan;
import kontrol.FormBarang;
import kontrol.KontrolBarang;
import kontrol.KontrolPemasok;
import model.Barang;
import model.Kategori;
import model.Pemasok;
import pembanding.UrutNama;
import pembanding.UrutStok;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.TableCellRenderer;

public class PanelStok extends JPanel {
    private static final Color LATAR_TIDAK_SIAP = new Color(0xFFD6D6);
    private static final Color LATAR_MENIPIS = new Color(0xFFF3C4);

    private final KontrolBarang kontrol;
    private final KontrolPemasok kontrolPemasok;
    private final TableModelBarang modelTabel = new TableModelBarang();
    private final JTable tabel;
    private final JTextField isiCari = new JTextField(16);
    private final JComboBox<String> pilihUrut = new JComboBox<>(new String[]{"Urut kode", "Urut nama", "Stok tersedikit"});
    private final JLabel labelInfo = new JLabel(" ");
    private List<Barang> daftarSaatIni = List.of();

    public PanelStok(KontrolBarang kontrol, KontrolPemasok kontrolPemasok) {
        this.kontrol = kontrol;
        this.kontrolPemasok = kontrolPemasok;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tabel = new JTable(modelTabel) {
            // warna baris: merah bila tidak siap dijual, kuning bila stok menipis
            @Override
            public Component prepareRenderer(TableCellRenderer r, int baris, int kolom) {
                Component c = super.prepareRenderer(r, baris, kolom);
                if (!isRowSelected(baris)) {
                    Barang b = modelTabel.barisKe(convertRowIndexToModel(baris));
                    if (b != null && !b.siapDijual()) {
                        c.setBackground(LATAR_TIDAK_SIAP);
                    } else if (b != null && b.stokMenipis()) {
                        c.setBackground(LATAR_MENIPIS);
                    } else {
                        c.setBackground(getBackground());
                    }
                }
                return c;
            }
        };
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);

        JButton tombolCari = new JButton("Cari");
        JButton tombolMuat = new JButton("Muat Ulang");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Cari"));
        atas.add(isiCari);
        atas.add(tombolCari);
        atas.add(pilihUrut);
        atas.add(tombolMuat);

        JButton tombolTambah = new JButton("Tambah");
        JButton tombolUbah = new JButton("Ubah");
        JButton tombolHapus = new JButton("Hapus");
        JButton tombolStok = new JButton("Stok Masuk");
        JButton tombolEkspor = new JButton("Ekspor Barang Menipis (CSV)");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(tombolTambah);
        bawah.add(tombolUbah);
        bawah.add(tombolHapus);
        bawah.add(tombolStok);
        bawah.add(tombolEkspor);
        bawah.add(labelInfo);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tombolCari.addActionListener(e -> muatData());
        isiCari.addActionListener(e -> muatData());
        tombolMuat.addActionListener(e -> { isiCari.setText(""); muatData(); });
        pilihUrut.addActionListener(e -> tampilkan(daftarSaatIni));
        tombolTambah.addActionListener(e -> aksiTambah());
        tombolUbah.addActionListener(e -> aksiUbah());
        tombolHapus.addActionListener(e -> aksiHapus());
        tombolStok.addActionListener(e -> aksiStokMasuk());
        tombolEkspor.addActionListener(e -> aksiEkspor());
    }

    /** Dipanggil dari luar (misalnya setelah kasir menyimpan nota) agar stok di layar mengikuti. */
    public void muatData() {
        String kata = isiCari.getText();
        Kerja.jalankan(this, () -> kontrol.cari(kata), this::tampilkan);
    }

    private void tampilkan(List<Barang> daftar) {
        daftarSaatIni = daftar;
        Comparator<Barang> pembanding = switch (pilihUrut.getSelectedIndex()) {
            case 1 -> new UrutNama();
            case 2 -> new UrutStok();
            default -> null; // urutan bawaan dari database (menurut kode)
        };
        modelTabel.muat(pembanding == null ? daftar : kontrol.urut(daftar, pembanding));
        labelInfo.setText("   " + daftar.size() + " barang");
    }

    private Frame jendelaInduk() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    private Barang terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Tampil.info(this, "Pilih satu baris barang terlebih dahulu.");
            return null;
        }
        return modelTabel.barisKe(tabel.convertRowIndexToModel(baris));
    }

    // ---------- tambah dan ubah ----------

    private record DaftarPilihan(List<Kategori> kategori, List<Pemasok> pemasok) { }

    private void aksiTambah() {
        bukaForm(null, false);
    }

    private void aksiUbah() {
        Barang b = terpilih();
        if (b != null) {
            bukaForm(FormBarang.dari(b), true);
        }
    }

    private void bukaForm(FormBarang awal, boolean ubah) {
        Kerja.jalankan(this,
                () -> new DaftarPilihan(kontrol.daftarKategori(), kontrolPemasok.semua()),
                pilihan -> tampilkanForm(pilihan, awal, ubah));
    }

    private void tampilkanForm(DaftarPilihan pilihan, FormBarang awal, boolean ubah) {
        DialogBarang dialog = new DialogBarang(jendelaInduk(), kontrol,
                pilihan.kategori(), pilihan.pemasok(), awal, ubah);
        dialog.setVisible(true);
        FormBarang isi = dialog.getHasil();
        if (isi == null) {
            return;
        }
        Kerja.jalankan(this,
                () -> {
                    if (ubah) { kontrol.perbarui(isi); } else { kontrol.tambah(isi); }
                    return Boolean.TRUE;
                },
                ok -> muatData(),
                e -> {
                    Tampil.galat(this, e);
                    tampilkanForm(pilihan, isi, ubah); // buka lagi dengan isian yang sama
                });
    }

    // ---------- hapus, stok masuk, ekspor ----------

    private void aksiHapus() {
        Barang b = terpilih();
        if (b == null) { return; }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus barang " + b.getKodeBarang() + " (" + b.getNama() + ")?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) { return; }
        Kerja.jalankan(this, () -> { kontrol.hapus(b.getKodeBarang()); return Boolean.TRUE; },
                ok -> muatData());
    }

    private void aksiStokMasuk() {
        Barang b = terpilih();
        if (b == null) { return; }
        String jumlah = JOptionPane.showInputDialog(this,
                "Jumlah stok masuk untuk " + b.getNama() + ":", "Stok Masuk", JOptionPane.QUESTION_MESSAGE);
        if (jumlah == null) { return; }
        Kerja.jalankan(this, () -> { kontrol.tambahStok(b.getKodeBarang(), jumlah); return Boolean.TRUE; },
                ok -> muatData());
    }

    private void aksiEkspor() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setSelectedFile(new File("barang_menipis.csv"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) { return; }
        String berkas = pemilih.getSelectedFile().getAbsolutePath();
        Kerja.jalankan(this, () -> {
            List<Barang> menipis = kontrol.daftarMenipis();
            new EksporLaporan().tulisBarangMenipis(berkas, menipis);
            return menipis.size();
        }, jumlah -> Tampil.info(this, jumlah + " barang menipis ditulis ke:\n" + berkas));
    }
}
