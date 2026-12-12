package basisdata;

// [AI] Dibantu Claude: kerangka Singleton pengelola koneksi (mengikuti KoneksiDB di Job Sheet 8)
// dan pembacaan variabel lingkungan agar sandi tidak tertanam di kode.

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Singleton: satu objek pengelola koneksi untuk seluruh aplikasi. */
public class KoneksiDB {
    private static KoneksiDB instance;

    private String url = "jdbc:mysql://localhost:3306/sikelon?serverTimezone=Asia/Jakarta";
    private String pengguna = "root";
    private String sandi = "";
    private Connection koneksi;

    private KoneksiDB() {
        // nilai bawaan bisa ditimpa lewat variabel lingkungan, tanpa menyunting kode
        String u = System.getenv("SIKELON_DB_URL");
        String p = System.getenv("SIKELON_DB_USER");
        String s = System.getenv("SIKELON_DB_PASS");
        if (u != null && !u.isBlank()) { url = u; }
        if (p != null && !p.isBlank()) { pengguna = p; }
        if (s != null) { sandi = s; }
    }

    public static synchronized KoneksiDB getInstance() {
        if (instance == null) {
            instance = new KoneksiDB();
        }
        return instance;
    }

    public void atur(String url, String pengguna, String sandi) {
        this.url = url;
        this.pengguna = pengguna;
        this.sandi = sandi;
        this.koneksi = null;
    }

    public synchronized Connection getKoneksi() throws SQLException {
        if (koneksi == null || koneksi.isClosed()) {
            koneksi = DriverManager.getConnection(url, pengguna, sandi);
        }
        return koneksi;
    }

    /** Koneksi baru di luar yang dipakai bersama, untuk transaksi yang perlu terisolasi. */
    public Connection bukaKoneksiBaru() throws SQLException {
        return DriverManager.getConnection(url, pengguna, sandi);
    }

    public boolean ujiKoneksi() {
        try {
            return getKoneksi() != null && !getKoneksi().isClosed();
        } catch (SQLException e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
            return false;
        }
    }
}
