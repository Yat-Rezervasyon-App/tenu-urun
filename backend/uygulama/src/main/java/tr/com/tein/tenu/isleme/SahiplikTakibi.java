package tr.com.tein.tenu.isleme;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

final class SahiplikTakibi implements AutoCloseable {
    private final AtomicBoolean etkin = new AtomicBoolean(true);
    private final AtomicReference<ScheduledFuture<?>> zamanlama = new AtomicReference<>();

    void zamanlamaAta(ScheduledFuture<?> gorev) {
        zamanlama.set(gorev);
        if (!etkin.get()) {
            gorev.cancel(false);
        }
    }

    boolean etkinMi() {
        return etkin.get();
    }

    boolean durdur() {
        boolean degisti = etkin.getAndSet(false);
        ScheduledFuture<?> gorev = zamanlama.get();
        if (gorev != null) {
            gorev.cancel(false);
        }
        return degisti;
    }

    @Override
    public void close() {
        durdur();
    }
}
