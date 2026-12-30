package tr.com.tein.tenu.ortak;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tr.com.tein.tenu.VeritabaniKabi;

/** Denetleyicide ve serviste oluşan hatanın gövdesinin sözleşmedeki {@code Hata} biçiminde olduğunu dener. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("api")
@Import({VeritabaniKabi.class, HataBicimiTest.HataliDenetleyici.class})
@ExtendWith(OutputCaptureExtension.class)
class HataBicimiTest {

    private static final String GIZLI = "gizli-toplanti-metni";

    @Autowired
    MockMvc mvc;

    @Test
    void ozelHataKendiKodunuVeMesajiniDoner() throws Exception {
        hataBekle(mvc.perform(get("/deneme/ozel").with(jwt())), 409, "DAVET_SURESI_DOLDU")
                .andExpect(jsonPath("$.message").value("Davetin süresi dolmuş."));
    }

    @Test
    void kodVerilmeyenHataTurununAdiniDoner() throws Exception {
        hataBekle(mvc.perform(get("/deneme/bulunamadi").with(jwt())), 404, "BULUNAMADI");
    }

    @Test
    void servisteYetkiReddi403Doner() throws Exception {
        hataBekle(mvc.perform(get("/deneme/yetkisiz").with(jwt())), 403, "YETKI_YOK");
    }

    @Test
    void olmayanAdresBulunamadiDoner() throws Exception {
        hataBekle(mvc.perform(get("/api/v1/olmayan-uc").with(jwt())), 404, "BULUNAMADI");
    }

    @Test
    void yanlisMetotDesteklenmiyorDoner() throws Exception {
        hataBekle(mvc.perform(post("/deneme/ozel").with(jwt())), 405, "METOT_DESTEKLENMIYOR")
                .andExpect(header().string(HttpHeaders.ALLOW, containsString("GET")));
    }

    @Test
    void gecersizAlanAdiylaBildirilir() throws Exception {
        hataBekle(govdeGonder("{\"baslik\":\" \"}"), 400, "GECERSIZ_ISTEK")
                .andExpect(jsonPath("$.message").value("Geçersiz alan: baslik"));
    }

    @Test
    void bozukGovdeGecersizIstekDonerVeIcerikSizmaz(CapturedOutput gunluk) throws Exception {
        hataBekle(govdeGonder("{\"baslik\": " + GIZLI), 400, "GECERSIZ_ISTEK")
                .andExpect(content().string(not(containsString(GIZLI))));
        assertThat(gunluk).doesNotContain(GIZLI);
    }

    @Test
    void yanlisGovdeTuruReddedilir() throws Exception {
        hataBekle(
                mvc.perform(post("/deneme")
                        .with(jwt())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("x")),
                415,
                "DOSYA_TURU_DESTEKLENMIYOR");
    }

    @Test
    void jsonIstemeyenIstemciDeAyniGovdeyiAlir() throws Exception {
        hataBekle(mvc.perform(get("/deneme/ozel").with(jwt()).accept(MediaType.TEXT_HTML)), 409, "DAVET_SURESI_DOLDU");
    }

    @Test
    void beklenmeyenHataIzKoduylaBulunurAmaIcerigiYazilmaz(CapturedOutput gunluk) throws Exception {
        String govde = hataBekle(mvc.perform(get("/deneme/patlayan/" + GIZLI).with(jwt())), 500, "BEKLENMEYEN_HATA")
                .andExpect(content().string(not(containsString(GIZLI))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String izKodu = JsonPath.read(govde, "$.traceId");
        assertThat(gunluk.getOut().lines().filter(s -> s.contains("[iz:" + izKodu + "]")))
                .anyMatch(s -> s.contains("İstek hatayla bitti: BEKLENMEYEN_HATA"))
                .anyMatch(s -> s.contains("İstek bitti: GET /deneme/patlayan/{metin} 500"));
        assertThat(gunluk)
                .contains("java.lang.IllegalStateException", "Nedeni: java.lang.IllegalArgumentException")
                .contains("HataliDenetleyici.patlayan")
                .doesNotContain(GIZLI);
    }

    private ResultActions govdeGonder(String govde) throws Exception {
        return mvc.perform(post("/deneme")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(govde));
    }

    static ResultActions hataBekle(ResultActions sonuc, int durum, String kod) throws Exception {
        return sonuc.andExpect(status().is(durum))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$.code").value(kod))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.traceId").value(matchesPattern("[0-9a-f]{32}")));
    }

    record DenemeIstegi(@NotBlank String baslik) {}

    @RestController
    static class HataliDenetleyici {

        @GetMapping("/deneme/ozel")
        void ozel() {
            throw new UygulamaHatasi(HataTuru.CAKISMA, "DAVET_SURESI_DOLDU", "Davetin süresi dolmuş.");
        }

        @GetMapping("/deneme/bulunamadi")
        void bulunamadi() {
            throw new UygulamaHatasi(HataTuru.BULUNAMADI);
        }

        @GetMapping("/deneme/yetkisiz")
        void yetkisiz() {
            throw new AccessDeniedException("yetkisiz");
        }

        @GetMapping("/deneme/patlayan/{metin}")
        void patlayan(@PathVariable String metin) {
            throw new IllegalStateException(metin, new IllegalArgumentException(metin));
        }

        @PostMapping("/deneme")
        void dogrulanan(@Valid @RequestBody DenemeIstegi istek) {}
    }
}
