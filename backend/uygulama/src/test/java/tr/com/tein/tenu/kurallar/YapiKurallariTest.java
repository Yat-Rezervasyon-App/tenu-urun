package tr.com.tein.tenu.kurallar;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static tr.com.tein.tenu.kurallar.KuralDenetimi.KOK;
import static tr.com.tein.tenu.kurallar.KuralDenetimi.denetle;
import static tr.com.tein.tenu.kurallar.KuralDenetimi.kosul;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.repository.Repository;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** backend/KURALLAR.md dosyasındaki paket, sınıf ve katman kurallarını derlenmiş kodda denetler. */
class YapiKurallariTest {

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
        denetle(
                "B-05",
                classes()
                        .that()
                        .haveSimpleNameEndingWith("Denetleyici")
                        .should(new ArchCondition<>("gövdede yalnızca …Istegi almalı, …Yaniti veya void dönmeli") {
                            @Override
                            public void check(JavaClass sinif, ConditionEvents olaylar) {
                                sinif.getMethods().stream()
                                        .filter(m -> m.isMetaAnnotatedWith(RequestMapping.class))
                                        .filter(m -> !govdesiUygunMu(m))
                                        .forEach(m -> olaylar.add(SimpleConditionEvent.violated(m, m.getFullName())));
                            }
                        }));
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
    void b22HerServisVeDenetleyicininTestiVardir() {
        Set<String> testAdlari =
                KuralDenetimi.TESTLER.stream().map(JavaClass::getName).collect(Collectors.toSet());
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

    private static ArchRule adEki(String ek, DescribedPredicate<JavaClass> gorev) {
        return classes()
                .should(kosul(
                        gorev.getDescription() + " ise adı " + ek + " ile bitmeli, değilse bu eki kullanmamalı",
                        s -> gorev.test(s) == s.getSimpleName().endsWith(ek)));
    }

    private static boolean denetleyiciMi(JavaClass sinif) {
        return sinif.isAnnotatedWith(RestController.class) || sinif.isAnnotatedWith(Controller.class);
    }

    private static boolean govdesiUygunMu(JavaMethod metot) {
        String donus = metot.getRawReturnType().getSimpleName();
        boolean donusUygun = donus.equals("void") || donus.endsWith("Yaniti");
        boolean istekUygun = metot.getParameters().stream()
                .filter(p -> p.isAnnotatedWith(RequestBody.class))
                .allMatch(p -> p.getRawType().getSimpleName().endsWith("Istegi"));
        return donusUygun && istekUygun;
    }
}
