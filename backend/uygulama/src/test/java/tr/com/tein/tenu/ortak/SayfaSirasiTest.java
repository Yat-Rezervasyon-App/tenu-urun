package tr.com.tein.tenu.ortak;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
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
                "42,2027-01-18T10:30:00Z",
                "2027-01-18T10:30:00Z," + KIMLIK
            })
    void bozukSonrakiGecersizIstekSayilir(String metin) {
        gecersizBekle(Base64.getUrlEncoder().encodeToString(metin.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void kodlanmamisSonrakiGecersizIstekSayilir() {
        gecersizBekle("%%%");
    }

    private static void gecersizBekle(String sonraki) {
        assertThatExceptionOfType(UygulamaHatasi.class)
                .isThrownBy(() -> SIRA.konum(sonraki))
                .satisfies(hata -> assertThat(hata.tur()).isEqualTo(HataTuru.GECERSIZ_ISTEK));
    }
}
