package tr.com.tein.tenu.kurallar;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.equivalentTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static tr.com.tein.tenu.kurallar.KuralDenetimi.KOK;

import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.properties.HasAnnotations;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Table;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.hibernate.SharedSessionContract;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryRewriter;

/** Sorgu metinlerinin yalnızca kendi paketinin tablolarına eriştiğini denetler (B-03). Test değildir. */
final class SorguDenetimi {

    /** Sorgusu depoda görünmeyen işaretler. */
    private static final Set<String> SORGU_SAKLAYAN = Set.of(
            "NamedQuery",
            "NamedQueries",
            "NamedNativeQuery",
            "NamedNativeQueries",
            "NamedStoredProcedureQuery",
            "NamedStoredProcedureQueries",
            "Procedure",
            "SecondaryTable",
            "SecondaryTables");

    /** Eşleme dosyası içeriği ve onu gösteren ayar; Spring ayar adını tire ve alt çizgiden bağımsız okur. */
    private static final Pattern ESLEME =
            Pattern.compile("(?i)<(?:\\w+:)?(?:entity|hibernate)-mappings?\\b|mapping[-_]?resources");

    private final Map<String, Set<String>> tabloSahipleri = new TreeMap<>();
    private final Map<String, Set<String>> varlikSahipleri = new TreeMap<>();
    private final List<String> ihlaller = new ArrayList<>();

    private SorguDenetimi() {}

    static List<String> yabanciTablolar(JavaClasses siniflar) {
        SorguDenetimi denetim = new SorguDenetimi();
        siniflar.stream().filter(s -> s.isAnnotatedWith(Entity.class)).forEach(denetim::sahiplen);
        denetim.tabloSahipleri.forEach((tablo, paketler) -> {
            if (paketler.size() > 1) {
                denetim.ihlaller.add(tablo + " tablosu birden çok pakette tanımlı: " + paketler);
            }
        });
        for (JavaClass sinif : siniflar) {
            sinif.getMethods().forEach(denetim::sorgulariDenetle);
            ogeler(sinif).forEach(oge -> denetim.isaretleriDenetle(sinif, oge));
        }
        return denetim.ihlaller;
    }

    /** SQL'in kodda oluşturulduğu, bu yüzden metni denetlenemeyen yollar. */
    static List<String> denetlenemeyenYollar(JavaClasses siniflar) {
        return noClasses()
                .should()
                .dependOnClassesThat(
                        resideInAnyPackage("java.sql..", "org.springframework.jdbc..", "org.hibernate.query..")
                                .or(assignableTo(EntityManager.class))
                                .or(assignableTo(EntityManagerFactory.class))
                                .or(assignableTo(SharedSessionContract.class))
                                .or(assignableTo(jakarta.persistence.Query.class))
                                .or(equivalentTo(QueryRewriter.class))
                                .or(equivalentTo(JpaSort.class))
                                .or(equivalentTo(JpaSort.JpaOrder.class)))
                .allowEmptyShould(true)
                .evaluate(siniflar)
                .getFailureReport()
                .getDetails();
    }

    /** Sınıflarda görünmeyen sorgular: adlandırılmış sorgu ve eşleme dosyaları. */
    static List<String> dosyadakiSorgular(Path kaynaklar) throws IOException {
        List<String> ihlaller = new ArrayList<>();
        try (Stream<Path> dosyalar = Files.walk(kaynaklar)) {
            for (Path dosya : dosyalar.filter(Files::isRegularFile).sorted().toList()) {
                String ad = dosya.getFileName().toString();
                boolean metin = ad.matches(".*\\.(xml|ya?ml|properties)");
                if (ad.equals("jpa-named-queries.properties")
                        || metin && ESLEME.matcher(Files.readString(dosya)).find()) {
                    ihlaller.add(dosya + ": sorgu dosyada değil, depodaki @Query içinde yazılmalı");
                }
            }
        }
        return ihlaller;
    }

    private void sahiplen(JavaClass varlik) {
        String paket = varlik.getPackageName();
        String ad = dolu(varlik.getAnnotationOfType(Entity.class).name(), varlik.getSimpleName());
        ekle(varlikSahipleri, ad, paket);
        ekle(varlikSahipleri, varlik.getFullName(), paket);
        String tablo =
                varlik.tryGetAnnotationOfType(Table.class).map(Table::name).orElse("");
        ekle(tabloSahipleri, yilanBicimi(dolu(tablo, ad)), paket);
        for (var alan : varlik.getMembers()) {
            alan.tryGetAnnotationOfType(JoinTable.class)
                    .filter(t -> !t.name().isEmpty())
                    .ifPresent(t -> ekle(tabloSahipleri, yilanBicimi(t.name()), paket));
            alan.tryGetAnnotationOfType(CollectionTable.class)
                    .filter(t -> !t.name().isEmpty())
                    .ifPresent(t -> ekle(tabloSahipleri, yilanBicimi(t.name()), paket));
        }
    }

