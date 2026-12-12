package gui;

// [AI] Dibantu Claude: tampilan riwayat penjualan per rentang tanggal beserta ekspor rekap harian.

import berkas.EksporLaporan;
import kontrol.KontrolPenjualan;
import model.Penjualan;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

public class PanelRiwayat extends JPanel {
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static class ModelNota extends AbstractTableModel {
        private static final String[] KOLOM = {"No. Nota", "Waktu", "Jenis Harga", "Jml Barang", "Total"};
        private List<Penjualan> isi = new ArrayList<>();

        void muat(List<Penjualan> daftar) {
            isi = new ArrayList<>(daftar);
            fireTableDataChanged();
        }

        Penjualan barisKe(int baris) {
            return (baris >= 0 && baris < isi.size()) ? isi.get(baris) : null;
        }

        List<Penjualan> semua() { return isi; }

        @Override public int getRowCount() { return isi.size(); }
        @Override public int getColumnCount() { return KOLOM.length; }
        @Override public String getColumnName(int kolom) { return KOLOM[kolom]; }

        @Override
        public Object getValueAt(int baris, int kolom) {
            Penjualan p = isi.get(baris);
            return switch (kolom) {
                case 0 -> p.getNoNota();
                case 1 -> p.getTanggal().format(FORMAT_WAKTU);
                case 2 -> p.getJenisHarga().toString();
                case 3 -> p.jumlahBarang();
                default -> Tampil.rupiah(p.total());
            };
        }
    }

    private final KontrolPenjualan kontrol;
    private final ModelNota modelNota = new ModelNota();
    private final TableModelDetail modelDetail = new TableModelDetail();
    private final JTable tabelNota = new JTable(modelNota);
    private final JTable tabelDetail = new JTable(modelDetail);
    private final JTextField isiDari = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
    private final JTextField isiSampai = new JTextField(LocalDate.now().toString(), 9);
    private final JLabel labelTotal = new JLabel(" ");

    public PanelRiwayat(KontrolPenjualan kontrol) {
        this.kontrol = kontrol;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tabelNota.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelNota.setRowHeight(24);
        tabelDetail.setRowHeight(22);

        JButton tombolTampil = new JButton("Tampilkan");
        JButton tombolEkspor = new JButton("Ekspor Rekap Harian (CSV)");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Dari"));
        atas.add(isiDari);
        atas.add(new JLabel("Sampai"));
        atas.add(isiSampai);
        atas.add(tombolTampil);
        atas.add(tombolEkspor);
        atas.add(labelTotal);

        JSplitPane belah = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tabelNota), new JScrollPane(tabelDetail));
        belah.setResizeWeight(0.6);

        add(atas, BorderLayout.NORTH);
        add(belah, BorderLayout.CENTER);

        tombolTampil.addActionListener(e -> muatData());
        tombolEkspor.addActionListener(e -> aksiEkspor());
        tabelNota.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) { tampilkanDetail(); }
        });
    }

    public void muatData() {
        String dari = isiDari.getText();
        String sampai = isiSampai.getText();
        Kerja.jalankan(this, () -> kontrol.riwayat(dari, sampai), this::tampilkan);
    }

    private void tampilkan(List<Penjualan> daftar) {
        modelNota.muat(daftar);
        modelDetail.muat(List.of());
        int jumlahUang = daftar.stream().mapToInt(Penjualan::total).sum();
        labelTotal.setText("   " + daftar.size() + " nota, total " + Tampil.rupiah(jumlahUang));
    }

    private void tampilkanDetail() {
        int baris = tabelNota.getSelectedRow();
        Penjualan p = baris < 0 ? null : modelNota.barisKe(tabelNota.convertRowIndexToModel(baris));
        modelDetail.muat(p == null ? List.of() : p.getDetail());
    }

    private void aksiEkspor() {
        List<Penjualan> daftar = modelNota.semua();
        if (daftar.isEmpty()) {
            Tampil.info(this, "Belum ada nota yang ditampilkan. Tekan Tampilkan lebih dulu.");
            return;
        }
        JFileChooser pemilih = new JFileChooser();
        pemilih.setSelectedFile(new File("rekap_penjualan.csv"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) { return; }
        String berkas = pemilih.getSelectedFile().getAbsolutePath();
        Kerja.jalankan(this, () -> {
            new EksporLaporan().tulisRekapPenjualan(berkas, daftar);
            return Boolean.TRUE;
        }, ok -> Tampil.info(this, "Rekap penjualan ditulis ke:\n" + berkas));
    }
}
