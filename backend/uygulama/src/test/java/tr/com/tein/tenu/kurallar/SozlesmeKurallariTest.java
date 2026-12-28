package tr.com.tein.tenu.kurallar;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.yaml.snakeyaml.Yaml;
import tr.com.tein.tenu.VeritabaniKabi;

/** Koddaki her ucun sozlesme/openapi.yaml dosyasında da bulunduğunu denetler. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("api")
@Import(VeritabaniKabi.class)
class SozlesmeKurallariTest {

    private static final Path SOZLESME = Path.of("../../sozlesme/openapi.yaml");
    private static final String TEMEL_YOL = "/api/v1";

    @Autowired
    List<RequestMappingHandlerMapping> eslemeler;

    @Test
    void b19SozlesmedeOlmayanUcYazilmaz() throws IOException {
        Set<String> koddakiler = new TreeSet<>();
        for (RequestMappingHandlerMapping esleme : eslemeler) {
            esleme.getHandlerMethods().forEach((bilgi, metot) -> {
                if (metot.getBeanType().getPackageName().startsWith("tr.com.tein.tenu")) {
                    koddakiler.addAll(uclar(bilgi));
                }
            });
        }
        koddakiler.removeAll(sozlesmedekiler());
        assertThat(koddakiler)
                .as("B-19 (backend/KURALLAR.md): kodda olup sozlesme/openapi.yaml dosyasında olmayan uçlar")
                .isEmpty();
    }

    private static Set<String> uclar(RequestMappingInfo bilgi) {
        Set<String> metotlar = bilgi.getMethodsCondition().getMethods().stream()
                .map(Enum::name)
                .collect(Collectors.toSet());
        if (metotlar.isEmpty()) {
            metotlar = Set.of("HER_METOT");
        }
        Set<String> sonuc = new TreeSet<>();
        for (String yol : bilgi.getPatternValues()) {
            for (String metot : metotlar) {
                sonuc.add(metot + " " + adsiz(yol));
            }
        }
        return sonuc;
    }

    private static Set<String> sozlesmedekiler() throws IOException {
        Set<String> sonuc = new TreeSet<>();
        try (Reader okuyucu = Files.newBufferedReader(SOZLESME)) {
            Map<String, Object> kok = new Yaml().load(okuyucu);
            if (kok.get("paths") instanceof Map<?, ?> yollar) {
                yollar.forEach((yol, uc) -> ((Map<?, ?>) uc)
                        .keySet()
                        .forEach(metot ->
                                sonuc.add(metot.toString().toUpperCase(Locale.ROOT) + " " + adsiz(TEMEL_YOL + yol))));
            }
        }
        return sonuc;
    }

    /** Yol değişkeninin adı iki tarafta farklı olabilir; yalnızca yeri karşılaştırılır. */
    private static String adsiz(String yol) {
        return yol.replaceAll("\\{[^}]+}", "{}");
    }
}
