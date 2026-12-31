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
@ActiveProfiles("isci")
@Import(VeritabaniKabi.class)
class IsciSahiplikTest {
    @Autowired
    IsciServisi servis;

    @Autowired
    JdbcTemplate jdbc;

    private SahiplenilenIs yeniIs() {
        UUID kurum = UUID.randomUUID();
        jdbc.update(
                "INSERT INTO is_kuyrugu (id, kurum_id, kayit_id) VALUES (?, ?, ?)",
                UUID.randomUUID(),
                kurum,
                UUID.randomUUID());
        return servis.siradakiniAl(kurum).orElseThrow();
    }

    private void sureyiDoldur(SahiplenilenIs is) {
        jdbc.update(
                "UPDATE is_kuyrugu SET sahiplik_bitis = ? WHERE kurum_id = ? AND id = ?",
                java.sql.Timestamp.from(Instant.EPOCH),
                is.kurumId(),
                is.id());
    }

    @Test
    void gecerliSahiplikUzatilir() {
        var is = yeniIs();
        jdbc.update(
                "UPDATE is_kuyrugu SET sahiplik_bitis = CURRENT_TIMESTAMP + INTERVAL '10 seconds' WHERE kurum_id = ? AND id = ?",
                is.kurumId(),
                is.id());
        assertThat(servis.sahipligiYenile(is)).isTrue();
        assertThat(jdbc.queryForObject(
                        "SELECT sahiplik_bitis > CURRENT_TIMESTAMP + INTERVAL '60 seconds' FROM is_kuyrugu WHERE kurum_id = ? AND id = ?",
                        Boolean.class,
                        is.kurumId(),
                        is.id()))
                .isTrue();
    }

    @Test
    void suresiDolmusIsciYenileyemezVeBitiremez() {
        var is = yeniIs();
        sureyiDoldur(is);
        assertThat(servis.sahipligiYenile(is)).isFalse();
        assertThat(servis.asamayiBitir(is)).isFalse();
        assertThat(servis.hataKaydet(is, true)).isFalse();
    }

    @Test
    void eskiIsciYeniSahibinIsiniDegistiremez() {
        var eski = yeniIs();
        sureyiDoldur(eski);
        var yeni = servis.siradakiniAl(eski.kurumId()).orElseThrow();
        assertThat(servis.sahipligiYenile(eski)).isFalse();
        assertThat(servis.asamayiBitir(eski)).isFalse();
        assertThat(servis.hataKaydet(eski, true)).isFalse();
        assertThat(servis.asamayiBitir(yeni)).isTrue();
    }

    @Test
    void ikiAsamaSiraylaTamamlanir() {
        var ilk = yeniIs();
        assertThat(servis.asamayiBitir(ilk)).isTrue();
        assertThat(servis.asamayiBitir(ilk)).isFalse();
        var ikinci = servis.siradakiniAl(ilk.kurumId()).orElseThrow();
        assertThat(ikinci.asama()).isEqualTo(Asama.BILGI_CIKARIMI);
        assertThat(servis.asamayiBitir(ikinci)).isTrue();
        assertThat(servis.siradakiniAl(ilk.kurumId())).isEmpty();
    }

    @Test
    void hataAlanAsamaEnFazlaUcKezDenenir() {
        var ilk = yeniIs();
        servis.asamayiBitir(ilk);
        for (int deneme = 1; deneme <= 3; deneme++) {
            var is = servis.siradakiniAl(ilk.kurumId()).orElseThrow();
            assertThat(is.asama()).isEqualTo(Asama.BILGI_CIKARIMI);
            assertThat(servis.hataKaydet(is, false)).isTrue();
        }
        assertThat(servis.siradakiniAl(ilk.kurumId())).isEmpty();
        assertThat(jdbc.queryForObject(
                        "SELECT durum FROM is_kuyrugu WHERE kurum_id = ? AND id = ?",
                        String.class,
                        ilk.kurumId(),
                        ilk.id()))
                .isEqualTo("HATALI");
    }

    @Test
    void kaliciHataTekDenemedeDurdurur() {
        var is = yeniIs();
        assertThat(servis.hataKaydet(is, true)).isTrue();
        assertThat(servis.siradakiniAl(is.kurumId())).isEmpty();
    }
}
