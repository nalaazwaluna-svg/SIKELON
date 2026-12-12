package model;

// [AI] Dibantu Claude: interface kemampuan tambahan, hanya dipasang pada makanan dan obat.

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Kemampuan "bisa kedaluwarsa". Sengaja tidak dipasang pada BarangUmum,
 * karena sabun dan deterjen tidak punya tanggal kedaluwarsa.
 */
public interface BisaKedaluwarsa {

    LocalDate tanggalKedaluwarsa();

    /**
     * Aturan: barang dianggap sudah kedaluwarsa mulai tanggal kedaluwarsanya itu
     * sendiri, bukan sehari sesudahnya. Jadi barang bertanggal hari ini sudah
     * tidak boleh dijual. Dipilih lebih ketat karena yang dijual makanan dan obat.
     *
     * @param acuan tanggal pembanding, biasanya hari ini (dipisah agar bisa diuji)
     */
    default boolean sudahKedaluwarsa(LocalDate acuan) {
        return !acuan.isBefore(tanggalKedaluwarsa());
    }

    default boolean sudahKedaluwarsa() {
        return sudahKedaluwarsa(LocalDate.now());
    }

    default String statusKedaluwarsa() {
        if (sudahKedaluwarsa()) {
            return "SUDAH KEDALUWARSA sejak " + tanggalKedaluwarsa();
        }
        long sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), tanggalKedaluwarsa());
        return "Kedaluwarsa " + tanggalKedaluwarsa() + " (" + sisaHari + " hari lagi)";
    }
}
