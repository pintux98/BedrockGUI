package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerBinding;
import it.pintux.life.common.triggers.TriggerOptions;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.Set;


public final class ItemUseTrigger extends PaperListenerTrigger {

    public ItemUseTrigger(Plugin plugin, PlatformScheduler scheduler) {
        super(plugin, scheduler);
    }

    @Override
    public String getTriggerType() {
        return "item_use";
    }

    @Override
    public boolean isValidConfig(TriggerOptions o) {
        if (Material.matchMaterial(o.getString("material", "")) == null) {
            return false;
        }
        if (o.has("custom_model_data")) {
            try {
                Integer.parseInt(o.getString("custom_model_data", "").trim());
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("material", "name", "custom_model_data");
    }

    @Override
    public String getDescription() {
        return "Opens the form when a Bedrock player right-clicks while holding a matching item";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: item_use, material: COMPASS", "type: item_use, material: COMPASS, name: Menu"};
    }

    private static boolean matches(TriggerBinding b, ItemStack item) {
        TriggerOptions o = b.options();
        Material m = Material.matchMaterial(o.getString("material", ""));
        if (m == null || item == null || item.getType() != m) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (o.has("name")) {
            String shown = meta != null && meta.hasDisplayName() ? strip(plain(meta.displayName())) : "";
            if (!shown.equalsIgnoreCase(strip(o.getString("name", "")))) {
                return false;
            }
        }
        if (o.has("custom_model_data")) {
            return meta != null && meta.hasCustomModelData()
                    && meta.getCustomModelData() == o.getInt("custom_model_data", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent e) {
        Action a = e.getAction();
        if (e.getHand() != EquipmentSlot.HAND || e.useItemInHand() == Event.Result.DENY
                || (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK)) {
            return;
        }
        Player p = e.getPlayer();
        if (!isBedrock(p)) {
            return;
        }
        ItemStack item = e.getItem();
        String world = p.getWorld().getName();
        boolean any = false;
        for (TriggerBinding b : bindings()) {
            if (inWorld(b, world) && matches(b, item)) {
                any = true;
                break;
            }
        }
        if (!any) {
            return;
        }
        e.setUseItemInHand(Event.Result.DENY);
        e.setUseInteractedBlock(Event.Result.DENY);
        fireFirst(p, world, b -> matches(b, item));
    }
}
