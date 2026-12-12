package pembanding;

// [AI] Dibantu Claude: Comparator berlapis (stok dulu, nama sebagai tie-breaker), pola Job Sheet 5.

import model.Barang;

import java.util.Comparator;

/** Stok tersedikit tampil paling atas, supaya yang perlu dipesan ulang cepat terlihat. */
public class UrutStok implements Comparator<Barang> {

    @Override
    public int compare(Barang a, Barang b) {
        int bandingStok = Integer.compare(a.getStok(), b.getStok());
        if (bandingStok != 0) {
            return bandingStok;
        }
        return a.getNama().compareToIgnoreCase(b.getNama());
    }
}
