package gui;

// [AI] Dibantu Claude: pembungkus SwingWorker (pola Job Sheet 10). doInBackground tidak menyentuh
// komponen Swing; semua pembaruan tampilan berjalan di done(), yaitu di Event Dispatch Thread.

import java.awt.Component;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/** Menjalankan pekerjaan berat (akses basis data, tulis berkas) di luar Event Dispatch Thread. */
final class Kerja {
    private Kerja() { }

    interface Tugas<T> {
        T jalankan() throws Exception;
    }

    static <T> void jalankan(Component induk, Tugas<T> tugas, Consumer<T> saatSelesai) {
        jalankan(induk, tugas, saatSelesai, e -> Tampil.galat(induk, e));
    }

    static <T> void jalankan(Component induk, Tugas<T> tugas, Consumer<T> saatSelesai,
                             Consumer<Throwable> saatGagal) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tugas.jalankan();
            }

            @Override
            protected void done() {
                try {
                    saatSelesai.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    saatGagal.accept(e.getCause());
                }
            }
        }.execute();
    }
}
