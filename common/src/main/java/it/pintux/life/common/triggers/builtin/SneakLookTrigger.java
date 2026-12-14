package it.pintux.life.common.triggers.builtin;

import it.pintux.life.common.triggers.TriggerOptions;
import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;

import java.util.Set;

public final class SneakLookTrigger extends GestureTrigger {

    public SneakLookTrigger(InputHub hub) {
        super(hub);
    }

    @Override
    public String getTriggerType() {
        return "sneak_look";
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("direction", "angle");
    }

    @Override
    public boolean isValidConfig(TriggerOptions options) {
        String d = options.getString("direction", "down");
        return d.equalsIgnoreCase("up") || d.equalsIgnoreCase("down");
    }

    @Override
    public String getDescription() {
        return "Opens the form when a player starts sneaking while looking up or down";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: sneak_look, direction: down", "type: sneak_look, direction: up, angle: 60"};
    }

    @Override
    protected void onInput(InputEvent e) {
        if (e.type() != InputType.SNEAK_START) {
            return;
        }
        fireFirst(e, b -> {
            double angle = b.options().getDouble("angle", 70, 0, 90);
            return b.options().getString("direction", "down").equalsIgnoreCase("up")
                    ? e.pitch() <= -angle
                    : e.pitch() >= angle;
        }, e.timeMillis());
    }
}
