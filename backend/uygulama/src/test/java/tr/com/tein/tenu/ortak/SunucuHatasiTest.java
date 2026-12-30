package tr.com.tein.tenu.ortak;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import tr.com.tein.tenu.VeritabaniKabi;

/** Spring'e ulaşmadan reddedilen isteği dener. Bu yol yalnızca gerçek web sunucusunda çalışır. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("api")
@Import(VeritabaniKabi.class)
class SunucuHatasiTest {

    @LocalServerPort
    int kapi;

    @Test
    void guvenlikDuvarininReddettigiAdresAyniGovdeyiDoner() throws Exception {
        HttpRequest istek = HttpRequest.newBuilder(URI.create("http://localhost:" + kapi + "/api//v1"))
                .header("Accept", "text/html")
                .build();
        try (HttpClient istemci = HttpClient.newHttpClient()) {
            HttpResponse<String> yanit = istemci.send(istek, HttpResponse.BodyHandlers.ofString());
            assertThat(yanit.statusCode()).isEqualTo(400);
            assertThat(yanit.body())
                    .matches("\\{\"code\":\"GECERSIZ_ISTEK\",\"message\":\"[^\"]+\",\"traceId\":\"[0-9a-f]{32}\"}");
        }
    }
}
