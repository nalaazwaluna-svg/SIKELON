package gui;

// [AI] Dibantu Claude: dialog form tambah/ubah barang. Dialog hanya mengumpulkan masukan dan
// meminta controller memeriksanya; dialog tetap terbuka selama masukan belum valid.

import eksepsi.DataTidakValidException;
import kontrol.FormBarang;
import kontrol.KontrolBarang;
import model.Kategori;
import model.Pemasok;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class DialogBarang extends JDialog {
    private final KontrolBarang kontrol;
    private final JTextField isiKode = new JTextField(14);
    private final JTextField isiNama = new JTextField(24);
    private final JComboBox<String> pilihJenis = new JComboBox<>(new String[]{"MAKANAN", "OBAT", "UMUM"});
    private final JTextField isiHarga = new JTextField();
    private final JTextField isiStok = new JTextField();
    private final JTextField isiMinimum = new JTextField();
    private final JTextField isiTanggal = new JTextField();
    private final JComboBox<Kategori> pilihKategori;
    private final JComboBox<Pemasok> pilihPemasok;
    private FormBarang hasil;

    /**
     * @param awal  isi awal form (untuk ubah data atau mengulang setelah gagal), boleh null
     * @param ubah  true bila mengubah barang yang sudah ada; kodenya dikunci
     */
    public DialogBarang(Frame induk, KontrolBarang kontrol, List<Kategori> daftarKategori,
                        List<Pemasok> daftarPemasok, FormBarang awal, boolean ubah) {
        super(induk, ubah ? "Ubah Barang" : "Tambah Barang", true);
        this.kontrol = kontrol;
        pilihKategori = new JComboBox<>(daftarKategori.toArray(new Kategori[0]));
        pilihPemasok = new JComboBox<>(daftarPemasok.toArray(new Pemasok[0]));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        form.add(new JLabel("Kode barang"));          form.add(isiKode);
        form.add(new JLabel("Nama"));                 form.add(isiNama);
        form.add(new JLabel("Jenis"));                form.add(pilihJenis);
        form.add(new JLabel("Harga eceran (Rp)"));    form.add(isiHarga);
        form.add(new JLabel("Stok"));                 form.add(isiStok);
        form.add(new JLabel("Stok minimum"));         form.add(isiMinimum);
        form.add(new JLabel("Kedaluwarsa (yyyy-MM-dd)")); form.add(isiTanggal);
        form.add(new JLabel("Kategori"));             form.add(pilihKategori);
        form.add(new JLabel("Pemasok"));              form.add(pilihPemasok);

        JButton tombolSimpan = new JButton("Simpan");
        JButton tombolBatal = new JButton("Batal");
        tombolSimpan.addActionListener(e -> aksiSimpan());
        tombolBatal.addActionListener(e -> dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(tombolBatal);
        bawah.add(tombolSimpan);

        pilihJenis.addActionListener(e -> aturKolomTanggal());
        isiKode.setEditable(!ubah);
        if (awal != null) {
            isiKomponen(awal);
        }
        aturKolomTanggal();

        getRootPane().setDefaultButton(tombolSimpan);
        add(form, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(induk);
    }

    private void isiKomponen(FormBarang f) {
        isiKode.setText(f.kode());
        isiNama.setText(f.nama());
        pilihJenis.setSelectedItem(f.jenis());
        isiHarga.setText(f.hargaEcer());
        isiStok.setText(f.stok());
        isiMinimum.setText(f.stokMinimum());
        isiTanggal.setText(f.tglKedaluwarsa());
        pilihKategori.setSelectedItem(f.kategori());
        pilihPemasok.setSelectedItem(f.pemasok());
    }

    // jenis UMUM tidak punya tanggal kedaluwarsa, jadi kolomnya dimatikan
    private void aturKolomTanggal() {
        boolean umum = "UMUM".equals(pilihJenis.getSelectedItem());
        isiTanggal.setEnabled(!umum);
        if (umum) {
            isiTanggal.setText("");
        }
    }

    private void aksiSimpan() {
        FormBarang form = new FormBarang((String) pilihJenis.getSelectedItem(),
                isiKode.getText(), isiNama.getText(), isiHarga.getText(), isiStok.getText(),
                isiMinimum.getText(), isiTanggal.getText(),
                (Kategori) pilihKategori.getSelectedItem(), (Pemasok) pilihPemasok.getSelectedItem());
        try {
            kontrol.bentuk(form); // hanya memeriksa; penyimpanan dikerjakan pemanggil
            hasil = form;
            dispose();
        } catch (DataTidakValidException e) {
            Tampil.galat(this, e);
        }
    }

    /** Null bila dialog dibatalkan. */
    public FormBarang getHasil() {
        return hasil;
    }
}
