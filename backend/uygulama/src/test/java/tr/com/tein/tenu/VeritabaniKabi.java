package tr.com.tein.tenu;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Testlere, her çalıştırmada sıfırdan açılan gerçek bir PostgreSQL verir. Docker'ın açık olması gerekir. */
@TestConfiguration(proxyBeanMethods = false)
public class VeritabaniKabi {

    @Bean
    @ServiceConnection
    PostgreSQLContainer veritabani() {
        return new PostgreSQLContainer("postgres:17-alpine");
    }
}
