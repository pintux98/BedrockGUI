package it.pintux.life.common.triggers.input;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class InputEdgeTracker {

    private record State(boolean shift, boolean jump) {
    }

    private static final State IDLE = new State(false, false);

    private final Map<UUID, State> states = new ConcurrentHashMap<>();

    public List<InputType> update(UUID player, boolean shift, boolean jump) {
        State prev = states.put(player, new State(shift, jump));
        if (prev == null) {
            prev = IDLE;
        }
        List<InputType> out = new ArrayList<>(2);
        if (shift != prev.shift()) {
            out.add(shift ? InputType.SNEAK_START : InputType.SNEAK_STOP);
        }
        if (jump && !prev.jump()) {
            out.add(InputType.JUMP);
        }
        return out;
    }

    public void forget(UUID player) {
        states.remove(player);
    }
}
