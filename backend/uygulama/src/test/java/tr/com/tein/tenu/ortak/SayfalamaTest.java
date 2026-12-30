package tr.com.tein.tenu.ortak;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;
import tr.com.tein.tenu.TenuUygulamasi;
import tr.com.tein.tenu.VeritabaniKabi;

/**
 * Sayfaların gerçek PostgreSQL'de eksiksiz ve tekrarsız geldiğini dener.
 *
 * <p>Deneme tablosu {@code @Entity} değil XML ile tanımlanır; yoksa bütün testlerin veritabanında aranırdı.
 */
@SpringBootTest(
        properties = {
            "spring.flyway.enabled=false",
            "spring.jpa.hibernate.ddl-auto=create",
            "spring.jpa.mapping-resources=sayfalama-denemesi.xml"
        })
@ActiveProfiles("isci")
@Import(VeritabaniKabi.class)
class SayfalamaTest {

    private static final Instant ZAMAN = Instant.parse("2027-01-18T10:30:00.123456Z");
    private static final UUID KURUM = UUID.randomUUID();
    private static final UUID BASKA_KURUM = UUID.randomUUID();
    private static final Limit ADET = Limit.of(3);
    private static final SayfaSirasi YENIDEN_ESKIYE = SayfaSirasi.azalan("olusturma", Instant::parse);
    private static final SayfaSirasi BASTAN_SONA = SayfaSirasi.artan("baslangicMs", Long::valueOf);

    @Autowired
    CumleDeposu depo;

    @Autowired
    JsonMapper json;

    @BeforeEach
    void temizle() {
        depo.deleteAll();
    }

    @Test
    void ayniZamanliKayitlarAtlanmazVeTekrarlanmaz() {
        List<UUID> beklenen = ekle(KURUM, 8, 4).stream()
                .sorted(Comparator.comparing(Cumle::olusturma)
                        .thenComparing(cumle -> cumle.id().toString())
                        .reversed())
                .map(Cumle::id)
                .toList();
        assertThat(hepsiniOku(YENIDEN_ESKIYE)).isEqualTo(beklenen);
    }

    @Test
    void artanSiradaBastanSonaOkunur() {
        List<UUID> beklenen = ekle(KURUM, 7, 1).stream().map(Cumle::id).toList();
        assertThat(hepsiniOku(BASTAN_SONA)).isEqualTo(beklenen);
    }

    @Test
    void okurkenEklenenKayitSonrakiSayfayiKaydirmaz() {
        List<UUID> eskiler = ekle(KURUM, 5, 1).stream().map(Cumle::id).toList().reversed();
        SayfaYaniti<UUID> ilk = oku(YENIDEN_ESKIYE, null);
        depo.save(new Cumle(UUID.randomUUID(), KURUM, ZAMAN.plusSeconds(60), 0));
        assertThat(oku(YENIDEN_ESKIYE, ilk.sonraki()).icerik()).isEqualTo(eskiler.subList(3, 5));
    }

    @Test
    void sayfaTamDoluncaListeBiter() {
        ekle(KURUM, 3, 1);
        SayfaYaniti<UUID> yanit = oku(YENIDEN_ESKIYE, null);
        assertThat(yanit.icerik()).hasSize(3);
        assertThat(yanit.sonraki()).isNull();
    }

    @Test
    void baskaKurumunSonrakiDegeriKendiKayitlarindanBaskasiniGostermez() {
        ekle(BASKA_KURUM, 5, 1);
        List<UUID> kendi = ekle(KURUM, 2, 1).stream().map(Cumle::id).toList();
        Window<Cumle> yabanci =
                depo.findByKurumId(BASKA_KURUM, BASTAN_SONA.konum(null), Limit.of(1), BASTAN_SONA.siralama());
        String sonraki = BASTAN_SONA.yanit(yabanci, Cumle::id).sonraki();
        assertThat(sonraki).isNotNull();
        assertThat(oku(BASTAN_SONA, sonraki).icerik()).isNotEmpty().isSubsetOf(kendi);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0001-01-01T00:00:00Z", "9999-12-31T23:59:59.999999999Z"})
    void kabulEdilenEnUcZamanlarSorgulanabilir(String zaman) {
        assertThat(oku(YENIDEN_ESKIYE, sonraki(zaman)).sonraki()).isNull();
    }

    @ParameterizedTest
    @ValueSource(longs = {Long.MIN_VALUE, Long.MAX_VALUE})
    void enUcSayilarSorgulanabilir(long sayi) {
        assertThat(oku(BASTAN_SONA, sonraki(Long.toString(sayi))).sonraki()).isNull();
    }

    @Test
    void bosListeSozlesmedekiAlanlariTasir() {
        assertThat(json.writeValueAsString(oku(YENIDEN_ESKIYE, null))).isEqualTo("{\"icerik\":[],\"sonraki\":null}");
    }

    private static String sonraki(String deger) {
        return Base64.getUrlEncoder().encodeToString((KURUM + "," + deger).getBytes(StandardCharsets.UTF_8));
    }

    private List<UUID> hepsiniOku(SayfaSirasi sira) {
        List<UUID> okunan = new ArrayList<>();
        String sonraki = null;
        do {
            SayfaYaniti<UUID> yanit = oku(sira, sonraki);
            assertThat(yanit.icerik()).isNotEmpty().hasSizeLessThanOrEqualTo(3);
            okunan.addAll(yanit.icerik());
            sonraki = yanit.sonraki();
        } while (sonraki != null);
        return okunan;
    }

    private SayfaYaniti<UUID> oku(SayfaSirasi sira, String sonraki) {
        return sira.yanit(depo.findByKurumId(KURUM, sira.konum(sonraki), ADET, sira.siralama()), Cumle::id);
    }

    /** Her {@code ayniZamanli} kayıt aynı oluşturma zamanını taşır. */
    private List<Cumle> ekle(UUID kurum, int sayi, int ayniZamanli) {
        return depo.saveAll(IntStream.range(0, sayi)
                .mapToObj(i -> new Cumle(UUID.randomUUID(), kurum, ZAMAN.plusSeconds(i / ayniZamanli), i * 1000L))
                .toList());
    }

    @TestConfiguration(proxyBeanMethods = false)
    @EnableJpaRepositories(basePackageClasses = TenuUygulamasi.class, considerNestedRepositories = true)
    static class DenemeAyari {}

    interface CumleDeposu extends JpaRepository<Cumle, UUID> {
        Window<Cumle> findByKurumId(UUID kurumId, ScrollPosition konum, Limit adet, Sort siralama);
    }

    static class Cumle {

        private UUID id;

        private UUID kurumId;
        private Instant olusturma;
        private long baslangicMs;

        protected Cumle() {}

        Cumle(UUID id, UUID kurumId, Instant olusturma, long baslangicMs) {
            this.id = id;
            this.kurumId = kurumId;
            this.olusturma = olusturma;
            this.baslangicMs = baslangicMs;
        }

        UUID id() {
            return id;
        }

        Instant olusturma() {
            return olusturma;
        }
    }
}
