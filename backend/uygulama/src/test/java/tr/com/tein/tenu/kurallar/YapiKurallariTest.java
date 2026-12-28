package tr.com.tein.tenu.kurallar;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.members;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.GeneralCodingRules;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

/** backend/KURALLAR.md dosyasındaki yapı kurallarını derlenmiş kod üzerinde denetler. */
class YapiKurallariTest {

    private static final String KOK = "tr.com.tein.tenu";
    private static final Set<String> PAKETLER = Set.of(
            "ortak",
            "kimlik",
            "kurum",
            "toplanti",
            "kayit",
            "bildirim",
            "dogrulama",
            "denetim",
            "isleme",
            "model",
            "konusma",
            "cikarim",
            "hafiza");

    private static JavaClasses uygulama;
    private static JavaClasses testler;

    @BeforeAll
    static void siniflariOku() {
        uygulama = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages(KOK);
        testler = new ClassFileImporter()
                .withImportOption(new ImportOption.OnlyIncludeTests())
                .importPackages(KOK);
    }

    @Test
    void b01KodYalnizcaTanimliPaketlerdedir() {
        denetle(
                "B-01",
                classes()
                        .that()
                        .doNotHaveSimpleName("TenuUygulamasi")
                        .should(kosul(
                                "tanımlı 13 paketten birinde ve alt paket açmadan durmalı",
                                sinif -> PAKETLER.stream()
                                        .anyMatch(p -> sinif.getPackageName().equals(KOK + "." + p)))));
    }

    @Test
    void b02SinifAdiGorevineUyar() {
        denetle("B-02", adEki("Denetleyici", DescribedPredicate.describe("denetleyici", s -> denetleyiciMi(s))));
        denetle(
                "B-02",
                adEki("Servisi", DescribedPredicate.describe("@Service", s -> s.isAnnotatedWith(Service.class))));
        denetle("B-02", adEki("Deposu", DescribedPredicate.describe("depo", s -> s.isAssignableTo(Repository.class))));
        denetle(
                "B-02",
                classes()
                        .that()
                        .areAnnotatedWith(Configuration.class)
                        .and()
                        .doNotHaveSimpleName("TenuUygulamasi")
                        .should()
                        .haveSimpleNameEndingWith("Ayari"));
        denetle(
                "B-02",
                classes()
                        .that()
                        .areAnnotatedWith(ConfigurationProperties.class)
                        .should()
                        .haveSimpleNameEndingWith("Ayarlari"));
        denetle("B-02", noClasses().should().beAnnotatedWith("org.springframework.stereotype.Component"));
    }

    @Test
    void b03PaketinIcIsleriDisariAcilmaz() {
        denetle("B-03", classes().that().areAnnotatedWith(Entity.class).should().bePackagePrivate());
        denetle(
                "B-03",
                classes().that().areAssignableTo(Repository.class).should().bePackagePrivate());
        denetle(
                "B-03",
                classes()
                        .that()
                        .haveSimpleNameEndingWith("Denetleyici")
                        .should()
                        .bePackagePrivate());
        denetle(
                "B-03",
                classes().that().haveSimpleNameEndingWith("Ayari").should().bePackagePrivate());
    }

    @Test
    void b04KatmanlarAtlanmaz() {
        denetle(
                "B-04",
                noClasses()
                        .that()
                        .haveSimpleNameNotEndingWith("Servisi")
                        .and()
                        .haveSimpleNameNotEndingWith("Deposu")
                        .should()
                        .dependOnClassesThat(simpleNameEndingWith("Deposu")));
        denetle(
                "B-04",
                classes()
                        .that()
                        .haveSimpleNameEndingWith("Denetleyici")
                        .should(new ArchCondition<>("yalnızca kendi paketinin servisini çağırmalı") {
                            @Override
                            public void check(JavaClass sinif, ConditionEvents olaylar) {
                                for (Dependency bag : sinif.getDirectDependenciesFromSelf()) {
                                    JavaClass hedef = bag.getTargetClass();
                                    boolean yabanciServis =
                                            hedef.getSimpleName().endsWith("Servisi")
                                                    && !hedef.getPackageName().equals(sinif.getPackageName())
                                                    && !hedef.getPackageName().equals(KOK + ".kimlik");
                                    if (yabanciServis) {
                                        olaylar.add(SimpleConditionEvent.violated(sinif, bag.getDescription()));
                                    }
                                }
                            }
                        }));
    }

