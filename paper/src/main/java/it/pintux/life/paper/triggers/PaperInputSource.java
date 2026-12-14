package it.pintux.life.paper.triggers;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;
import it.pintux.life.common.utils.FormSender;
import java.util.UUID;
import java.util.function.Consumer;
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
    private final Consumer<UUID> onQuit;

    public PaperInputSource(InputHub hub, FormSender formSender, Consumer<UUID> onQuit) {
        this.hub = hub;
        this.formSender = formSender;
        this.onQuit = onQuit;
    }

    private void post(Player p, InputType type) {
        if (!hub.hasSubscribers()) {
            return;
        }
        if (type != InputType.QUIT && !formSender.isBedrockPlayer(p.getUniqueId())) {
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
        onQuit.accept(e.getPlayer().getUniqueId());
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
