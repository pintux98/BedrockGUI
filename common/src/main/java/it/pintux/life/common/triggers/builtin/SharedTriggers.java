package it.pintux.life.common.triggers.builtin;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerRegistry;
import it.pintux.life.common.triggers.input.InputHub;

public final class SharedTriggers {

    private SharedTriggers() {
    }

    public static void register(TriggerRegistry registry, InputHub hub, PlatformScheduler scheduler,
                                boolean inputsAvailable) {
        registry.registerHandler(new JoinTrigger(hub, scheduler));
        if (inputsAvailable) {
            registry.registerHandler(new DoubleSneakTrigger(hub));
            registry.registerHandler(new SneakHoldTrigger(hub, scheduler));
            registry.registerHandler(new SneakLookTrigger(hub));
            registry.registerHandler(new SneakJumpTrigger(hub));
            registry.registerHandler(new SneakSwingTrigger(hub));
        }
    }
}
