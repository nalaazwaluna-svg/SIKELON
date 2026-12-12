package kontrol;

// [AI] Dibantu Claude: thread berkala pemantau stok (pola PemeriksaKeterlambatan di Job Sheet 10):
// AtomicBoolean sebagai penanda, daemon, dan interrupt dikembalikan setelah InterruptedException.

import eksepsi.TokoException;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Memeriksa stok menipis dan barang kedaluwarsa secara berkala. Kelas ini
 * sama sekali tidak menyebut Swing; hubungan ke tampilan lewat Consumer.
 */
public class PemantauStok implements Runnable {
    private final KontrolBarang kontrol;
    private final long jedaMilidetik;
    private final Consumer<String> pelapor;
    private final AtomicBoolean berjalan = new AtomicBoolean(false);
    private Thread thread;

    public PemantauStok(KontrolBarang kontrol, long jedaMilidetik, Consumer<String> pelapor) {
        this.kontrol = kontrol;
        this.jedaMilidetik = jedaMilidetik;
        this.pelapor = pelapor;
    }

    public void mulai() {
        if (berjalan.get()) { return; }
        berjalan.set(true);
        thread = new Thread(this, "pemantau-stok");
        thread.setDaemon(true);
        thread.start();
    }

    public void hentikan() {
        berjalan.set(false);
        if (thread != null) { thread.interrupt(); }
    }

    @Override
    public void run() {
        while (berjalan.get()) {
            try {
                int menipis = kontrol.daftarMenipis().size();
                int kedaluwarsa = kontrol.daftarKedaluwarsa().size();
                pelapor.accept("Pemeriksaan selesai. Stok menipis: " + menipis
                        + ", kedaluwarsa: " + kedaluwarsa);
            } catch (TokoException e) {
                pelapor.accept("Pemeriksaan stok gagal: " + e.getMessage());
            }
            try {
                Thread.sleep(jedaMilidetik);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
