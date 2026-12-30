package tr.com.tein.tenu.ortak;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@Profile("api")
class IstekAyari {

    /** En dıştaki filtredir; güvenlik filtresinin yazdığı satırlar ve hatalar da iz kodu taşır. */
    @Bean
    FilterRegistrationBean<IstekFiltresi> istekFiltresi(
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver hataCozucu) {
        FilterRegistrationBean<IstekFiltresi> kayit = new FilterRegistrationBean<>(new IstekFiltresi(hataCozucu));
        kayit.setOrder(Ordered.HIGHEST_PRECEDENCE);
        kayit.setDispatcherTypes(DispatcherType.REQUEST, DispatcherType.ASYNC, DispatcherType.ERROR);
        return kayit;
    }
}