    @Test
    void b05VarlikApiyeCikmaz() {
        denetle(
                "B-05",
                noClasses()
                        .that()
                        .haveSimpleNameEndingWith("Denetleyici")
                        .or()
                        .haveSimpleNameEndingWith("Istegi")
                        .or()
                        .haveSimpleNameEndingWith("Yaniti")
                        .should()
                        .dependOnClassesThat()
                        .areAnnotatedWith(Entity.class));
        denetle(
                "B-05",
                classes()
                        .that()
                        .haveSimpleNameEndingWith("Istegi")
                        .or()
                        .haveSimpleNameEndingWith("Yaniti")
                        .should()
                        .beRecords());
    }

    @Test
    void b06OrtakPaketiKimseyeBagliDegildir() {
        denetle(
                "B-06",
                noClasses()
                        .that()
                        .resideInAPackage(KOK + ".ortak")
                        .should()
                        .dependOnClassesThat(resideInAPackage(KOK + "..")
                                .and(DescribedPredicate.not(resideInAPackage(KOK + ".ortak")))));
    }

    @Test
    void b07DisBaglantiTekYerdenYapilir() {
        denetle(
                "B-07",
                noClasses()
                        .that()
                        .resideOutsideOfPackages(KOK + ".model", KOK + ".bildirim")
                        .should()
                        .dependOnClassesThat(resideInAnyPackage(
                                "java.net.http..",
                                "org.springframework.web.client..",
                                "org.springframework.web.reactive.function.client..",
                                "org.springframework.web.service..",
                                "org.apache.hc..",
                                "okhttp3..")));
        denetle(
                "B-07",
                noClasses()
                        .that()
                        .resideOutsideOfPackage(KOK + ".kayit")
                        .should()
                        .dependOnClassesThat()
                        .resideInAnyPackage("software.amazon.awssdk..", "io.minio.."));
        denetle(
                "B-07",
                noClasses()
                        .should()
                        .callMethod(java.net.URL.class, "openConnection")
                        .orShould()
                        .callMethod(java.net.URL.class, "openStream"));
    }

    @Test
    void b08IslemSiniriServistedir() {
        denetle(
                "B-08",
                noClasses()
                        .that()
                        .haveSimpleNameNotEndingWith("Servisi")
                        .should()
                        .beAnnotatedWith(Transactional.class));
        denetle(
                "B-08",
                noMethods()
                        .that()
                        .areDeclaredInClassesThat()
                        .haveSimpleNameNotEndingWith("Servisi")
                        .should()
                        .beAnnotatedWith(Transactional.class));
        denetle(
                "B-08",
                noClasses().should().dependOnClassesThat().haveFullyQualifiedName("jakarta.transaction.Transactional"));
    }

    @Test
    void b09BagimlilikKurucudanGelir() {
        denetle("B-09", noFields().should().beAnnotatedWith(Autowired.class));
        denetle("B-09", noMethods().should().beAnnotatedWith(Autowired.class));
        denetle("B-09", noFields().should().beAnnotatedWith(Value.class));
    }

    @Test
    void b10ZamanSaattenAlinir() {
        denetle(
                "B-10",
                noClasses()
                        .should()
                        .dependOnClassesThat()
                        .haveFullyQualifiedName("java.util.Date")
                        .orShould()
                        .dependOnClassesThat()
                        .haveFullyQualifiedName("java.util.Calendar")
                        .orShould()
                        .dependOnClassesThat()
                        .haveFullyQualifiedName("java.time.LocalDateTime"));
        denetle(
                "B-10",
                noClasses()
                        .should()
                        .callMethodWhere(DescribedPredicate.describe(
                                "saat verilmeden şimdiki zamanı okuyor", YapiKurallariTest::saatsizSimdi)));
    }

