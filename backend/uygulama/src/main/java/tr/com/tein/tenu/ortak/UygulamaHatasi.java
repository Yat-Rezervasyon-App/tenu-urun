package tr.com.tein.tenu.ortak;

/**
 * Servislerin bilerek fırlattığı hata. Mesaj kullanıcıya gösterilir; toplantı içeriği veya kişisel veri taşımaz.
 *
 * <p>Uygulamanın ayrı davranması gereken durumda paket kendi {@code …Hatasi} sınıfını bundan türetip özel kod verir.
 */
public class UygulamaHatasi extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final HataTuru tur;
    private final String kod;

    public UygulamaHatasi(HataTuru tur) {
        this(tur, tur.name(), tur.mesaj());
    }

    public UygulamaHatasi(HataTuru tur, String kod, String mesaj) {
        super(mesaj);
        this.tur = tur;
        this.kod = kod;
    }

    HataTuru tur() {
        return tur;
    }

    String kod() {
        return kod;
    }
}
