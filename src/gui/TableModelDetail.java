package gui;

// [AI] Dibantu Claude: TableModel baris nota, dipakai di kasir dan di riwayat.

import model.DetailPenjualan;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class TableModelDetail extends AbstractTableModel {
    private static final String[] KOLOM = {"Kode", "Nama Barang", "Jumlah", "Harga Satuan", "Subtotal"};
    private List<DetailPenjualan> isi = new ArrayList<>();

    public void muat(List<DetailPenjualan> daftar) {
        isi = new ArrayList<>(daftar);
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return isi.size(); }
    @Override public int getColumnCount() { return KOLOM.length; }
    @Override public String getColumnName(int kolom) { return KOLOM[kolom]; }

    @Override
    public Object getValueAt(int baris, int kolom) {
        DetailPenjualan d = isi.get(baris);
        return switch (kolom) {
            case 0 -> d.getBarang().getKodeBarang();
            case 1 -> d.getBarang().getNama();
            case 2 -> d.getJumlah();
            case 3 -> Tampil.rupiah(d.getHargaSatuan());
            default -> Tampil.rupiah(d.subtotal());
        };
    }
}
