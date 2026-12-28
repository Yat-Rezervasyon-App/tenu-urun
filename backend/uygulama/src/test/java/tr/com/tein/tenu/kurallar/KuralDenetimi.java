package tr.com.tein.tenu.kurallar;

import static tr.com.tein.tenu.kurallar.KuralDenetimi.KOK;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.function.Predicate;

/** Kural testlerinin ortak parçaları. Test değildir. */
final class KuralDenetimi {

    static final String KOK = "tr.com.tein.tenu";

    static final JavaClasses UYGULAMA = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages(KOK);

    static final JavaClasses TESTLER = new ClassFileImporter()
            .withImportOption(new ImportOption.OnlyIncludeTests())
            .importPackages(KOK);

    private KuralDenetimi() {}

    static void denetle(String no, ArchRule kural) {
        kural.as(no + " (backend/KURALLAR.md): " + kural.getDescription())
                .allowEmptyShould(true)
                .check(UYGULAMA);
    }

    static ArchCondition<JavaClass> kosul(String aciklama, Predicate<JavaClass> uygunMu) {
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
