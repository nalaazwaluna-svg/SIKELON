package aturan;

// [AI] Dibantu Claude: kerangka kasus uji nilai batas (9 lawan 10 buah) dan pemetaan JenisHarga.

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AturanHargaTest {

    @Test
    @DisplayName("Harga eceran tidak berubah berapa pun jumlahnya")
    void ecerSelaluSama() {
        assertEquals(3500, new HargaEcer().hitungHargaSatuan(3500, 1));
        assertEquals(3500, new HargaEcer().hitungHargaSatuan(3500, 100));
    }

    @Test
    @DisplayName("Grosir 9 buah belum dapat diskon")
    void grosirSembilanBelumDiskon() {
        assertEquals(3000, new HargaGrosir().hitungHargaSatuan(3000, 9));
    }

    @Test
    @DisplayName("Grosir tepat 10 buah sudah diskon 10 persen")
    void grosirSepuluhSudahDiskon() {
        assertEquals(2700, new HargaGrosir().hitungHargaSatuan(3000, 10));
    }

    @Test
    @DisplayName("Grosir 24 buah tetap diskon 10 persen, bukan bertambah")
    void grosirBanyakTetapSepuluhPersen() {
        assertEquals(2700, new HargaGrosir().hitungHargaSatuan(3000, 24));
    }

    @Test
    @DisplayName("Member selalu diskon 5 persen, termasuk untuk 1 buah")
    void memberSelaluLimaPersen() {
        assertEquals(17100, new HargaMember().hitungHargaSatuan(18000, 1));
        assertEquals(3800, new HargaMember().hitungHargaSatuan(4000, 3));
    }

    @Test
    @DisplayName("Setiap JenisHarga menghasilkan kelas aturan yang tepat")
    void jenisHargaMenghasilkanAturanYangTepat() {
        assertInstanceOf(HargaEcer.class, JenisHarga.ECER.aturan());
        assertInstanceOf(HargaGrosir.class, JenisHarga.GROSIR.aturan());
        assertInstanceOf(HargaMember.class, JenisHarga.MEMBER.aturan());
    }
}
