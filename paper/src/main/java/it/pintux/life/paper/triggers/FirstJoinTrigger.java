package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerOptions;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

import java.util.Set;

public final class FirstJoinTrigger extends PaperListenerTrigger {

    public FirstJoinTrigger(Plugin plugin, PlatformScheduler scheduler) {
        super(plugin, scheduler);
    }

    @Override
    public String getTriggerType() {
        return "first_join";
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
        return "Opens the form shortly after a Bedrock player joins for the first time";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: first_join", "type: first_join, delay: 2s"};
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent e) {
        if (!e.getPlayer().hasPlayedBefore()) {
            fireLater(e.getPlayer(), b -> true);
        }
    }
}
