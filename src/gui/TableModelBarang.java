package gui;

// [AI] Dibantu Claude: TableModel daftar barang (pola TableModel di Job Sheet 9).

import model.Barang;
import model.BisaKedaluwarsa;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class TableModelBarang extends AbstractTableModel {
    private static final String[] KOLOM = {"Kode", "Nama", "Jenis", "Kategori", "Harga Eceran",
                                           "Stok", "Min", "Kedaluwarsa", "Status"};
    private List<Barang> isi = new ArrayList<>();

    public void muat(List<Barang> daftar) {
        isi = new ArrayList<>(daftar);
        fireTableDataChanged();
    }

    public Barang barisKe(int baris) {
        return (baris >= 0 && baris < isi.size()) ? isi.get(baris) : null;
    }

    @Override public int getRowCount() { return isi.size(); }
    @Override public int getColumnCount() { return KOLOM.length; }
    @Override public String getColumnName(int kolom) { return KOLOM[kolom]; }

    @Override
    public Class<?> getColumnClass(int kolom) {
        return (kolom == 4 || kolom == 5 || kolom == 6) ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Barang b = isi.get(baris);
        return switch (kolom) {
            case 0 -> b.getKodeBarang();
            case 1 -> b.getNama();
            case 2 -> b.jenis();
            case 3 -> b.getKategori().getNama();
            case 4 -> b.getHargaEcer();
            case 5 -> b.getStok();
            case 6 -> b.getStokMinimum();
            case 7 -> (b instanceof BisaKedaluwarsa k) ? k.tanggalKedaluwarsa().toString() : "-";
            default -> status(b);
        };
    }

    private String status(Barang b) {
        if (!b.siapDijual()) { return "Tidak siap"; }
        return b.stokMenipis() ? "Menipis" : "Siap";
    }
}