    @Test
    void b11EnumMetinOlarakSaklanir() {
        denetle(
                "B-11",
                fields().that()
                        .areAnnotatedWith(Enumerated.class)
                        .should(new ArchCondition<JavaField>("EnumType.STRING kullanmalı") {
                            @Override
                            public void check(JavaField alan, ConditionEvents olaylar) {
                                if (alan.getAnnotationOfType(Enumerated.class).value() != EnumType.STRING) {
                                    olaylar.add(SimpleConditionEvent.violated(alan, alan.getFullName()));
                                }
                            }
                        }));
        denetle(
                "B-11",
                fields().that()
                        .areDeclaredInClassesThat()
                        .areAnnotatedWith(Entity.class)
                        .and()
                        .haveRawType(DescribedPredicate.describe("enum", JavaClass::isEnum))
                        .should()
                        .beAnnotatedWith(Enumerated.class));
    }

    @Test
    void b12HatalarTekBicimdedir() {
        denetle(
                "B-12",
                classes()
                        .that()
                        .areAssignableTo(Throwable.class)
                        .should()
                        .haveSimpleNameEndingWith("Hatasi")
                        .andShould()
                        .beAssignableTo(RuntimeException.class));
        denetle(
                "B-12",
                noMethods()
                        .that()
                        .areDeclaredInClassesThat()
                        .resideOutsideOfPackage(KOK + ".ortak")
                        .should()
                        .beAnnotatedWith(ExceptionHandler.class));
        denetle("B-12", GeneralCodingRules.NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS);
    }

    @Test
    void b13GunlukTekKitapliklaYazilir() {
        denetle("B-13", GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS);
        denetle("B-13", GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING);
        denetle("B-13", noClasses().should().callMethod(Throwable.class, "printStackTrace"));
    }

    @Test
    void b14AdlardaTurkceKarakterYoktur() {
        denetle("B-14", classes().should().haveNameMatching("[A-Za-z0-9_.$-]+"));
        denetle("B-14", members().should().haveNameMatching("[A-Za-z0-9_$<>]+"));
    }

    @Test
    void b16TestAtlanmaz() {
        ArchRule sinif = noClasses().should().beAnnotatedWith(Disabled.class);
        ArchRule metot = noMethods().should().beAnnotatedWith(Disabled.class);
        sinif.as("B-16: " + sinif.getDescription()).check(testler);
        metot.as("B-16: " + metot.getDescription()).check(testler);
    }

    @Test
    void b22HerServisVeDenetleyicininTestiVardir() {
        Set<String> testAdlari = testler.stream().map(JavaClass::getName).collect(Collectors.toSet());
        denetle(
                "B-22",
                classes()
                        .that()
                        .haveSimpleNameEndingWith("Servisi")
                        .or()
                        .haveSimpleNameEndingWith("Denetleyici")
                        .should(kosul(
                                "aynı pakette adı Test ile biten bir teste sahip olmalı",
                                s -> testAdlari.contains(s.getName() + "Test"))));
    }

    private static void denetle(String no, ArchRule kural) {
        kural.as(no + " (backend/KURALLAR.md): " + kural.getDescription())
                .allowEmptyShould(true)
                .check(uygulama);
    }

    private static ArchRule adEki(String ek, DescribedPredicate<JavaClass> gorev) {
        return classes()
                .should(kosul(
                        gorev.getDescription() + " ise adı " + ek + " ile bitmeli, değilse bu eki kullanmamalı",
                        s -> gorev.test(s) == s.getSimpleName().endsWith(ek)));
    }

    private static boolean denetleyiciMi(JavaClass sinif) {
        return sinif.isAnnotatedWith(RestController.class) || sinif.isAnnotatedWith(Controller.class);
    }

    private static boolean saatsizSimdi(JavaMethodCall cagri) {
        String sinif = cagri.getTargetOwner().getName();
        boolean parametresiz = cagri.getTarget().getRawParameterTypes().isEmpty();
        return (sinif.startsWith("java.time.") && cagri.getName().equals("now") && parametresiz)
                || (sinif.equals("java.lang.System") && cagri.getName().equals("currentTimeMillis"));
    }

    private static ArchCondition<JavaClass> kosul(String aciklama, java.util.function.Predicate<JavaClass> uygunMu) {
        return new ArchCondition<>(aciklama) {
            @Override
            public void check(JavaClass sinif, ConditionEvents olaylar) {
                if (!uygunMu.test(sinif)) {
                    olaylar.add(SimpleConditionEvent.violated(sinif, sinif.getName() + ": " + aciklama));
                }
            }
        };
    }
}
