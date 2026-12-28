package tr.com.tein.tenu;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

/** Örnek test: uygulama isci olarak, web sunucusu açmadan çalışıyor mu? */
@SpringBootTest(properties = "spring.main.web-application-type=none")
@ActiveProfiles("isci")
@Import(VeritabaniKabi.class)
class IsciAcilisTest {

    @Autowired
    ApplicationContext baglam;

    @Test
    void webSunucusuAcilmaz() {
        assertThat(baglam).isNotInstanceOf(WebApplicationContext.class);
    }
}
