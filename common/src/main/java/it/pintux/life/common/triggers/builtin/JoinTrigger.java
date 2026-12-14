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

public final class JoinTrigger extends GestureTrigger {

    private static final AtomicLong SESSIONS = new AtomicLong();

    private final PlatformScheduler scheduler;
    private final Map<UUID, Long> joins = state(new ConcurrentHashMap<>());

    public JoinTrigger(InputHub hub, PlatformScheduler scheduler) {
        super(hub);
        this.scheduler = scheduler;
    }

    @Override
    public String getTriggerType() {
        return "join";
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("delay");
    }

    @Override
    public String getDescription() {
        return "Opens the form shortly after a Bedrock player joins";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: join", "type: join, delay: 2s"};
    }

    @Override
    protected void onInput(InputEvent e) {
        if (e.type() != InputType.JOIN) {
            return;
        }
        UUID id = e.player().getUniqueId();
        long session = SESSIONS.incrementAndGet();
        joins.put(id, session);
        for (TriggerBinding b : bindings()) {
            long delay = b.options().getMillis("delay", 1000);
            if (delay <= 0) {
                if (fireFirst(e, x -> x == b, e.timeMillis())) {
                    return;
                }
            } else {
                scheduler.runLaterSync(delay, () -> {
                    Long current = joins.get(id);
                    if (current != null && current == session) {
                        fireFirst(e, x -> x == b, e.timeMillis());
                    }
                });
            }
        }
    }
}
