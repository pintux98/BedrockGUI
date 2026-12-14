package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerOptions;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;

import java.util.Set;

public final class RespawnTrigger extends PaperListenerTrigger {

    public RespawnTrigger(Plugin plugin, PlatformScheduler scheduler) {
        super(plugin, scheduler);
    }

    @Override
    public String getTriggerType() {
        return "respawn";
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
        return "Opens the form shortly after a Bedrock player respawns";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: respawn", "type: respawn, delay: 2s"};
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent e) {
        fireLater(e.getPlayer(), b -> true);
    }
}
