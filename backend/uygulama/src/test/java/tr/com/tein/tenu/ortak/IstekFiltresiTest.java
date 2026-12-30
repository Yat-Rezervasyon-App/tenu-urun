package tr.com.tein.tenu.ortak;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@ExtendWith(OutputCaptureExtension.class)
class IstekFiltresiTest {

    private static final String GIZLI = "gizli-toplanti-metni";

    @Test
    void yanitGonderilmeyeBaslandiysaHataIcerigiSunucuyaIletilmez(CapturedOutput gunluk) {
        MockHttpServletResponse yanit = new MockHttpServletResponse();
        yanit.setCommitted(true);
        IstekFiltresi filtre = new IstekFiltresi((istek, gelen, isleyen, hata) -> null);

        assertThatThrownBy(() -> filtre.doFilter(new MockHttpServletRequest(), yanit, (istek, gelen) -> {
                    throw new IllegalStateException(GIZLI);
                }))
                .isInstanceOf(ServletException.class)
                .hasMessageNotContaining(GIZLI)
                .hasNoCause();
        assertThat(gunluk).contains("java.lang.IllegalStateException").doesNotContain(GIZLI);
    }
}
