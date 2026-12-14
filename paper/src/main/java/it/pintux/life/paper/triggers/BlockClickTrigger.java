package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerBinding;
import it.pintux.life.common.triggers.TriggerOptions;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;

import java.util.Set;


public final class BlockClickTrigger extends PaperListenerTrigger {

    public BlockClickTrigger(Plugin plugin, PlatformScheduler scheduler) {
        super(plugin, scheduler);
    }

    @Override
    public String getTriggerType() {
        return "block_click";
    }

    @Override
    public boolean isValidConfig(TriggerOptions o) {
        boolean hasMaterial = o.has("material");
        boolean hasLocation = o.has("location");
        if (!hasMaterial && !hasLocation) {
            return false;
        }
        if (hasMaterial && Material.matchMaterial(o.getString("material", "")) == null) {
            return false;
        }
        return !hasLocation || parseLocation(o.getString("location", "")) != null;
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("material", "location");
    }

    @Override
    public String getDescription() {
        return "Opens the form when a Bedrock player right-clicks a matching block";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: block_click, material: LECTERN", "type: block_click, location: world,100,64,-20"};
    }

    private static Object[] parseLocation(String s) {
        String[] parts = s.split(",");
        if (parts.length != 4) {
            return null;
        }
        try {
            return new Object[]{parts[0].trim(), Integer.parseInt(parts[1].trim()),
                    Integer.parseInt(parts[2].trim()), Integer.parseInt(parts[3].trim())};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean matches(TriggerBinding b, Block block) {
        TriggerOptions o = b.options();
        if (o.has("material")) {
            Material m = Material.matchMaterial(o.getString("material", ""));
            if (m == null || block.getType() != m) {
                return false;
            }
        }
        if (o.has("location")) {
            Object[] l = parseLocation(o.getString("location", ""));
            return l != null && ((String) l[0]).equalsIgnoreCase(block.getWorld().getName())
                    && (int) l[1] == block.getX() && (int) l[2] == block.getY() && (int) l[3] == block.getZ();
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        Block block = e.getClickedBlock();
        if (e.getHand() != EquipmentSlot.HAND || e.getAction() != Action.RIGHT_CLICK_BLOCK || block == null) {
            return;
        }
        Player p = e.getPlayer();
        if (!isBedrock(p)) {
            return;
        }
        String world = p.getWorld().getName();
        boolean any = false;
        for (TriggerBinding b : bindings()) {
            if (inWorld(b, world) && matches(b, block)) {
                any = true;
                break;
            }
        }
        if (!any) {
            return;
        }
        e.setCancelled(true);
        fireFirst(p, world, b -> matches(b, block));
    }
}
