package pembanding;

// [AI] Dibantu Claude: Comparator pengurutan berdasarkan nama (mengikuti Job Sheet 5).

import model.Barang;

import java.util.Comparator;

public class UrutNama implements Comparator<Barang> {

    @Override
    public int compare(Barang a, Barang b) {
        return a.getNama().compareToIgnoreCase(b.getNama());
    }
}
