package tr.com.tein.tenu.ortak;

import jakarta.servlet.DispatcherType;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;

@Configuration
@Profile("api")
class IstekAyari {

    /** En dıştaki filtredir; güvenlik filtresinin yazdığı satırlar da iz kodu taşır. */
    @Bean
    FilterRegistrationBean<IstekFiltresi> istekFiltresi() {
        FilterRegistrationBean<IstekFiltresi> kayit = new FilterRegistrationBean<>(new IstekFiltresi());
        kayit.setOrder(Ordered.HIGHEST_PRECEDENCE);
        kayit.setDispatcherTypes(DispatcherType.REQUEST, DispatcherType.ASYNC, DispatcherType.ERROR);
        return kayit;
    }
}
