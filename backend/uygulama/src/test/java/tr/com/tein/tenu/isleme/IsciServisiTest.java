package tr.com.tein.tenu.isleme;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.time.Instant;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import tr.com.tein.tenu.VeritabaniKabi;

@SpringBootTest
@ActiveProfiles("isci")
@Import(VeritabaniKabi.class)
class IsciServisiTest {
    @Autowired
    IsciServisi servis;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    DataSource kaynak;

    private UUID ekle(UUID kurumId, int sira) {
        UUID id = UUID.randomUUID();
        jdbc.update(
                "INSERT INTO is_kuyrugu (id, kurum_id, kayit_id, olusturma) VALUES (?, ?, ?, ?)",
                id,
                kurumId,
                UUID.randomUUID(),
                java.sql.Timestamp.from(Instant.EPOCH.plusSeconds(sira)));
        return id;
    }

    @Test
    @Timeout(15)
    void kilitliIsiAtlarVeKilitKalkincaAlir() throws Exception {
        UUID kurum = UUID.randomUUID();
        UUID ilk = ekle(kurum, 1);
        UUID ikinci = ekle(kurum, 2);
        try (Connection baglanti = kaynak.getConnection()) {
            baglanti.setAutoCommit(false);
            try (var kilit =
                    baglanti.prepareStatement("SELECT id FROM is_kuyrugu WHERE kurum_id = ? AND id = ? FOR UPDATE")) {
                kilit.setObject(1, kurum);
                kilit.setObject(2, ilk);
                try (var sonuc = kilit.executeQuery()) {
                    assertThat(sonuc.next()).isTrue();
                    assertThat(servis.siradakiniAl(kurum).orElseThrow().id()).isEqualTo(ikinci);
                    assertThat(servis.siradakiniAl(kurum)).isEmpty();
                }
            } finally {
                baglanti.rollback();
            }
        }
        assertThat(servis.siradakiniAl(kurum).orElseThrow().id()).isEqualTo(ilk);
    }

    @Test
    void baskaKurumunIsiniAlmaz() {
        UUID kurum = UUID.randomUUID();
        ekle(kurum, 1);
        assertThat(servis.siradakiniAl(UUID.randomUUID())).isEmpty();
    }

    @Test
    void suresiDolanIsYeniSahiplikleDevralinir() {
        UUID kurum = UUID.randomUUID();
        UUID id = ekle(kurum, 1);
        var ilk = servis.siradakiniAl(kurum).orElseThrow();
        assertThat(ilk.sahiplikId()).isNotNull();
        assertThat(servis.siradakiniAl(kurum)).isEmpty();
        jdbc.update(
                "UPDATE is_kuyrugu SET sahiplik_bitis = ? WHERE kurum_id = ? AND id = ?",
                java.sql.Timestamp.from(Instant.EPOCH),
                kurum,
                id);
        var yeni = servis.siradakiniAl(kurum).orElseThrow();
        assertThat(yeni.id()).isEqualTo(id);
        assertThat(yeni.sahiplikId()).isNotEqualTo(ilk.sahiplikId());
        assertThat(jdbc.queryForObject(
                        "SELECT asama_deneme_sayisi FROM is_kuyrugu WHERE kurum_id = ? AND id = ?",
                        Integer.class,
                        kurum,
                        id))
                .isEqualTo(1);
    }
}
