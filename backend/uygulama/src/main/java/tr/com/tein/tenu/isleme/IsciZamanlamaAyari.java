package tr.com.tein.tenu.isleme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration(proxyBeanMethods = false)
@Profile("isci")
class IsciZamanlamaAyari {
    @Bean
    ThreadPoolTaskScheduler sahiplikZamanlayicisi() {
        ThreadPoolTaskScheduler zamanlayici = new ThreadPoolTaskScheduler();
        zamanlayici.setPoolSize(2);
        zamanlayici.setThreadNamePrefix("sahiplik-");
        zamanlayici.setRemoveOnCancelPolicy(true);
        return zamanlayici;
    }
}
