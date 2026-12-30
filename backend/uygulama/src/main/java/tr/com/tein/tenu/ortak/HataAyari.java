package tr.com.tein.tenu.ortak;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@Profile("api")
class HataAyari {

    private final HandlerExceptionResolver hataCozucu;

    HataAyari(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver hataCozucu) {
        this.hataCozucu = hataCozucu;
    }

    /** Güvenlik filtresinin 401 yanıtı. WWW-Authenticate başlığını Spring, gövdeyi {@link HataCevirici} yazar. */
    @Bean
    AuthenticationEntryPoint oturumYokYaniti() {
        AuthenticationEntryPoint baslikYazan = new BearerTokenAuthenticationEntryPoint();
        return (istek, yanit, hata) -> {
            baslikYazan.commence(istek, yanit, hata);
            hataCozucu.resolveException(istek, yanit, null, hata);
        };
    }

    /** Güvenlik filtresinin 403 yanıtı. */
    @Bean
    AccessDeniedHandler yetkiYokYaniti() {
        AccessDeniedHandler baslikYazan = new BearerTokenAccessDeniedHandler();
        return (istek, yanit, hata) -> {
            baslikYazan.handle(istek, yanit, hata);
            hataCozucu.resolveException(istek, yanit, null, hata);
        };
    }
}
