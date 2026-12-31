package tr.com.tein.tenu.isleme;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("isci")
class IsciServisi {
    private static final Duration SAHIPLIK_SURESI = Duration.ofSeconds(90);
    private final IsKuyruguDeposu depo;
    private final Clock saat;

    IsciServisi(IsKuyruguDeposu depo, Clock saat) {
        this.depo = depo;
        this.saat = saat;
    }

    @Transactional
    Optional<SahiplenilenIs> siradakiniAl(UUID kurumId) {
        Instant simdi = saat.instant();
        return depo.siradakiniKilitle(kurumId, simdi).map(is -> is.sahiplen(simdi.plus(SAHIPLIK_SURESI)));
    }

    @Transactional
    boolean sahipligiYenile(SahiplenilenIs is) {
        Instant simdi = saat.instant();
        return depo.sahipligiUzat(is.kurumId(), is.id(), is.sahiplikId(), simdi, simdi.plus(SAHIPLIK_SURESI)) == 1;
    }

    @Transactional
    boolean asamayiBitir(SahiplenilenIs is) {
        return depo.asamayiBitir(is.kurumId(), is.id(), is.sahiplikId(), saat.instant()) == 1;
    }

    @Transactional
    boolean hataKaydet(SahiplenilenIs is, boolean kalici) {
        return depo.asamaHatasiniKaydet(is.kurumId(), is.id(), is.sahiplikId(), saat.instant(), kalici) == 1;
    }
}
