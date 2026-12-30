package tr.com.tein.tenu.ortak;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.ScrollPosition;

/** İstemciden gelen {@code sonraki} değerinin okunmasını dener. Sayfaların kendisini SayfalamaTest dener. */
class SayfaSirasiTest {

    private static final String KIMLIK = "0190b5a0-0000-7000-8000-000000000001";
    private static final SayfaSirasi SIRA = SayfaSirasi.azalan("olusturma", Instant::parse);

    @Test
    void sonrakiVerilmezseListeBastanBaslar() {
        assertThat(SIRA.konum(null)).isEqualTo(ScrollPosition.keyset());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                KIMLIK,
                KIMLIK + ",",
                KIMLIK + ",dün",
                KIMLIK + ",42",
                KIMLIK + ",+300000-01-01T00:00:00Z",
                KIMLIK + ",+10000-01-01T00:00:00Z",
                KIMLIK + ",0000-12-31T23:59:59Z",
                "42,2027-01-18T10:30:00Z",
                "2027-01-18T10:30:00Z," + KIMLIK
            })
    void bozukSonrakiGecersizIstekSayilir(String metin) {
        gecersizBekle(SIRA, kodla(metin));
    }

    @Test
    void kodlanmamisSonrakiGecersizIstekSayilir() {
        gecersizBekle(SIRA, "%%%");
    }

    @Test
    void saklanamayanGunGecersizIstekSayilir() {
        gecersizBekle(SayfaSirasi.artan("teslimTarihi", LocalDate::parse), kodla(KIMLIK + ",+999999999-01-01"));
    }

    @Test
    void saklanamayanMetinGecersizIstekSayilir() {
        gecersizBekle(SayfaSirasi.artan("ad", Function.identity()), kodla(KIMLIK + ",a\0b"));
    }

    private static String kodla(String metin) {
        return Base64.getUrlEncoder().encodeToString(metin.getBytes(StandardCharsets.UTF_8));
    }

    private static void gecersizBekle(SayfaSirasi sira, String sonraki) {
        assertThatExceptionOfType(UygulamaHatasi.class)
                .isThrownBy(() -> sira.konum(sonraki))
                .satisfies(hata -> assertThat(hata.tur()).isEqualTo(HataTuru.GECERSIZ_ISTEK));
    }
}
