package it.pintux.life.common.triggers;

import it.pintux.life.common.utils.FormPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

public final class TriggerDispatcher {

    public static final long DEFAULT_DEBOUNCE_MILLIS = 1000;

    private final Predicate<UUID> isBedrock;
    private final BiPredicate<FormPlayer, String> quietOpener;
    private final LongSupplier clock;
    private final long debounceMillis;
    private final Map<UUID, Long> lastOpen = new ConcurrentHashMap<>();
    private final Map<UUID, Object> locks = new ConcurrentHashMap<>();

    public TriggerDispatcher(Predicate<UUID> isBedrock, BiPredicate<FormPlayer, String> quietOpener,
                             LongSupplier clock, long debounceMillis) {
        this.isBedrock = isBedrock;
        this.quietOpener = quietOpener;
        this.clock = clock;
        this.debounceMillis = debounceMillis;
    }

    public long now() {
        return clock.getAsLong();
    }

    public boolean fire(FormPlayer player, String formName, long originMillis) {
        UUID id = player.getUniqueId();
        if (!isBedrock.test(id)) {
            return false;
        }
        synchronized (locks.computeIfAbsent(id, k -> new Object())) {
            Long last = lastOpen.get(id);
            if (last != null && (now() - last < debounceMillis || last >= originMillis)) {
                return false;
            }
            if (!quietOpener.test(player, formName)) {
                return false;
            }
            lastOpen.put(id, now());
            return true;
        }
    }

    public void forget(UUID player) {
        lastOpen.remove(player);
        locks.remove(player);
    }
}
