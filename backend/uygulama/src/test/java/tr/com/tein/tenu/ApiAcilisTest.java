package tr.com.tein.tenu;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Örnek test: uygulama api olarak açılıyor mu, uçlar varsayılan olarak kapalı mı? */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("api")
@Import(VeritabaniKabi.class)
class ApiAcilisTest {

    @Autowired
    MockMvc mvc;

    @Test
    void saglikUcuOturumsuzAcilir() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void belirtecsizIstekReddedilir() throws Exception {
        mvc.perform(get("/api/v1/olmayan-uc")).andExpect(status().isUnauthorized());
    }

    @Test
    void gecerliBelirtecGuvenligiGecer() throws Exception {
        mvc.perform(get("/api/v1/olmayan-uc").with(jwt())).andExpect(status().isNotFound());
    }
}
