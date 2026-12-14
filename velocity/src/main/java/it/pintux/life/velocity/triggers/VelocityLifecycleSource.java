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

public final class VelocityLifecycleSource {

    private final InputHub hub;
    private final FormSender formSender;

    public VelocityLifecycleSource(InputHub hub, FormSender formSender) {
        this.hub = hub;
        this.formSender = formSender;
    }

    private void post(Player p, InputType type, String context) {
        if (!formSender.isBedrockPlayer(p.getUniqueId())) {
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
    }
}
