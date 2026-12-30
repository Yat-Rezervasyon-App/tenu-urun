package tr.com.tein.tenu.ortak;

import java.util.UUID;
import org.slf4j.MDC;

/** İsteğin günlükteki satırlarını birbirine ve hata yanıtına bağlayan kod. */
final class IzKodu {

    /** {@code application.yml} içindeki günlük biçimi de bu adı kullanır. */
    static final String AD = "izKodu";

    private IzKodu() {}

    static String uret() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    static String simdiki() {
        return MDC.get(AD);
    }
}
