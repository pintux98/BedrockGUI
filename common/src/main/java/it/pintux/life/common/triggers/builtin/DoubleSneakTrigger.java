package it.pintux.life.common.triggers.builtin;

import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;

import java.util.Set;
import java.util.UUID;

public final class DoubleSneakTrigger extends GestureTrigger {

    public DoubleSneakTrigger(InputHub hub) {
        super(hub);
    }

    @Override
    public String getTriggerType() {
        return "double_sneak";
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("count", "window");
    }

    @Override
    public String getDescription() {
        return "Opens the form when a player taps sneak repeatedly";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: double_sneak", "type: double_sneak, count: 3, window: 800ms"};
    }

    @Override
    protected void onInput(InputEvent e) {
        if (e.type() != InputType.SNEAK_START) {
            return;
        }
        UUID id = e.player().getUniqueId();
        boolean fired = fireFirst(e, b -> hit(id, b, e.timeMillis(), b.options().getMillis("window", 500),
                b.options().getInt("count", 2, 2, 10)), e.timeMillis());
        if (fired) {
            resetHits(id);
        }
    }
}
