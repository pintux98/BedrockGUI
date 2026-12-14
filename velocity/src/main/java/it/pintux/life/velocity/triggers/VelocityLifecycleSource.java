package it.pintux.life.velocity.triggers;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;
import it.pintux.life.common.utils.FormSender;
import it.pintux.life.velocity.utils.VelocityPlayer;

import java.util.UUID;
import java.util.function.Consumer;

public final class VelocityLifecycleSource {

    private final InputHub hub;
    private final FormSender formSender;
    private final Consumer<UUID> onQuit;

    public VelocityLifecycleSource(InputHub hub, FormSender formSender, Consumer<UUID> onQuit) {
        this.hub = hub;
        this.formSender = formSender;
        this.onQuit = onQuit;
    }

    private void post(Player p, InputType type, String context) {
        if (type != InputType.QUIT && !formSender.isBedrockPlayer(p.getUniqueId())) {
            return;
        }
        hub.post(new InputEvent(new VelocityPlayer(p), type, 0f, context, System.currentTimeMillis()));
    }

    @Subscribe
    public void onConnect(ServerPostConnectEvent e) {
        if (e.getPreviousServer() != null) {
            return;
        }
        Player p = e.getPlayer();
        post(p, InputType.JOIN, p.getCurrentServer().map(s -> s.getServerInfo().getName()).orElse(null));
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent e) {
        Player p = e.getPlayer();
        post(p, InputType.QUIT, p.getCurrentServer().map(s -> s.getServerInfo().getName()).orElse(null));
        onQuit.accept(p.getUniqueId());
    }
}
