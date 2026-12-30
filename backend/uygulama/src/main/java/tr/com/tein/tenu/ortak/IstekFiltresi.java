package tr.com.tein.tenu.ortak;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

/** Her isteğe iz kodu verir ve isteğin sonucunu günlüğe yazar. */
class IstekFiltresi extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(IstekFiltresi.class);

    @Override
    protected void doFilterInternal(HttpServletRequest istek, HttpServletResponse yanit, FilterChain zincir)
            throws ServletException, IOException {
        MDC.put(IzKodu.AD, izKodu(istek));
        try {
            zincir.doFilter(istek, yanit);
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

    /** Aynı istek sunucu içinde yeniden yönlendirilince kodu değişmez. İstemcinin gönderdiği koda güvenilmez. */
    private static String izKodu(HttpServletRequest istek) {
        if (istek.getAttribute(IzKodu.AD) instanceof String onceki) {
            return onceki;
        }
        String yeni = IzKodu.uret();
        istek.setAttribute(IzKodu.AD, yeni);
        return yeni;
    }

    /** Adresin kendisi değil kalıbı yazılır, çünkü adres davet kodu veya kişisel veri taşıyabilir. */
    private static void gunlugeYaz(HttpServletRequest istek, HttpServletResponse yanit) {
        Object kalip = istek.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        boolean saglikDenetimi = istek.getRequestURI().startsWith("/actuator/");
        if (!saglikDenetimi && !istek.isAsyncStarted()) {
            log.info("İstek bitti: {} {} {}", istek.getMethod(), kalip == null ? "-" : kalip, yanit.getStatus());
        }
    }
}
