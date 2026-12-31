package tr.com.tein.tenu.kurallar;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SQL veya JPQL metninde okunan ve yazılan tablo adlarını bulur. Test değildir.
 *
 * <p>Tablo beklenen yerde okunamayan bir parça varsa onu da ad sayar; böylece denetim sessizce geçmez.
 */
final class SorguMetni {

    private static final String AD = "(?:\"(?:[^\"]|\"\")*\"|`[^`]*`|[\\p{L}_][\\p{L}\\p{N}_$]*)";
    private static final Pattern PARCA = Pattern.compile(
            "(?<yorum>--[^\\n]*|/\\*.*?\\*/)"
                    + "|(?<deger>[eE]'(?:[^'\\\\]|\\\\.|'')*+'|'(?:[^']|'')*+'|\\$(?<etiket>\\w*)\\$.*?\\$\\k<etiket>\\$"
                    + "|[:?][#$]\\{[^}]*}|::?\\w+|\\d[\\w.]*)"
                    + "|(?<kendi>#\\{#entityName})"
                    + "|(?<ad>" + AD + "(?:\\s*\\.\\s*" + AD + ")*)"
                    + "|\\S",
            Pattern.DOTALL);

    /** Tablo beklenirken de anahtar sözcük sayılanlar. */
    private static final Set<String> TABLO_OLMAYAN = Set.of("select", "with", "values", "from");

    private static final Set<String> TABLODAN_ONCE =
            Set.of("only", "lateral", "fetch", "versioned", "into", "table", "in");
    private static final Set<String> LISTEYI_BITIREN = Set.of(
            "where",
            "set",
            "group",
            "order",
            "having",
            "limit",
            "offset",
            "fetch",
            "union",
            "intersect",
            "except",
            "window",
            "returning",
            "for");

    /** İçinde tabloyla ilgisi olmayan "from" geçen işlevler: extract(year from zaman). */
    private static final Set<String> FROM_ALAN_ISLEVLER = Set.of("extract", "substring", "trim", "overlay");

    /** Tablo olmayan "update": for update, for no key update, do update set, then update set. */
    private static final Set<String> UPDATE_ONCESI = Set.of("for", "key", "do", "then");

    private final Set<String> tablolar = new LinkedHashSet<>();
    private final Set<String> geciciler = new HashSet<>();
    private final Deque<Parantez> parantezler = new ArrayDeque<>();
    private Parantez acik = new Parantez();
    private String onceki = ";";

    private SorguMetni() {}

    /** Küçük harfli tablo adları. {@code bilinenler} içinde olmayan WITH adları çıkarılır. */
    static Set<String> tablolar(String metin, Set<String> bilinenler) {
        SorguMetni sorgu = new SorguMetni();
        Matcher parca = PARCA.matcher(metin);
        while (parca.find()) {
            if (parca.group("yorum") == null) {
                sorgu.isle(parca, metin.substring(parca.end()).stripLeading().startsWith("("));
            }
        }
        sorgu.tablolar.removeIf(ad -> sorgu.geciciler.contains(ad) && !bilinenler.contains(ad));
        return sorgu.tablolar;
    }

    private void isle(Matcher parca, boolean parantezGeliyor) {
        String metin = parca.group().toLowerCase(Locale.ROOT);
        boolean tirnakli = metin.startsWith("\"") || metin.startsWith("`");
        if (parca.group("kendi") != null) {
            acik.tabloBekler = false;
        } else if (parca.group("ad") == null) {
            isaret(metin);
        } else if (acik.geciciBekler && !metin.equals("recursive")) {
            geciciler.add(ad(metin));
            acik.geciciBekler = false;
        } else if (acik.tabloBekler && (tirnakli || !TABLO_OLMAYAN.contains(metin))) {
            tablo(metin, tirnakli, parantezGeliyor);
        } else if (!tirnakli) {
            anahtarSozcuk(metin);
        }
        onceki = metin;
    }

