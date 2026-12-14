package it.pintux.life.velocity.triggers;

import com.velocitypowered.api.proxy.ProxyServer;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.utils.FormSender;
import org.slf4j.Logger;

public final class PacketSourceLoader {

    private PacketSourceLoader() {
    }

    public static boolean tryRegister(ProxyServer server, InputHub hub, Logger logger) {
        try {
            new VelocityPacketSource(server, hub, new FormSender()).register();
            return true;
        } catch (Throwable t) {
            logger.warn("PacketEvents input source failed to register: {}", String.valueOf(t));
            return false;
        }
    }
}
