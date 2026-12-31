package tr.com.tein.tenu.isleme;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tr.com.tein.tenu.VeritabaniKabi;

@SpringBootTest
@ActiveProfiles("api")
@Import(VeritabaniKabi.class)
class IsKuyruguServisiTest {

    @Autowired
    IsKuyruguServisi servis;

    @Autowired
    JdbcTemplate jdbc;

    @MockitoBean
    KayitYetkisi yetki;

    @Test
    void ayniKayitIcinTekAktifIsOlusur() {
        UUID kurumId = UUID.randomUUID();
        UUID kayitId = UUID.randomUUID();

        when(yetki.yetkiliKurumId(kayitId)).thenReturn(Optional.of(kurumId));

        assertThat(servis.kuyrugaEkle(kayitId)).isTrue();
        assertThat(servis.kuyrugaEkle(kayitId)).isFalse();

        assertThat(jdbc.queryForObject("""
            SELECT durum FROM is_kuyrugu
            WHERE kurum_id = ? AND kayit_id = ?
            """, String.class, kurumId, kayitId)).isEqualTo("BEKLIYOR");
    }

    @Test
    void yetkisizKayitReddedilir() {
        UUID kayitId = UUID.randomUUID();

        when(yetki.yetkiliKurumId(kayitId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servis.kuyrugaEkle(kayitId)).isInstanceOf(AccessDeniedException.class);
    }
}
