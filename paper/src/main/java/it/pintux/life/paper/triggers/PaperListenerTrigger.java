package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerBinding;
import it.pintux.life.common.triggers.TriggerHandler;
import it.pintux.life.common.utils.FormSender;
import it.pintux.life.paper.utils.PaperPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

public abstract class PaperListenerTrigger implements TriggerHandler, Listener {

    private final Plugin plugin;
    private final PlatformScheduler scheduler;
    private final FormSender formSender = new FormSender();
    private volatile List<TriggerBinding> bindings = List.of();

    protected PaperListenerTrigger(Plugin plugin, PlatformScheduler scheduler) {
        this.plugin = plugin;
        this.scheduler = scheduler;
    }

    protected final List<TriggerBinding> bindings() {
        return bindings;
    }

    protected abstract Set<String> extraOptionKeys();

    protected void onStop() {
    }

    @Override
    public final Set<String> getOptionKeys() {
        Set<String> keys = new LinkedHashSet<>();
        keys.add("worlds");
        keys.addAll(extraOptionKeys());
        return keys;
    }

    @Override
    public void start(List<TriggerBinding> bindings) {
        this.bindings = List.copyOf(bindings);
        HandlerList.unregisterAll(this);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public void stop() {
        HandlerList.unregisterAll(this);
        bindings = List.of();
        onStop();
    }

    protected final boolean isBedrock(Player p) {
        return formSender.isBedrockPlayer(p.getUniqueId());
    }

    protected static String plain(Component c) {
        return c == null ? "" : PlainTextComponentSerializer.plainText().serialize(c);
    }

    protected static String strip(String s) {
        return s == null ? "" : ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', s));
    }

    protected static boolean inWorld(TriggerBinding b, String world) {
        List<String> filter = b.options().getStringList("worlds");
        if (filter.isEmpty()) {
            return true;
        }
        for (String f : filter) {
            if (f.equalsIgnoreCase(world)) {
                return true;
            }
        }
        return false;
    }

    protected final boolean fireFirst(Player p, String world, Predicate<TriggerBinding> matches) {
        if (!isBedrock(p)) {
            return false;
        }
        PaperPlayer player = new PaperPlayer(p);
        for (TriggerBinding b : bindings) {
            if (inWorld(b, world) && matches.test(b) && b.fire(player)) {
                return true;
            }
        }
        return false;
    }

    protected final void fireLater(Player p, Predicate<TriggerBinding> matches) {
        if (!isBedrock(p)) {
            return;
        }
        long origin = System.currentTimeMillis();
        List<TriggerBinding> selected = new java.util.ArrayList<>();
        Set<Long> delays = new TreeSet<>();
        for (TriggerBinding b : bindings) {
            if (matches.test(b)) {
                selected.add(b);
                delays.add(b.options().getMillis("delay", 1000));
            }
        }
        for (long delay : delays) {
            scheduler.runLaterSync(delay, () -> {
                if (!p.isOnline()) {
                    return;
                }
                PaperPlayer player = new PaperPlayer(p);
                String world = p.getWorld().getName();
                for (TriggerBinding b : selected) {
                    if (b.options().getMillis("delay", 1000) == delay
                            && inWorld(b, world) && b.fire(player, origin)) {
                        return;
                    }
                }
            });
        }
    }
}
