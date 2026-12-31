package tr.com.tein.tenu.kurallar;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Paketlerin birbirinin tablosuna sorgu metniyle de erişmediğini denetler (B-03).
 *
 * <p>Örnek sınıflar test sırasında geçici klasörde derlenir; test kaynağında dursalardı içlerindeki
 * {@code @Entity} bütün testlerin veritabanında aranırdı.
 */
class SorguKurallariTest {

    private static final String KURAL = "B-03 (backend/KURALLAR.md)";

    @TempDir
    Path klasor;

    @Test
    void b03SorguBaskaPaketinTablosunaErismez() {
        assertThat(SorguDenetimi.yabanciTablolar(KuralDenetimi.UYGULAMA))
                .as(KURAL)
                .isEmpty();
    }

    @Test
    void b03SorguMetniKoddaOlusturulmaz() {
        assertThat(SorguDenetimi.denetlenemeyenYollar(KuralDenetimi.UYGULAMA))
                .as(KURAL)
                .isEmpty();
    }

    @Test
    void b03SorguKaynakDosyasindaYazilmaz() throws IOException {
        assertThat(SorguDenetimi.dosyadakiSorgular(Path.of("src/main/resources")))
                .as(KURAL)
                .isEmpty();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            jpa-named-queries.properties | Bildirim.sorgu=select 1 from Toplanti
            orm.xml                      | <entity-mappings/>
            application-api.yml          | spring.jpa.mapping-resources: sorgular.xml
            application.properties       | spring.jpa.mappingResources[0]=sorgular.xml
            """)
    void dosyadakiSorguReddedilir(String ad, String icerik) throws IOException {
        Files.writeString(klasor.resolve("application.yml"), "spring.jpa.open-in-view: false");
        Files.writeString(Files.createDirectory(klasor.resolve("META-INF")).resolve(ad), icerik);
        assertThat(SorguDenetimi.dosyadakiSorgular(klasor))
                .singleElement()
                .asString()
                .contains(ad);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "@NativeQuery(\"select * from public.toplanti\")",
                "@Query(value = \"delete from toplanti\", nativeQuery = true)",
                "@Query(\"select t from Toplanti t\")",
                "@Query(\"from tr.com.tein.tenu.toplanti.Toplanti\")",
                "@Query(value = \"from Bildirim\", countQuery = \"select 1 from Toplanti\")",
                "@Query(value = \"from Bildirim\", countProjection = \"(select max(t.id) from Toplanti t)\")",
                "@NativeQuery(value = \"select * from bildirim\", countProjection = \"(select 1 from toplanti)\")"
            })
    void baskaPaketinTablosuYakalanir(String isaret) throws IOException {
        assertThat(depo(isaret))
                .singleElement()
                .asString()
                .contains("bildirim.BildirimDeposu.sorgu()", "toplanti'", "başka paketin tablosu", ".toplanti]");
    }

    @ParameterizedTest
    @ValueSource(strings = {"select * from bildrim", "select * from pg_class", "call temizle()"})
    void sahibiBelirlenemeyenTabloReddedilir(String sql) throws IOException {
        assertThat(depo("@NativeQuery(\"" + sql + "\")"))
                .singleElement()
                .asString()
                .contains("sahibi belirlenemiyor");
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "@NativeQuery(\"select * from bildirim b join bildirim_alicisi a using (id) for update skip locked\")",
                "@Query(\"select b from #{#entityName} b join fetch b.alicilar where b.id = :#{#kisi.id}\")"
            })
    void kendiTablosunaErisimSerbesttir(String isaret) throws IOException {
        assertThat(depo(isaret)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "@Query(name = \"Bildirim.bul\")",
                "@Procedure(\"temizle\")",
                "@Query(\"select sql('(select count(*) from toplanti)') from Bildirim b\")",
                "@Query(\"select function('query_to_xml', 'select 1 from toplanti') from Bildirim b\")",
                "@Query(value = \"select b.sql, b from Bildirim b\", countProjection = \"SQL ('1')\")"
            })
    void metniGorunmeyenSorguReddedilir(String isaret) throws IOException {
        assertThat(depo(isaret)).hasSize(1);
    }

    @Test
    void varlikIsaretiyleBaskasininTablosuYakalanir() throws IOException {
        assertThat(SorguDenetimi.yabanciTablolar(
                        derle("@Entity @SQLRestriction(\"silindi = false\") class Kopya { @Id UUID id;"
                                + " @Formula(\"(select count(*) from toplanti)\") long sayi; }")))
                .singleElement()
                .asString()
                .contains("@Formula", "başka paketin tablosu");
        assertThat(SorguDenetimi.yabanciTablolar(
                        derle("@Entity @Table(name = \"toplanti\") class Kopya { @Id UUID id; }")))
                .singleElement()
                .asString()
                .contains("birden çok pakette tanımlı");
    }

    @Test
    void sorguDosyasiGosterenAyarReddedilir() throws IOException {
        assertThat(SorguDenetimi.yabanciTablolar(derle("@org.springframework.data.jpa.repository.config"
                        + ".EnableJpaRepositories(namedQueriesLocation = \"sorgular\") class DepoAyari {}")))
                .hasSize(1);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "org.springframework.jdbc.core.JdbcTemplate a; void b() { a.execute(\"\"); }",
                "org.springframework.jdbc.core.simple.JdbcClient a; void b() { a.sql(\"\"); }",
                "jakarta.persistence.EntityManager a; void b() { a.createNativeQuery(\"\"); }",
                "org.hibernate.SessionFactory a; void b() { a.openStatelessSession(); }",
                "Object a = org.springframework.data.jpa.domain.JpaSort.unsafe(\"(select 1 from Toplanti)\");",
                "void b(org.hibernate.query.criteria.HibernateCriteriaBuilder a) { a.sql(\"\", Long.class); }",
                "javax.sql.DataSource a; void b() throws Exception { a.getConnection().createStatement(); }"
            })
    void kodlaSqlOlusturmaReddedilir(String govde) throws IOException {
        JavaClasses siniflar = derle("class KotuServisi { " + govde + " }");
        assertThat(SorguDenetimi.denetlenemeyenYollar(siniflar)).isNotEmpty().allMatch(i -> i.contains("KotuServisi"));
    }

    private List<String> depo(String isaret) throws IOException {
        JavaClasses siniflar = derle(
                "interface BildirimDeposu extends JpaRepository<Bildirim, UUID> { " + isaret + " void sorgu(); }");
        assertThat(SorguDenetimi.denetlenemeyenYollar(siniflar)).isEmpty();
        return SorguDenetimi.yabanciTablolar(siniflar);
    }

    /** Verilen sınıfı {@code bildirim} paketinde, iki paketin örnek varlıklarıyla birlikte derler. */
    private JavaClasses derle(String sinif) throws IOException {
        String bildirim = "@Entity class Bildirim { @Id UUID id; @OneToMany List<BildirimAlicisi> alicilar; }"
                + " @Entity class BildirimAlicisi { @Id UUID id; } ";
        List<String> secenekler = new ArrayList<>(
                List.of("-proc:none", "-cp", System.getProperty("java.class.path"), "-d", klasor.toString()));
        secenekler.add(yaz("bildirim", bildirim + sinif));
        secenekler.add(yaz("toplanti", "@Entity class Toplanti { @Id UUID id; }"));
        int sonuc = ToolProvider.getSystemJavaCompiler().run(null, null, null, secenekler.toArray(String[]::new));
        assertThat(sonuc).as("örnek derlenmeli").isZero();
        return new ClassFileImporter().importPath(klasor);
    }

    private String yaz(String paket, String siniflar) throws IOException {
        String iceAktarma =
                "import jakarta.persistence.*; import java.util.*; import org.springframework.data.jpa.repository.Query; import org.hibernate.annotations.Formula;"
                        + " import org.hibernate.annotations.SQLRestriction; import org.springframework.data.jpa.repository.*;"
                        + " import org.springframework.data.jpa.repository.query.Procedure;";
        Path dosya = Files.writeString(
                klasor.resolve(paket + ".java"),
                "package " + KuralDenetimi.KOK + "." + paket + "; " + iceAktarma + siniflar);
        return dosya.toString();
    }
}
