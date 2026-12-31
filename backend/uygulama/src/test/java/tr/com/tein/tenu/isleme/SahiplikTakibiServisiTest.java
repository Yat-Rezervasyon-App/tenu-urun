package tr.com.tein.tenu.isleme;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.scheduling.TaskScheduler;

class SahiplikTakibiServisiTest {
    private final IsciServisi isci = mock(IsciServisi.class);
    private final TaskScheduler zamanlayici = mock(TaskScheduler.class);
    private final ScheduledFuture<?> gorev = mock(ScheduledFuture.class);
    private final Runnable durdur = mock(Runnable.class);
    private final Instant simdi = Instant.parse("2026-12-31T08:00:00Z");
    private final SahiplenilenIs is = new SahiplenilenIs(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            Asama.YAZIYA_DOKME,
            UUID.randomUUID(),
            simdi.plusSeconds(90));
    private final SahiplikTakibiServisi servis =
            new SahiplikTakibiServisi(isci, zamanlayici, Clock.fixed(simdi, ZoneOffset.UTC));

    private Runnable zamanlananIs(SahiplikTakibi[] takip) {
        var eylem = ArgumentCaptor.forClass(Runnable.class);
        org.mockito.Mockito.doReturn(gorev)
                .when(zamanlayici)
                .scheduleAtFixedRate(any(Runnable.class), any(Instant.class), any(Duration.class));
        takip[0] = servis.baslat(is, durdur);
        verify(zamanlayici).scheduleAtFixedRate(eylem.capture(), eq(simdi.plusSeconds(30)), eq(Duration.ofSeconds(30)));
        return eylem.getValue();
    }

    @Test
    void sahiplikOtuzSaniyedeBirYenilenir() {
        SahiplikTakibi[] takip = new SahiplikTakibi[1];
        Runnable yenile = zamanlananIs(takip);
        when(isci.sahipligiYenile(is)).thenReturn(true);
        yenile.run();
        verify(isci).sahipligiYenile(is);
        verifyNoInteractions(durdur);
        assertThat(takip[0].etkinMi()).isTrue();
    }

    @Test
    void sahiplikKaybindaIslemBirKezDurdurulur() {
        SahiplikTakibi[] takip = new SahiplikTakibi[1];
        Runnable yenile = zamanlananIs(takip);
        when(isci.sahipligiYenile(is)).thenReturn(false);
        yenile.run();
        yenile.run();
        verify(durdur).run();
        verify(gorev).cancel(false);
        verify(isci).sahipligiYenile(is);
    }

    @Test
    void veritabaniHatasindaIslemDurdurulur() {
        SahiplikTakibi[] takip = new SahiplikTakibi[1];
        Runnable yenile = zamanlananIs(takip);
        when(isci.sahipligiYenile(is)).thenThrow(new IllegalStateException());
        yenile.run();
        verify(durdur).run();
        verify(gorev).cancel(false);
    }

    @Test
    void normalBitisteTakipKapanir() {
        SahiplikTakibi[] takip = new SahiplikTakibi[1];
        Runnable yenile = zamanlananIs(takip);
        takip[0].close();
        yenile.run();
        verify(gorev).cancel(false);
        verifyNoInteractions(isci, durdur);
    }
}
