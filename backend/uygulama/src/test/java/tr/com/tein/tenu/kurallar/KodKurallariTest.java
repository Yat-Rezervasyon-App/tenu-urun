package tr.com.tein.tenu.kurallar;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.members;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static tr.com.tein.tenu.kurallar.KuralDenetimi.KOK;
import static tr.com.tein.tenu.kurallar.KuralDenetimi.denetle;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.GeneralCodingRules;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.Clock;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ExceptionHandler;

/** backend/KURALLAR.md dosyasındaki kod yazım kurallarını derlenmiş kodda denetler. */
class KodKurallariTest {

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
                                "saat verilmeden şimdiki zamanı okuyor", KodKurallariTest::saatsizSimdi)));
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
        sinif.as("B-16: " + sinif.getDescription()).check(KuralDenetimi.TESTLER);
        metot.as("B-16: " + metot.getDescription()).check(KuralDenetimi.TESTLER);
    }

    /** Saat verilmeden okunan her zaman: now(), now(ZoneId), Clock.systemUTC(), currentTimeMillis(). */
    private static boolean saatsizSimdi(JavaMethodCall cagri) {
        String sinif = cagri.getTargetOwner().getName();
        String metot = cagri.getName();
        boolean saatVerildi =
                cagri.getTarget().getRawParameterTypes().stream().anyMatch(t -> t.isEquivalentTo(Clock.class));
        boolean kendiSaatiniKuruyor = sinif.equals("java.time.Clock")
                && metot.startsWith("system")
                && !cagri.getOriginOwner().getSimpleName().equals("ZamanAyari");
        return (sinif.startsWith("java.time.") && metot.equals("now") && !saatVerildi)
                || kendiSaatiniKuruyor
                || (sinif.equals("java.lang.System") && metot.equals("currentTimeMillis"));
    }
}
