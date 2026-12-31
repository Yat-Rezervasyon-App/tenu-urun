package tr.com.tein.tenu.isleme;

import java.time.Clock;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

@Service
@Profile("isci")
class SahiplikTakibiServisi {
    private static final Logger log = LoggerFactory.getLogger(SahiplikTakibiServisi.class);
    private static final Duration YENILEME_ARALIGI = Duration.ofSeconds(30);
    private final IsciServisi isci;
    private final TaskScheduler zamanlayici;
    private final Clock saat;

    SahiplikTakibiServisi(IsciServisi isci, @Qualifier("sahiplikZamanlayicisi") TaskScheduler zamanlayici, Clock saat) {
        this.isci = isci;
        this.zamanlayici = zamanlayici;
        this.saat = saat;
    }

    SahiplikTakibi baslat(SahiplenilenIs is, Runnable islemiDurdur) {
        SahiplikTakibi takip = new SahiplikTakibi();
        var gorev = zamanlayici.scheduleAtFixedRate(
                () -> yenile(is, takip, islemiDurdur), saat.instant().plus(YENILEME_ARALIGI), YENILEME_ARALIGI);
        takip.zamanlamaAta(gorev);
        return takip;
    }

    private void yenile(SahiplenilenIs is, SahiplikTakibi takip, Runnable islemiDurdur) {
        if (!takip.etkinMi()) {
            return;
        }
        boolean yenilendi;
        try {
            yenilendi = isci.sahipligiYenile(is);
        } catch (RuntimeException hata) {
            log.warn("İş sahipliği yenilenemedi: {}", is.id());
            yenilendi = false;
        }
        if (!yenilendi && takip.durdur()) {
            islemiDurdur.run();
        }
    }
}
