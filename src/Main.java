// [AI] Dibantu Claude: titik masuk dan perakitan antar lapisan (DAO, controller, view).

import basisdata.BarangDAOMySQL;
import basisdata.KategoriDAOMySQL;
import basisdata.KoneksiDB;
import basisdata.PemasokDAOMySQL;
import basisdata.PenjualanDAOMySQL;
import gui.JendelaUtama;
import kontrol.KontrolBarang;
import kontrol.KontrolPemasok;
import kontrol.KontrolPenjualan;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        // java -jar SIKELON.jar konsol  -> uji tanpa basis data dan tanpa jendela
        if (args.length > 0 && args[0].equalsIgnoreCase("konsol")) {
            UjiKonsol.jalankan();
            return;
        }

        if (!KoneksiDB.getInstance().ujiKoneksi()) {
            JOptionPane.showMessageDialog(null,
                    "Tidak dapat terhubung ke basis data sikelon.\n"
                  + "Pastikan MySQL berjalan, sql/sikelon.sql sudah dijalankan,\n"
                  + "dan pengguna serta sandinya sesuai (lihat README).",
                    "Koneksi gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Tema sistem tidak tersedia, memakai tema bawaan: " + e.getMessage());
        }

        BarangDAOMySQL barangDao = new BarangDAOMySQL();
        KontrolBarang kontrolBarang = new KontrolBarang(barangDao, new KategoriDAOMySQL());
        KontrolPemasok kontrolPemasok = new KontrolPemasok(new PemasokDAOMySQL());
        KontrolPenjualan kontrolPenjualan = new KontrolPenjualan(barangDao, new PenjualanDAOMySQL());

        SwingUtilities.invokeLater(() ->
                new JendelaUtama(kontrolBarang, kontrolPemasok, kontrolPenjualan).setVisible(true));
    }
}
