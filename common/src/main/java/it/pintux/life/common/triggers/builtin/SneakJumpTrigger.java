package it.pintux.life.common.triggers.builtin;

import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;

import java.util.Set;

public final class SneakJumpTrigger extends GestureTrigger {

    public SneakJumpTrigger(InputHub hub) {
        super(hub);
    }

    @Override
    public String getTriggerType() {
        return "sneak_jump";
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of();
    }

    @Override
    public String getDescription() {
        return "Opens the form when a player jumps while sneaking";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: sneak_jump"};
    }

    @Override
    protected void onInput(InputEvent e) {
        trackSneak(e);
        if (e.type() == InputType.JUMP && isSneaking(e.player().getUniqueId())) {
            fireFirst(e, b -> true, e.timeMillis());
        }
    }
}
