package tr.com.tein.tenu.isleme;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import tr.com.tein.tenu.VeritabaniKabi;

@SpringBootTest
@ActiveProfiles("api")
@Import(VeritabaniKabi.class)
class IsKuyruguDeposuTest {

    @Autowired
    IsKuyruguDeposu depo;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void yeniIsYaziyaDokmeAsamasindaBekler() {
        UUID kurumId = UUID.randomUUID();
        UUID kayitId = UUID.randomUUID();
        Instant olusturma = Instant.parse("2026-12-30T08:00:00Z");

        depo.save(new IsKuyrugu(kurumId, kayitId, olusturma));

        var satir = jdbc.queryForMap("""
                SELECT asama, durum, asama_deneme_sayisi, sahiplik_id, sahiplik_bitis
                FROM is_kuyrugu
                WHERE kurum_id = ? AND kayit_id = ?
                """, kurumId, kayitId);

        assertThat(satir.get("asama")).isEqualTo("YAZIYA_DOKME");
        assertThat(satir.get("durum")).isEqualTo("BEKLIYOR");
        assertThat(((Number) satir.get("asama_deneme_sayisi")).intValue()).isZero();
        assertThat(satir.get("sahiplik_id")).isNull();
        assertThat(satir.get("sahiplik_bitis")).isNull();
    }
}
