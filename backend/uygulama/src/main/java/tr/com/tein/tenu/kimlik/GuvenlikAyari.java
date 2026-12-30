package tr.com.tein.tenu.kimlik;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

/** Başlangıç kuralı: sağlık ucu dışında her istek geçerli bir belirteç ister. */
@Configuration
@Profile("api")
class GuvenlikAyari {

    @Bean
    SecurityFilterChain guvenlik(HttpSecurity http, AuthenticationEntryPoint oturumYok, AccessDeniedHandler yetkiYok)
            throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable) // Oturum çerezi yok; kimlik her istekte belirteçle gelir.
                .sessionManagement(o -> o.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(istek -> istek.requestMatchers("/actuator/health/**")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(oturumYok)
                        .accessDeniedHandler(yetkiYok))
                .build();
    }
}
