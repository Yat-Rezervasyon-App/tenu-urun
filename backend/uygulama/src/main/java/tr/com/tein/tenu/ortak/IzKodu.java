package tr.com.tein.tenu.ortak;

import java.util.UUID;

/** İsteğin günlükteki satırlarını birbirine bağlayan kod. */
final class IzKodu {

    /** {@code application.yml} içindeki günlük biçimi de bu adı kullanır. */
    static final String AD = "izKodu";

    private IzKodu() {}

    static String uret() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
