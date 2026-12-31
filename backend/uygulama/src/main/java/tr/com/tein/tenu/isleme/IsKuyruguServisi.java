package tr.com.tein.tenu.isleme;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IsKuyruguServisi {

    private final IsKuyruguDeposu depo;
    private final Clock saat;
    private final Optional<KayitYetkisi> yetki;

    IsKuyruguServisi(IsKuyruguDeposu depo, Clock saat, Optional<KayitYetkisi> yetki) {
        this.depo = depo;
        this.saat = saat;
        this.yetki = yetki;
    }

    @Transactional
    public boolean kuyrugaEkle(UUID kayitId) {
        UUID kurumId = yetki.flatMap(denetim -> denetim.yetkiliKurumId(kayitId))
                .orElseThrow(() -> new AccessDeniedException("Kayıt işlenemiyor."));

        return depo.aktifIsYoksaEkle(UUID.randomUUID(), kurumId, kayitId, saat.instant()) == 1;
    }
}
