package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerBinding;
import it.pintux.life.common.triggers.TriggerOptions;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


public final class AreaEnterTrigger extends PaperListenerTrigger {

    private record Box(String world, int x1, int y1, int z1, int x2, int y2, int z2) {
        boolean contains(Location l) {
            return l.getWorld() != null && l.getWorld().getName().equalsIgnoreCase(world)
                    && l.getBlockX() >= x1 && l.getBlockX() <= x2
                    && l.getBlockY() >= y1 && l.getBlockY() <= y2
                    && l.getBlockZ() >= z1 && l.getBlockZ() <= z2;
        }
    }

    private final Map<UUID, Map<TriggerBinding, Boolean>> inside = new ConcurrentHashMap<>();
    private volatile Map<TriggerBinding, Box> boxes = Map.of();

    public AreaEnterTrigger(Plugin plugin, PlatformScheduler scheduler) {
        super(plugin, scheduler);
    }

    @Override
    public String getTriggerType() {
        return "area_enter";
    }

    private static Box parse(TriggerOptions o) {
        String world = o.getString("world", "").trim();
        int[] a = point(o.getString("from", ""));
        int[] b = point(o.getString("to", ""));
        if (world.isEmpty() || a == null || b == null) {
            return null;
        }
        return new Box(world, Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2]),
                Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2]));
    }

    private static int[] point(String s) {
        String[] parts = s.split(",");
        if (parts.length != 3) {
            return null;
        }
        try {
            return new int[]{Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()),
                    Integer.parseInt(parts[2].trim())};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public boolean isValidConfig(TriggerOptions o) {
        return parse(o) != null;
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("world", "from", "to");
    }

    @Override
    public String getDescription() {
        return "Opens the form when a Bedrock player walks into a box";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: area_enter, world: world, from: 0,60,0, to: 10,70,10"};
    }

    @Override
    public void start(List<TriggerBinding> bindings) {
        Map<TriggerBinding, Box> parsed = new java.util.LinkedHashMap<>();
        for (TriggerBinding b : bindings) {
            Box box = parse(b.options());
            if (box != null) {
                parsed.put(b, box);
            }
        }
        boxes = parsed;
        super.start(bindings);
    }

    @Override
    protected void onStop() {
        boxes = Map.of();
        inside.clear();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent e) {
        inside.remove(e.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        Location from = e.getFrom();
        Location to = e.getTo();
        if (to == null || (from.getBlockX() == to.getBlockX() && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ() && from.getWorld() == to.getWorld())) {
            return;
        }
        Player p = e.getPlayer();
        if (!isBedrock(p)) {
            return;
        }
        Map<TriggerBinding, Boolean> flags = inside.computeIfAbsent(p.getUniqueId(), k -> new ConcurrentHashMap<>());
        Set<TriggerBinding> entered = new java.util.HashSet<>();
        for (Map.Entry<TriggerBinding, Box> en : boxes.entrySet()) {
            boolean now = en.getValue().contains(to);
            Boolean was = flags.put(en.getKey(), now);
            if (was != null && !was && now) {
                entered.add(en.getKey());
            }
        }
        if (!entered.isEmpty()) {
            fireFirst(p, to.getWorld().getName(), entered::contains);
        }
    }
}
