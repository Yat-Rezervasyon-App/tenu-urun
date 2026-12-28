package tr.com.tein.tenu.kurallar;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Derlenmiş kodda görünmeyen kuralları kaynak dosyalarda ve Flyway dosyalarında denetler. */
class KaynakKurallariTest {

    private static final Path GOC_KLASORU = Path.of("src/main/resources/db/migration");
    private static final int EN_COK_SATIR = 400;
    private static final Pattern GOC_ADI = Pattern.compile("V20\\d{6}_\\d{4}__[a-z0-9]+(_[a-z0-9]+)*\\.sql");
    private static final Pattern TABLO = Pattern.compile(
            "create\\s+table\\s+(?:if\\s+not\\s+exists\\s+)?([\\w.\"]+)\\s*\\((.*?)\\)\\s*;", Pattern.DOTALL);

    @Test
    void b15DosyaUzunluguVeIceAktarma() throws IOException {
        List<String> ihlaller = new ArrayList<>();
        for (Path dosya : dosyalar(Path.of("src/main/java"), ".java")) {
            List<String> satirlar = Files.readAllLines(dosya);
            if (satirlar.size() > EN_COK_SATIR) {
                ihlaller.add(dosya + ": " + satirlar.size() + " satır, en çok " + EN_COK_SATIR);
            }
            satirlar.stream()
                    .filter(s -> s.startsWith("import ") && s.endsWith("*;"))
                    .forEach(s -> ihlaller.add(dosya + ": " + s));
        }
        assertThat(ihlaller).as("B-15 (backend/KURALLAR.md)").isEmpty();
    }

    @Test
    void b16DenetimSusturulmaz() throws IOException {
        List<String> yasaklar = List.of("@Suppress" + "Warnings", "spotless" + ":off", "NO" + "SONAR");
        List<String> ihlaller = new ArrayList<>();
        for (Path dosya : dosyalar(Path.of("src"), ".java")) {
            String metin = Files.readString(dosya);
            yasaklar.stream().filter(metin::contains).forEach(y -> ihlaller.add(dosya + ": " + y));
        }
        assertThat(ihlaller).as("B-16 (backend/KURALLAR.md)").isEmpty();
    }

    @Test
    void b17GocDosyasiAdiTarihleBaslar() throws IOException {
        List<String> ihlaller = new ArrayList<>();
        Set<String> surumler = new HashSet<>();
        for (Path dosya : dosyalar(GOC_KLASORU, "")) {
            String ad = dosya.getFileName().toString();
            if (ad.equals("README.md")) {
                continue;
            }
            if (!GOC_ADI.matcher(ad).matches()) {
                ihlaller.add(ad + ": beklenen biçim V20270118_1030__davet.sql");
            } else if (!surumler.add(ad.substring(0, ad.indexOf("__")))) {
                ihlaller.add(ad + ": aynı tarih ve saatte başka dosya var");
            }
        }
        assertThat(ihlaller).as("B-17 (backend/KURALLAR.md)").isEmpty();
    }

    @Test
    void b18TablolarOrtakAlanlariTasir() throws IOException {
        List<String> ihlaller = new ArrayList<>();
        for (Path dosya : dosyalar(GOC_KLASORU, ".sql")) {
            String sql = Files.readString(dosya).replaceAll("--.*", "").toLowerCase(Locale.ROOT);
            Matcher tablo = TABLO.matcher(sql);
            while (tablo.find()) {
                String ad = tablo.group(1);
                String govde = tablo.group(2);
                alanDenetle(ihlaller, ad, govde, "\\bid\\s+uuid\\s+primary\\s+key", "id uuid primary key");
                alanDenetle(ihlaller, ad, govde, "\\bolusturma\\s+timestamptz\\s+not\\s+null", "olusturma timestamptz");
                if (!ad.equals("kurum")) {
                    alanDenetle(ihlaller, ad, govde, "\\bkurum_id\\s+uuid\\s+not\\s+null", "kurum_id uuid not null");
                }
                if (Pattern.compile("\\btimestamp\\b(?!\\s+with\\s+time\\s+zone)")
                        .matcher(govde)
                        .find()) {
                    ihlaller.add(ad + ": timestamp yerine timestamptz kullanılmalı");
                }
            }
        }
        assertThat(ihlaller).as("B-18 (backend/KURALLAR.md)").isEmpty();
    }

    private static void alanDenetle(List<String> ihlaller, String tablo, String govde, String desen, String beklenen) {
        if (!Pattern.compile(desen).matcher(govde).find()) {
            ihlaller.add(tablo + ": eksik alan, " + beklenen);
        }
    }

    private static List<Path> dosyalar(Path klasor, String uzanti) throws IOException {
        try (Stream<Path> akis = Files.walk(klasor)) {
            return akis.filter(Files::isRegularFile)
                    .filter(d -> !d.getFileName().toString().startsWith("."))
                    .filter(d -> d.toString().endsWith(uzanti))
                    .sorted()
                    .toList();
        }
    }
}