    private void sorgulariDenetle(JavaMethod metot) {
        metot.tryGetAnnotationOfType(Query.class)
                .ifPresent(q ->
                        sorguyuDenetle(metot, q.nativeQuery(), q.name() + q.countName(), q.value(), q.countQuery()));
        metot.tryGetAnnotationOfType(NativeQuery.class)
                .ifPresent(q -> sorguyuDenetle(metot, true, q.name() + q.countName(), q.value(), q.countQuery()));
    }

    private void sorguyuDenetle(JavaMethod metot, boolean sql, String disAd, String sorgu, String sayma) {
        String yer = metot.getFullName();
        if (!disAd.isEmpty() || sorgu.isBlank()) {
            ihlaller.add(yer + ": sorgu metni @Query içinde yazılmalı");
        }
        metniDenetle(metot.getOwner(), yer, sorgu, sql);
        metniDenetle(metot.getOwner(), yer, sayma, sql);
    }

    private void isaretleriDenetle(JavaClass sinif, HasAnnotations<?> oge) {
        for (JavaAnnotation<?> isaret : oge.getAnnotations()) {
            JavaClass tur = isaret.getRawType();
            String yer = sinif.getName() + ": @" + tur.getSimpleName();
            boolean sorguIsaretiTureten =
                    oge == sinif && (tur.isEquivalentTo(Query.class) || tur.isEquivalentTo(NativeQuery.class));
            boolean sorguDosyasi =
                    !isaret.get("namedQueriesLocation").orElse("").equals("");
            if (SORGU_SAKLAYAN.contains(tur.getSimpleName()) || sorguIsaretiTureten || sorguDosyasi) {
                ihlaller.add(yer + " kullanılmaz, sorgu depodaki @Query içinde yazılmalı");
            } else if (tur.getPackageName().equals("org.hibernate.annotations")) {
                // @Formula ve @SQLRestriction gibi işaretler tam sorgu değil, sorgunun bir parçasını taşır.
                metinler(isaret).forEach(m -> metniDenetle(sinif, yer, "(" + m + ")", true));
            }
        }
    }

    private void metniDenetle(JavaClass sinif, String yer, String metin, boolean sql) {
        Map<String, Set<String>> sahipler = sql ? tabloSahipleri : varlikSahipleri;
        for (String ad : SorguMetni.tablolar(metin, sahipler.keySet())) {
            if (!sql && ad.contains(".") && !ad.startsWith(KOK)) {
                continue; // Varlığın kendi ilişkisi: join toplanti.katilimcilar
            }
            Set<String> paketler = sahipler.get(sql ? ad.substring(ad.lastIndexOf('.') + 1) : ad);
            if (paketler == null) {
                ihlaller.add(yer + ": '" + ad + "' hiçbir varlığın tablosu değil, sahibi belirlenemiyor");
            } else if (!paketler.contains(sinif.getPackageName())) {
                ihlaller.add(yer + ": '" + ad + "' başka paketin tablosu: " + paketler);
            }
        }
    }

    private static Stream<HasAnnotations<?>> ogeler(JavaClass sinif) {
        return Stream.concat(Stream.of(sinif), sinif.getMembers().stream());
    }

    private static Stream<String> metinler(Object deger) {
        return switch (deger) {
            case String metin -> Stream.of(metin);
            case JavaAnnotation<?> isaret ->
                isaret.getProperties().values().stream().flatMap(SorguDenetimi::metinler);
            case Object[] dizi -> Arrays.stream(dizi).flatMap(SorguDenetimi::metinler);
            default -> Stream.empty();
        };
    }

    private static void ekle(Map<String, Set<String>> sahipler, String ad, String paket) {
        sahipler.computeIfAbsent(ad.toLowerCase(Locale.ROOT), a -> new TreeSet<>())
                .add(paket);
    }

    private static String dolu(String deger, String yoksa) {
        return deger.isEmpty() ? yoksa : deger;
    }

    /** Hibernate'in tablo adına uyguladığı çeviri: ProjeUyeligi, proje_uyeligi olur. */
    private static String yilanBicimi(String ad) {
        return ad.replaceAll("([a-z0-9])([A-Z])", "$1_$2");
    }
}
