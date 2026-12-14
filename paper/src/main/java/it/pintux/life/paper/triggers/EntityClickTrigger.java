package it.pintux.life.paper.triggers;

import it.pintux.life.common.platform.PlatformScheduler;
import it.pintux.life.common.triggers.TriggerBinding;
import it.pintux.life.common.triggers.TriggerOptions;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;

import java.util.Set;


public final class EntityClickTrigger extends PaperListenerTrigger {

    public EntityClickTrigger(Plugin plugin, PlatformScheduler scheduler) {
        super(plugin, scheduler);
    }

    @Override
    public String getTriggerType() {
        return "entity_click";
    }

    private static EntityType type(String s) {
        try {
            return EntityType.valueOf(s.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public boolean isValidConfig(TriggerOptions o) {
        if (!o.has("entity_type") && !o.has("name")) {
            return false;
        }
        return !o.has("entity_type") || type(o.getString("entity_type", "")) != null;
    }

    @Override
    protected Set<String> extraOptionKeys() {
        return Set.of("entity_type", "name");
    }

    @Override
    public String getDescription() {
        return "Opens the form when a Bedrock player right-clicks a matching entity";
    }

    @Override
    public String[] getUsageExamples() {
        return new String[]{"type: entity_click, entity_type: VILLAGER", "type: entity_click, name: Shopkeeper"};
    }

    private static boolean matches(TriggerBinding b, Entity entity) {
        TriggerOptions o = b.options();
        if (o.has("entity_type") && entity.getType() != type(o.getString("entity_type", ""))) {
            return false;
        }
        return !o.has("name")
                || strip(plain(entity.customName())).equalsIgnoreCase(strip(o.getString("name", "")));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player p = e.getPlayer();
        if (!isBedrock(p)) {
            return;
        }
        Entity entity = e.getRightClicked();
        String world = p.getWorld().getName();
        boolean any = false;
        for (TriggerBinding b : bindings()) {
            if (inWorld(b, world) && matches(b, entity)) {
                any = true;
                break;
            }
        }
        if (!any) {
            return;
        }
        e.setCancelled(true);
        fireFirst(p, world, b -> matches(b, entity));
    }
}
