package it.pintux.life.common.triggers.builtin;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerBinding;
import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;

import java.util.Set;
import java.util.UUID;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class SneakHoldTrigger extends GestureTrigger {

    private static final AtomicLong PRESSES = new AtomicLong();

    private final PlatformScheduler scheduler;
    private final Map<UUID, Long> presses = state(new ConcurrentHashMap<>());

    public SneakHoldTrigger(InputHub hub, PlatformScheduler scheduler) {
        super(hub);
        this.scheduler = scheduler;
    }

    @Override
    public String getTriggerType() {
        return "sneak_hold";
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("duration");
    }

    @Override
    public String getDescription() {
        return "Opens the form when a player keeps sneaking for a while";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: sneak_hold", "type: sneak_hold, duration: 3s"};
    }

    @Override
    protected void onInput(InputEvent e) {
        UUID id = e.player().getUniqueId();
        if (e.type() == InputType.SNEAK_STOP) {
            presses.remove(id);
            return;
        }
        if (e.type() != InputType.SNEAK_START) {
            return;
        }
        long press = PRESSES.incrementAndGet();
        presses.put(id, press);
        for (TriggerBinding b : bindings()) {
            scheduler.runLaterSync(b.options().getMillis("duration", 2000), () -> {
                Long current = presses.get(id);
                if (current != null && current == press) {
                    fireFirst(e, x -> x == b, e.timeMillis());
                }
            });
        }
    }
}