    private void isaret(String metin) {
        switch (metin) {
            case "(" -> {
                Parantez yeni = new Parantez();
                yeni.tabloBekler = acik.tabloBekler;
                yeni.islevOlabilir = acik.islevOlabilir;
                yeni.fromTablosuz = FROM_ALAN_ISLEVLER.contains(onceki);
                acik.tabloBekler = false;
                parantezler.push(acik);
                acik = yeni;
            }
            case ")" -> acik = parantezler.isEmpty() ? new Parantez() : parantezler.pop();
            case "," -> {
                acik.tabloBekler |= acik.tabloListesi;
                acik.geciciBekler = acik.geciciListesi;
            }
            case ";" -> acik = new Parantez();
            default -> {
                if (acik.tabloBekler) {
                    tablolar.add(metin);
                    acik.tabloBekler = false;
                }
            }
        }
    }

    private void tablo(String metin, boolean tirnakli, boolean parantezGeliyor) {
        if (!tirnakli && TABLODAN_ONCE.contains(metin)) {
            return;
        }
        acik.tabloBekler = false;
        if (!(acik.islevOlabilir && parantezGeliyor)) {
            tablolar.add(ad(metin));
        }
    }

    private void anahtarSozcuk(String sozcuk) {
        boolean ifadeBasi = onceki.equals(";");
        switch (sozcuk) {
            case "with" -> {
                // JPQL'de "join … with koşul" da yazılır; o, geçici tablo tanımı değildir.
                acik.geciciListesi = acik.geciciBekler = onceki.equals(";") || onceki.equals("(") || acik.ekleme;
                acik.ekleme = false;
                acik.tabloBekler = false;
            }
            case "select", "values" -> {
                acik.tabloBekler = acik.tabloListesi = acik.geciciListesi = acik.ekleme = false;
            }
            case "from" -> {
                boolean karsilastirma = onceki.equals("distinct") && acik.karsilastirma;
                if (!karsilastirma && !acik.fromTablosuz) {
                    acik.bekle(true, true);
                }
            }
            case "join" -> {
                acik.bekle(acik.tabloListesi, true);
                acik.usingTablosu = false;
            }
            case "using" -> {
                if (acik.usingTablosu) {
                    acik.bekle(true, true);
                }
                acik.usingTablosu = false;
            }
            case "into", "table" -> acik.bekle(false, false);
            case "insert", "delete", "merge", "update" -> {
                boolean tablosuz = sozcuk.equals("update") ? UPDATE_ONCESI.contains(onceki) : onceki.equals("then");
                if (!tablosuz) {
                    acik.bekle(false, false);
                    acik.usingTablosu = !sozcuk.equals("update");
                    acik.ekleme = sozcuk.equals("insert");
                }
            }
            default -> {
                if (LISTEYI_BITIREN.contains(sozcuk)) {
                    acik.tabloListesi = false;
                } else if (ifadeBasi) {
                    // truncate, lock, call gibi tanımadığımız ifadelerde ardından gelen adlar tablo sayılır.
                    acik.bekle(true, false);
                }
            }
        }
        acik.karsilastirma =
                sozcuk.equals("is") || acik.karsilastirma && (sozcuk.equals("not") || sozcuk.equals("distinct"));
    }

    private static String ad(String metin) {
        return metin.replaceAll("[\"`\\s]", "");
    }

    /** Bir parantezin içinde nerede olduğumuz. */
    private static final class Parantez {
        private boolean tabloBekler;
        private boolean tabloListesi;
        private boolean islevOlabilir;
        private boolean usingTablosu;
        private boolean fromTablosuz;
        private boolean geciciBekler;
        private boolean geciciListesi;
        private boolean karsilastirma;

        /** "insert into" ile yazılacak satırların başladığı yer arasında; araya WITH girebilir. */
        private boolean ekleme;

        private void bekle(boolean liste, boolean islev) {
            tabloBekler = true;
            tabloListesi = liste;
            islevOlabilir = islev;
            geciciListesi = false;
        }
    }
}
