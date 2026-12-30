package tr.com.tein.tenu.ortak;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Hatanın yerini günlük için metne çevirir. */
final class HataIzi {

    private HataIzi() {}

    /** Hata mesajı yazılmaz: veritabanı ve JSON hataları mesajlarında e-posta veya madde metni taşıyabilir (B-13). */
    static String mesajsiz(Throwable hata) {
        StringBuilder metin = new StringBuilder();
        Set<Throwable> yazilanlar = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Throwable neden = hata; neden != null && yazilanlar.add(neden); neden = neden.getCause()) {
            metin.append(neden == hata ? "" : "Nedeni: ")
                    .append(neden.getClass().getName());
            for (StackTraceElement satir : neden.getStackTrace()) {
                metin.append("\n\tat ").append(satir);
            }
            metin.append('\n');
        }
        return metin.toString();
    }
}
