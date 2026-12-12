package gui;

// [AI] Dibantu Claude: jendela utama (view). Hanya menyusun komponen dan memanggil controller;
// pemantau stok berjalan di thread terpisah dan memperbarui label lewat SwingUtilities.invokeLater.

import kontrol.KontrolBarang;
import kontrol.KontrolPemasok;
import kontrol.KontrolPenjualan;
import kontrol.PemantauStok;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class JendelaUtama extends JFrame {
    private static final long JEDA_PEMANTAU_MS = 15000;

    private final JLabel labelStatus = new JLabel(" Siap.");
    private final PanelStok panelStok;
    private final PanelPenjualan panelKasir;
    private final PanelPemasok panelPemasok;
    private final PanelRiwayat panelRiwayat;
    private final PemantauStok pemantau;

    public JendelaUtama(KontrolBarang kontrolBarang, KontrolPemasok kontrolPemasok,
                        KontrolPenjualan kontrolPenjualan) {
        super("SIKELON, Sistem Informasi Kasir dan Stok Toko Kelontong");

        panelStok = new PanelStok(kontrolBarang, kontrolPemasok);
        panelPemasok = new PanelPemasok(kontrolPemasok);
        panelRiwayat = new PanelRiwayat(kontrolPenjualan);
        // setelah kasir menyimpan nota, stok dan riwayat di tab lain ikut diperbarui
        panelKasir = new PanelPenjualan(kontrolPenjualan, () -> {
            panelStok.muatData();
            panelRiwayat.muatData();
        });

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Kasir", panelKasir);
        tab.addTab("Stok Barang", panelStok);
        tab.addTab("Pemasok", panelPemasok);
        tab.addTab("Riwayat Penjualan", panelRiwayat);

        labelStatus.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        add(tab, BorderLayout.CENTER);
        add(labelStatus, BorderLayout.SOUTH);

        pemantau = new PemantauStok(kontrolBarang, JEDA_PEMANTAU_MS,
                pesan -> SwingUtilities.invokeLater(() -> labelStatus.setText(" " + pesan)));

        panelKasir.muatBarang();
        panelStok.muatData();
        panelPemasok.muatData();
        panelRiwayat.muatData();
        pemantau.mulai();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocationRelativeTo(null);
    }

    @Override
    public void dispose() {
        pemantau.hentikan();
        super.dispose();
    }
}
