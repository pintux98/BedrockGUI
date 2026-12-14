package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerOptions;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.plugin.Plugin;

import java.util.Set;

public final class WorldChangeTrigger extends PaperListenerTrigger {

    public WorldChangeTrigger(Plugin plugin, PlatformScheduler scheduler) {
        super(plugin, scheduler);
    }

    @Override
    public String getTriggerType() {
        return "world_change";
    }

    @Override
    public boolean isValidConfig(TriggerOptions options) {
        return true;
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("delay");
    }

    @Override
    public String getDescription() {
        return "Opens the form shortly after a Bedrock player changes world";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: world_change", "type: world_change, delay: 2s"};
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldChange(PlayerChangedWorldEvent e) {
        fireLater(e.getPlayer(), b -> true);
    }
}
