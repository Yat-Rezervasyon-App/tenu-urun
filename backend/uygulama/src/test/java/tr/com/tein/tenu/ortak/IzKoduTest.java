package tr.com.tein.tenu.ortak;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tr.com.tein.tenu.VeritabaniKabi;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("api")
@Import(VeritabaniKabi.class)
@ExtendWith(OutputCaptureExtension.class)
class IzKoduTest {

    private static final Pattern SONUC_SATIRI = Pattern.compile("\\[iz:([0-9a-f]{32})] .*İstek bitti: GET .* 404");

    @Autowired
    MockMvc mvc;

    @Test
    void herIstekGunlukteAyriIzKoduTasir(CapturedOutput gunluk) throws Exception {
        mvc.perform(get("/api/v1/olmayan-uc").with(jwt()));
        mvc.perform(get("/api/v1/olmayan-uc").with(jwt()));

        List<String> kodlar = SONUC_SATIRI
                .matcher(gunluk)
                .results()
                .map((MatchResult satir) -> satir.group(1))
                .toList();
        assertThat(kodlar).hasSize(2).doesNotHaveDuplicates();
    }

    @Test
    void adresinKendisiGunlugeYazilmaz(CapturedOutput gunluk) throws Exception {
        mvc.perform(get("/api/v1/davetler/gizli-kod").with(jwt()));

        assertThat(gunluk).contains("İstek bitti").doesNotContain("gizli-kod");
    }

    @Test
    void saglikDenetimiGunluguDoldurmaz(CapturedOutput gunluk) throws Exception {
        mvc.perform(get("/actuator/health"));

        assertThat(gunluk).doesNotContain("İstek bitti");
    }
}
