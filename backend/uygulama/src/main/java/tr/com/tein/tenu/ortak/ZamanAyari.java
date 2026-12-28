package tr.com.tein.tenu.ortak;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Şimdiki zaman her yerde bu saatten okunur; testler saati sabitleyebilir. */
@Configuration
class ZamanAyari {

    @Bean
    Clock saat() {
        return Clock.systemUTC();
    }
}
