package gui;

// [AI] Dibantu Claude: pembantu tampilan (dialog pesan dan format rupiah) agar tidak diulang di tiap panel.

import eksepsi.DataTidakValidException;
import eksepsi.StokTidakCukupException;
import eksepsi.TokoException;

import java.awt.Component;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JOptionPane;

/** View boleh menampilkan pesan kesalahan, tetapi tidak memutuskan apa yang salah. */
final class Tampil {
    private static final NumberFormat FORMAT_RUPIAH = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));

    private Tampil() { }

    static String rupiah(int nilai) {
        return "Rp " + FORMAT_RUPIAH.format(nilai);
    }

    static void galat(Component induk, Throwable e) {
        if (e instanceof DataTidakValidException || e instanceof StokTidakCukupException) {
            JOptionPane.showMessageDialog(induk, e.getMessage(), "Periksa kembali", JOptionPane.WARNING_MESSAGE);
        } else if (e instanceof TokoException) {
            JOptionPane.showMessageDialog(induk, e.getMessage(), "Tidak dapat diproses", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(induk, "Terjadi kesalahan tak terduga: " + e,
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }
}
