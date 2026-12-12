package gui;

// [AI] Dibantu Claude: tampilan daftar pemasok dengan tambah, ubah, hapus, dan cari.

import kontrol.KontrolPemasok;
import model.Pemasok;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

public class PanelPemasok extends JPanel {

    private static class ModelPemasok extends AbstractTableModel {
        private static final String[] KOLOM = {"ID", "Nama", "Telepon", "Alamat"};
        private List<Pemasok> isi = new ArrayList<>();

        void muat(List<Pemasok> daftar) {
            isi = new ArrayList<>(daftar);
            fireTableDataChanged();
        }

        Pemasok barisKe(int baris) {
            return (baris >= 0 && baris < isi.size()) ? isi.get(baris) : null;
        }

        @Override public int getRowCount() { return isi.size(); }
        @Override public int getColumnCount() { return KOLOM.length; }
        @Override public String getColumnName(int kolom) { return KOLOM[kolom]; }

        @Override
        public Object getValueAt(int baris, int kolom) {
            Pemasok p = isi.get(baris);
            return switch (kolom) {
                case 0 -> p.getIdPemasok();
                case 1 -> p.getNama();
                case 2 -> p.getTelepon() == null ? "" : p.getTelepon();
                default -> p.getAlamat() == null ? "" : p.getAlamat();
            };
        }
    }

    private final KontrolPemasok kontrol;
    private final ModelPemasok modelTabel = new ModelPemasok();
    private final JTable tabel = new JTable(modelTabel);
    private final JTextField isiCari = new JTextField(16);

    public PanelPemasok(KontrolPemasok kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);

        JButton tombolCari = new JButton("Cari");
        JButton tombolMuat = new JButton("Muat Ulang");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Cari nama"));
        atas.add(isiCari);
        atas.add(tombolCari);
        atas.add(tombolMuat);

        JButton tombolTambah = new JButton("Tambah");
        JButton tombolUbah = new JButton("Ubah");
        JButton tombolHapus = new JButton("Hapus");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(tombolTambah);
        bawah.add(tombolUbah);
        bawah.add(tombolHapus);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tombolCari.addActionListener(e -> muatData());
        isiCari.addActionListener(e -> muatData());
        tombolMuat.addActionListener(e -> { isiCari.setText(""); muatData(); });
        tombolTambah.addActionListener(e -> bukaForm(0, "", "", ""));
        tombolUbah.addActionListener(e -> aksiUbah());
        tombolHapus.addActionListener(e -> aksiHapus());
    }

    public void muatData() {
        String kata = isiCari.getText();
        Kerja.jalankan(this, () -> kontrol.cari(kata), modelTabel::muat);
    }

    private Pemasok terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Tampil.info(this, "Pilih satu baris pemasok terlebih dahulu.");
            return null;
        }
        return modelTabel.barisKe(tabel.convertRowIndexToModel(baris));
    }

    private void aksiUbah() {
        Pemasok p = terpilih();
        if (p != null) {
            bukaForm(p.getIdPemasok(), p.getNama(),
                    p.getTelepon() == null ? "" : p.getTelepon(),
                    p.getAlamat() == null ? "" : p.getAlamat());
        }
    }

    // id 0 berarti pemasok baru
    private void bukaForm(int id, String nama, String telepon, String alamat) {
        JTextField isiNama = new JTextField(nama, 24);
        JTextField isiTelepon = new JTextField(telepon);
        JTextField isiAlamat = new JTextField(alamat);
        Object[] isi = {"Nama", isiNama, "Telepon", isiTelepon, "Alamat", isiAlamat};
        int jawab = JOptionPane.showConfirmDialog(this, isi,
                id == 0 ? "Tambah Pemasok" : "Ubah Pemasok",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (jawab != JOptionPane.OK_OPTION) { return; }

        String n = isiNama.getText();
        String t = isiTelepon.getText();
        String a = isiAlamat.getText();
        Kerja.jalankan(this, () -> {
            if (id == 0) { kontrol.tambah(n, t, a); } else { kontrol.perbarui(id, n, t, a); }
            return Boolean.TRUE;
        }, ok -> muatData(), e -> {
            Tampil.galat(this, e);
            bukaForm(id, n, t, a); // buka lagi dengan isian yang sama
        });
    }

    private void aksiHapus() {
        Pemasok p = terpilih();
        if (p == null) { return; }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus pemasok " + p.getNama() + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) { return; }
        Kerja.jalankan(this, () -> { kontrol.hapus(p.getIdPemasok()); return Boolean.TRUE; },
                ok -> muatData());
    }
}
