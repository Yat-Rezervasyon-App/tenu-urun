package tr.com.tein.tenu.ortak;

import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;

/**
 * Bir listenin sırası ve o sıradaki yeri. Sayfa numarası yerine son kaydın yeri taşınır; böylece liste okunurken eklenen
 * kayıt, başka bir kaydın atlanmasına veya iki kez gelmesine yol açmaz.
 *
 * <p>Sıralanan alan boş geçilemeyen ({@code NOT NULL}) bir alan olmalıdır. Değeri eşit kayıtlar {@code id} ile sıralanır.
 *
 * <p>{@code sonraki} gizli veya imzalı değildir: içindeki değer istemciye görünür ve değiştirilebilir. Bu yüzden erişimi
 * her zaman sorgudaki kurum ve yetki koşulu sınırlar (B-20).
 */
public final class SayfaSirasi {

    private static final String KIMLIK = "id";
    private static final String AYRAC = ",";

    private final String alan;
    private final Function<String, ?> cozucu;
    private final Sort siralama;

    private SayfaSirasi(Sort.Direction yon, String alan, Function<String, ?> cozucu) {
        this.alan = alan;
        this.cozucu = cozucu;
        this.siralama = Sort.by(yon, alan, KIMLIK);
    }

    /** {@code cozucu}, alanın {@code toString()} çıktısını geri çevirir: {@code Instant::parse}. */
    public static SayfaSirasi artan(String alan, Function<String, ?> cozucu) {
        return new SayfaSirasi(Sort.Direction.ASC, alan, cozucu);
    }

    /** {@code cozucu}, alanın {@code toString()} çıktısını geri çevirir: {@code Instant::parse}. */
    public static SayfaSirasi azalan(String alan, Function<String, ?> cozucu) {
        return new SayfaSirasi(Sort.Direction.DESC, alan, cozucu);
    }

    public Sort siralama() {
        return siralama;
    }

    /** İstekte {@code sonraki} yoksa listenin başı. */
    public ScrollPosition konum(String sonraki) {
        if (sonraki == null) {
            return ScrollPosition.keyset();
        }
        try {
            String metin = new String(Base64.getUrlDecoder().decode(sonraki), StandardCharsets.UTF_8);
            String[] parcalar = metin.split(AYRAC, 2);
            if (parcalar.length != 2) {
                throw gecersizSayfa();
            }
            Object deger = cozucu.apply(parcalar[1]);
            if (!saklanabilirMi(deger)) {
                throw gecersizSayfa();
            }
            return ScrollPosition.forward(Map.of(KIMLIK, UUID.fromString(parcalar[0]), alan, deger));
        } catch (IllegalArgumentException | DateTimeException hata) {
            throw gecersizSayfa();
        }
    }

    public <V, Y> SayfaYaniti<Y> yanit(Window<V> pencere, Function<? super V, ? extends Y> cevirici) {
        String sonraki = pencere.hasNext() ? kodla(pencere.positionAt(pencere.size() - 1)) : null;
        return new SayfaYaniti<>(pencere.stream().<Y>map(cevirici).toList(), sonraki);
    }

    private String kodla(ScrollPosition konum) {
        Map<String, Object> degerler = ((KeysetScrollPosition) konum).getKeys();
        String metin = degerler.get(KIMLIK) + AYRAC + degerler.get(alan);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(metin.getBytes(StandardCharsets.UTF_8));
    }

    /** Java'nın okuyup PostgreSQL'in saklayamadığı değer sorguya giderse yanıt 400 yerine 500 olurdu. */
    private static boolean saklanabilirMi(Object deger) {
        return switch (deger) {
            case Instant zaman -> yilUygunMu(zaman.atOffset(ZoneOffset.UTC).getYear());
            case LocalDate gun -> yilUygunMu(gun.getYear());
            case String metin -> metin.indexOf('\0') < 0;
            default -> true;
        };
    }

    private static boolean yilUygunMu(int yil) {
        return yil >= 1 && yil <= 9999;
    }

    private static UygulamaHatasi gecersizSayfa() {
        return new UygulamaHatasi(
                HataTuru.GECERSIZ_ISTEK, HataTuru.GECERSIZ_ISTEK.name(), "Liste kaldığı yerden okunamadı. Yenileyin.");
    }
}
