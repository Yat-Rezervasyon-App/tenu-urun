package tr.com.tein.tenu.ortak;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static tr.com.tein.tenu.ortak.HataBicimiTest.hataBekle;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tr.com.tein.tenu.VeritabaniKabi;

/** Denetleyiciye ulaşmadan, güvenlik filtresinde oluşan hataları dener. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("api")
@Import(VeritabaniKabi.class)
class GuvenlikHatasiTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    JwtDecoder belirtecCozucu;

    @Test
    void belirtecsizIstekOturumYokDoner() throws Exception {
        hataBekle(mvc.perform(get("/api/v1/olmayan-uc")), 401, "OTURUM_YOK")
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("Bearer")));
    }

    @Test
    void gecersizBelirtecOturumYokDoner() throws Exception {
        when(belirtecCozucu.decode("bozuk")).thenThrow(new BadJwtException("bozuk"));
        hataBekle(belirtecleIste("bozuk"), 401, "OTURUM_YOK")
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("invalid_token")));
    }

    @Test
    void kimlikSunucusunaUlasilamamasiOturumuKapatmaz() throws Exception {
        when(belirtecCozucu.decode("gecerli")).thenThrow(new JwtException("ulaşılamadı"));
        hataBekle(belirtecleIste("gecerli"), 500, "BEKLENMEYEN_HATA");
    }

    private ResultActions belirtecleIste(String belirtec) throws Exception {
        return mvc.perform(get("/api/v1/olmayan-uc").header(HttpHeaders.AUTHORIZATION, "Bearer " + belirtec));
    }
}
