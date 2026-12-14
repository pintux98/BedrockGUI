package it.pintux.life.velocity.triggers;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerBinding;
import it.pintux.life.common.triggers.TriggerHandler;
import it.pintux.life.common.triggers.TriggerOptions;
import it.pintux.life.common.utils.FormSender;
import it.pintux.life.velocity.utils.VelocityPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class ServerSwitchTrigger implements TriggerHandler {

    private final ProxyServer server;
    private final Object plugin;
    private final FormSender formSender;
    private final PlatformScheduler scheduler;
    private volatile List<TriggerBinding> bindings = List.of();

    public ServerSwitchTrigger(ProxyServer server, Object plugin, FormSender formSender, PlatformScheduler scheduler) {
        this.server = server;
        this.plugin = plugin;
        this.formSender = formSender;
        this.scheduler = scheduler;
    }

    @Override
    public String getTriggerType() {
        return "server_switch";
    }

    @Override
    public boolean isValidConfig(TriggerOptions options) {
        return true;
    }

    @Override
    public Set<String> getOptionKeys() {
        return Set.of("servers", "delay");
    }

    @Override
    public String getDescription() {
        return "Opens the form shortly after a Bedrock player switches to another server";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: server_switch", "type: server_switch, servers: [lobby], delay: 2s"};
    }

    @Override
    public void start(List<TriggerBinding> bindings) {
        this.bindings = List.copyOf(bindings);
        server.getEventManager().unregisterListener(plugin, this);
        server.getEventManager().register(plugin, this);
    }

    @Override
    public void stop() {
        server.getEventManager().unregisterListener(plugin, this);
        bindings = List.of();
    }

    private static boolean onServer(TriggerBinding b, String name) {
        List<String> filter = b.options().getStringList("servers");
        if (filter.isEmpty()) {
            return true;
        }
        for (String f : filter) {
            if (f.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public void onConnect(ServerPostConnectEvent e) {
        Player p = e.getPlayer();
        if (!formSender.isBedrockPlayer(p.getUniqueId())) {
            return;
        }
        String name = p.getCurrentServer().map(s -> s.getServerInfo().getName()).orElse(null);
        if (name == null) {
            return;
        }
        long origin = System.currentTimeMillis();
        List<TriggerBinding> selected = new ArrayList<>();
        Set<Long> delays = new TreeSet<>();
        for (TriggerBinding b : bindings) {
            if (onServer(b, name)) {
                selected.add(b);
                delays.add(b.options().getMillis("delay", 1000));
            }
        }
        for (long delay : delays) {
            scheduler.runLaterSync(delay, () -> {
                if (!p.isActive()
                        || !p.getCurrentServer().map(s -> s.getServerInfo().getName().equals(name)).orElse(false)) {
                    return;
                }
                VelocityPlayer player = new VelocityPlayer(p);
                for (TriggerBinding b : selected) {
                    if (b.options().getMillis("delay", 1000) == delay && b.fire(player, origin)) {
                        return;
                    }
                }
            });
        }
    }
}
