package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerRegistry;
import org.bukkit.plugin.Plugin;

public final class PaperTriggers {

    private PaperTriggers() {
    }

    public static void register(Plugin plugin, TriggerRegistry registry, PlatformScheduler scheduler) {
        registry.registerHandler(new FirstJoinTrigger(plugin, scheduler));
        registry.registerHandler(new WorldChangeTrigger(plugin, scheduler));
        registry.registerHandler(new RespawnTrigger(plugin, scheduler));
        registry.registerHandler(new ItemUseTrigger(plugin, scheduler));
        registry.registerHandler(new BlockClickTrigger(plugin, scheduler));
        registry.registerHandler(new EntityClickTrigger(plugin, scheduler));
        registry.registerHandler(new AreaEnterTrigger(plugin, scheduler));
    }
}
