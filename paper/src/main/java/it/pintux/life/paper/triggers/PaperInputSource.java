package it.pintux.life.paper.triggers;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;
import it.pintux.life.common.utils.FormSender;
import it.pintux.life.paper.utils.PaperPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public final class PaperInputSource implements Listener {

    private final InputHub hub;
    private final FormSender formSender;

    public PaperInputSource(InputHub hub, FormSender formSender) {
        this.hub = hub;
        this.formSender = formSender;
    }

    private void post(Player p, InputType type) {
        if (!hub.hasSubscribers() || !formSender.isBedrockPlayer(p.getUniqueId())) {
            return;
        }
        hub.post(new InputEvent(new PaperPlayer(p), type, p.getLocation().getPitch(),
                p.getWorld().getName(), System.currentTimeMillis()));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent e) {
        post(e.getPlayer(), InputType.JOIN);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent e) {
        post(e.getPlayer(), InputType.QUIT);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSneak(PlayerToggleSneakEvent e) {
        post(e.getPlayer(), e.isSneaking() ? InputType.SNEAK_START : InputType.SNEAK_STOP);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJump(PlayerJumpEvent e) {
        post(e.getPlayer(), InputType.JUMP);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSwing(PlayerAnimationEvent e) {
        if (e.getAnimationType() == PlayerAnimationType.ARM_SWING) {
            post(e.getPlayer(), InputType.SWING);
        }
    }
}
