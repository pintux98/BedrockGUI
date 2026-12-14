package it.pintux.life.common.triggers.builtin;

import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;

import java.util.Set;
import java.util.UUID;

public final class SneakSwingTrigger extends GestureTrigger {

    public SneakSwingTrigger(InputHub hub) {
        super(hub);
    }

    @Override
    public String getTriggerType() {
        return "sneak_swing";
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("count", "window");
    }

    @Override
    public String getDescription() {
        return "Opens the form when a player swings their arm while sneaking";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: sneak_swing", "type: sneak_swing, count: 3, window: 2s"};
    }

    @Override
    protected void onInput(InputEvent e) {
        trackSneak(e);
        UUID id = e.player().getUniqueId();
        if (e.type() == InputType.SNEAK_STOP) {
            resetHits(id);
        } else if (e.type() == InputType.SWING && isSneaking(id)) {
            boolean fired = fireFirst(e, b -> hit(id, b, e.timeMillis(), b.options().getMillis("window", 1000),
                    b.options().getInt("count", 1, 1, 10)), e.timeMillis());
            if (fired) {
                resetHits(id);
            }
        }
    }
}
