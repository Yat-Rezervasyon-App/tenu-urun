package tr.com.tein.tenu.ortak;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.HandlerMapping;

/** Her isteğe iz kodu verir ve denetleyiciye ulaşmadan oluşan hataları da {@link HataCevirici} sınıfına iletir. */
class IstekFiltresi extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(IstekFiltresi.class);

    private final HandlerExceptionResolver hataCozucu;

    IstekFiltresi(HandlerExceptionResolver hataCozucu) {
        this.hataCozucu = hataCozucu;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest istek, HttpServletResponse yanit, FilterChain zincir)
            throws ServletException, IOException {
        MDC.put(IzKodu.AD, izKodu(istek));
        try {
            if (istek.getDispatcherType() == DispatcherType.ERROR) {
                sunucuHatasiniCevir(istek, yanit);
            } else {
                ilerlet(istek, yanit, zincir);
            }
            gunlugeYaz(istek, yanit);
        } finally {
            MDC.remove(IzKodu.AD);
        }
    }

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    private void ilerlet(HttpServletRequest istek, HttpServletResponse yanit, FilterChain zincir)
            throws ServletException {
        try {
            zincir.doFilter(istek, yanit);
        } catch (ServletException | IOException | RuntimeException hata) {
            if (yanit.isCommitted() || hataCozucu.resolveException(istek, yanit, null, hata) == null) {
                log.error("İstek hatayla bitti: {} {}\n{}", istek.getMethod(), kalip(istek), HataIzi.mesajsiz(hata));
                // Asıl hata iletilmez; web sunucusu onu iz kodu olmadan ve mesajıyla günlüğe yazardı (B-13).
                throw new ServletException("İstek hatayla bitti");
            }
        }
    }

    private void sunucuHatasiniCevir(HttpServletRequest istek, HttpServletResponse yanit) {
        int durum = (int) istek.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        hataCozucu.resolveException(istek, yanit, null, new ErrorResponseException(HttpStatusCode.valueOf(durum)));
    }

    /** Aynı istek sunucu içinde yeniden yönlendirilince kodu değişmez. İstemcinin gönderdiği koda güvenilmez. */
    private static String izKodu(HttpServletRequest istek) {
        if (istek.getAttribute(IzKodu.AD) instanceof String onceki) {
            return onceki;
        }
        String yeni = IzKodu.uret();
        istek.setAttribute(IzKodu.AD, yeni);
        return yeni;
    }

    /** Hata yönlendirmesi ayrı bir istek değildir; sonucu ilk geçişte yazılmıştır. */
    private static void gunlugeYaz(HttpServletRequest istek, HttpServletResponse yanit) {
        boolean hataYonlendirmesi = istek.getDispatcherType() == DispatcherType.ERROR;
        boolean saglikDenetimi = istek.getRequestURI().startsWith("/actuator/");
        if (!hataYonlendirmesi && !saglikDenetimi && !istek.isAsyncStarted()) {
            log.info("İstek bitti: {} {} {}", istek.getMethod(), kalip(istek), yanit.getStatus());
        }
    }

    /** Adresin kendisi değil kalıbı yazılır, çünkü adres davet kodu veya kişisel veri taşıyabilir. */
    private static Object kalip(HttpServletRequest istek) {
        Object kalip = istek.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return kalip == null ? "-" : kalip;
    }
}
