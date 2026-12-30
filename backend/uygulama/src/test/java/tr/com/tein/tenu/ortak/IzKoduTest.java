package tr.com.tein.tenu.ortak;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import tr.com.tein.tenu.VeritabaniKabi;

/** Gerçek web sunucusuyla çalışır, çünkü MockMvc hatalı isteği {@code /error} adresine yönlendirmez. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("api")
@Import({VeritabaniKabi.class, IzKoduTest.PatlayanDenetleyici.class})
@ExtendWith(OutputCaptureExtension.class)
class IzKoduTest {

    private static final String GIZLI = "gizli-toplanti-metni";
    private static final Pattern SONUC_SATIRI = Pattern.compile("\\[iz:([0-9a-f]{32})] .*İstek bitti: GET .*");

    @LocalServerPort
    int kapi;

    @MockitoBean
    JwtDecoder belirtecCozucu;

    @BeforeEach
    void belirteciGecerliSay() {
        when(belirtecCozucu.decode("gecerli"))
                .thenReturn(Jwt.withTokenValue("gecerli")
                        .header("alg", "none")
                        .subject("deneme")
                        .build());
    }

    @Test
    void hataylaBitenHerIstekAyriIzKoduylaTekSatirYazar(CapturedOutput gunluk) throws Exception {
        assertThat(iste("/api/v1/olmayan-uc")).isEqualTo(404);
        assertThat(iste("/api/v1/olmayan-uc")).isEqualTo(404);

        List<String> kodlar = SONUC_SATIRI
                .matcher(gunluk)
                .results()
                .map((MatchResult satir) -> satir.group(1))
                .toList();
        assertThat(kodlar).hasSize(2).doesNotHaveDuplicates();
    }

    @Test
    void yakalanmayanHataIzKoduylaYazilirAmaIcerigiYazilmaz(CapturedOutput gunluk) throws Exception {
        assertThat(iste("/deneme/patlayan/" + GIZLI)).isEqualTo(500);

        assertThat(gunluk)
                .containsPattern("\\[iz:[0-9a-f]{32}] .*İstek hatayla bitti")
                .contains(
                        "GET /deneme/patlayan/{metin}",
                        "java.lang.IllegalStateException",
                        "PatlayanDenetleyici.patlayan")
                .doesNotContain(GIZLI);
    }

    @Test
    void adresinKendisiGunlugeYazilmaz(CapturedOutput gunluk) throws Exception {
        iste("/api/v1/davetler/gizli-kod");

        assertThat(gunluk).contains("İstek bitti").doesNotContain("gizli-kod");
    }

    @Test
    void saglikDenetimiGunluguDoldurmaz(CapturedOutput gunluk) throws Exception {
        assertThat(iste("/actuator/health")).isEqualTo(200);

        assertThat(gunluk).doesNotContain("İstek bitti");
    }

    private int iste(String yol) throws Exception {
        HttpRequest istek = HttpRequest.newBuilder(URI.create("http://localhost:" + kapi + yol))
                .header("Authorization", "Bearer gecerli")
                .build();
        try (HttpClient istemci = HttpClient.newHttpClient()) {
            return istemci.send(istek, HttpResponse.BodyHandlers.discarding()).statusCode();
        }
    }

    @RestController
    static class PatlayanDenetleyici {

        @GetMapping("/deneme/patlayan/{metin}")
        void patlayan(@PathVariable String metin) {
            throw new IllegalStateException(metin);
        }
    }
}
