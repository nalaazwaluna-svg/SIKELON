package basisdata;

// [AI] Dibantu Claude: pembantu pembungkus SQLException agar pesan ke pengguna berbahasa awam.

import eksepsi.KesalahanBasisDataException;

import java.sql.SQLException;

/** Pembantu internal paket basisdata. */
final class Galat {
    private Galat() { }

    /**
     * Membungkus SQLException. SQLState berawalan 23 berarti pelanggaran
     * keterkaitan (kunci asing atau duplikat), yaitu data masih dipakai tabel
     * lain. Untuk kasus itu dipakai pesan khusus; penyebab asli tetap disimpan.
     */
    static KesalahanBasisDataException dari(SQLException e, String pesanUmum, String pesanDataDipakai) {
        String state = e.getSQLState();
        if (state != null && state.startsWith("23")) {
            return new KesalahanBasisDataException(pesanDataDipakai, e);
        }
        return new KesalahanBasisDataException(pesanUmum, e);
    }
}
