package it.pintux.life.velocity.triggers;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientEntityAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerInput;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPositionAndRotation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerRotation;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import it.pintux.life.common.triggers.input.InputEdgeTracker;
import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;
import it.pintux.life.common.utils.FormSender;
import it.pintux.life.velocity.utils.VelocityPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class VelocityPacketSource implements PacketListener {

    private final ProxyServer server;
    private final InputHub hub;
    private final FormSender formSender;
    private final InputEdgeTracker tracker = new InputEdgeTracker();
    private final Map<UUID, Float> pitches = new ConcurrentHashMap<>();

    VelocityPacketSource(ProxyServer server, InputHub hub, FormSender formSender) {
        this.server = server;
        this.hub = hub;
        this.formSender = formSender;
    }

    void register(Object plugin) {
        server.getEventManager().register(plugin, DisconnectEvent.class, e -> {
            UUID id = e.getPlayer().getUniqueId();
            tracker.forget(id);
            pitches.remove(id);
        });
        PacketEvents.getAPI().getEventManager().registerListener(this, PacketListenerPriority.MONITOR);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (!hub.hasSubscribers() || event.getUser() == null) {
            return;
        }
        UUID id = event.getUser().getUUID();
        if (id == null || !formSender.isBedrockPlayer(id)) {
            return;
        }
        var type = event.getPacketType();
        if (type == PacketType.Play.Client.PLAYER_INPUT) {
            WrapperPlayClientPlayerInput w = new WrapperPlayClientPlayerInput(event);
            for (InputType t : tracker.update(id, w.isShift(), w.isJump())) {
                post(id, t);
            }
        } else if (type == PacketType.Play.Client.ENTITY_ACTION) {
            WrapperPlayClientEntityAction.Action a = new WrapperPlayClientEntityAction(event).getAction();
            if (a == WrapperPlayClientEntityAction.Action.START_SNEAKING
                    || a == WrapperPlayClientEntityAction.Action.STOP_SNEAKING) {
                for (InputType t : tracker.update(id, a == WrapperPlayClientEntityAction.Action.START_SNEAKING, false)) {
                    post(id, t);
                }
            }
        } else if (type == PacketType.Play.Client.ANIMATION) {
            post(id, InputType.SWING);
        } else if (type == PacketType.Play.Client.PLAYER_ROTATION) {
            pitches.put(id, new WrapperPlayClientPlayerRotation(event).getPitch());
        } else if (type == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {
            pitches.put(id, new WrapperPlayClientPlayerPositionAndRotation(event).getPitch());
        }
    }

    private void post(UUID id, InputType type) {
        Player p = server.getPlayer(id).orElse(null);
        if (p == null) {
            return;
        }
        String context = p.getCurrentServer().map(s -> s.getServerInfo().getName()).orElse(null);
        hub.post(new InputEvent(new VelocityPlayer(p), type, pitches.getOrDefault(id, 0f), context,
                System.currentTimeMillis()));
    }
}
