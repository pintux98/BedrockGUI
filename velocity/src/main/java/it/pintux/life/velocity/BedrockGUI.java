package it.pintux.life.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import it.pintux.life.common.api.BedrockGUIApi;
import it.pintux.life.common.form.FormMenuUtil;
import it.pintux.life.common.triggers.TriggerRegistry;
import it.pintux.life.common.triggers.builtin.SharedTriggers;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.utils.AssetServer;
import it.pintux.life.common.utils.FormSender;
import it.pintux.life.common.utils.MessageConfig;
import it.pintux.life.common.utils.MessageData;
import it.pintux.life.velocity.platform.*;
import it.pintux.life.velocity.triggers.PacketSourceLoader;
import it.pintux.life.velocity.triggers.ServerSwitchTrigger;
import it.pintux.life.velocity.triggers.VelocityLifecycleSource;
import it.pintux.life.velocity.utils.VelocityConfig;
import it.pintux.life.velocity.utils.VelocityMessageConfig;
import org.slf4j.Logger;

import java.io.File;
import java.nio.file.Path;

public class BedrockGUI {

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;
    private final Metrics.Factory metricsFactory;

    private FormMenuUtil formMenuUtil;
    private MessageData messageData;
    private BedrockGUIApi api;
    private VelocityConfig config;
    private AssetServer assetServer;
    private final java.util.Set<String> formCommands = new java.util.HashSet<>();

    @Inject
    public BedrockGUI(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory, Metrics.Factory metricsFactory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
        this.metricsFactory = metricsFactory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        logger.info("Enabling BedrockGUI for Velocity...");

        if (!dataDirectory.toFile().exists()) {
            dataDirectory.toFile().mkdirs();
        }

        if (!new File(dataDirectory.toFile(), "config.yml").exists()) {
            int extracted = it.pintux.life.common.utils.DefaultFormsExtractor.extract(dataDirectory.toFile(), logger::warn);
            logger.info("First run: extracted {} default form file(s) to forms/", extracted);
        }

        migrateConfigurations();

        InputHub hub = new InputHub("servers");
        server.getEventManager().register(this, new VelocityLifecycleSource(hub, new FormSender(), id -> { if (formMenuUtil != null) formMenuUtil.forgetTriggerState(id); }));
        boolean inputs = false;
        if (server.getPluginManager().isLoaded("packetevents")) {
            inputs = PacketSourceLoader.tryRegister(server, this, hub, logger);
        }
        if (!inputs) {
            logger.info("Input triggers (double_sneak, sneak_hold, sneak_look, sneak_jump, sneak_swing) need PacketEvents and are disabled");
        }
        VelocityScheduler triggerScheduler = new VelocityScheduler(server, this);
        SharedTriggers.register(TriggerRegistry.getInstance(), hub, triggerScheduler, inputs);
        TriggerRegistry.getInstance().registerHandler(new ServerSwitchTrigger(server, this, new FormSender(), triggerScheduler));

        reloadData();

        metricsFactory.make(this, 23364);

        server.getCommandManager().register("bedrockgui", new BedrockCommand(this), "bgui");

        logger.info("BedrockGUI for Velocity enabled successfully!");
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        logger.info("Disabling BedrockGUI for Velocity...");

        if (api != null) {
            try {
                api.shutdown();
                logger.info("BedrockGUI shutdown completed successfully");
            } catch (Exception e) {
                logger.error("Error during BedrockGUI shutdown: " + e.getMessage(), e);
            }
        }

        if (assetServer != null) {
            assetServer.shutdown();
            assetServer = null;
        }

        logger.info("BedrockGUI for Velocity disabled");
    }

    private void migrateConfigurations() {
        it.pintux.life.common.config.ConfigMigrator
                .ofClasspath(dataDirectory.toFile(), "config.yml", getClass().getClassLoader(),
                        logger::info, logger::warn)
                .preserve("forms")
                .migrate();
        it.pintux.life.common.config.ConfigMigrator
                .ofClasspath(dataDirectory.toFile(), "messages.yml", getClass().getClassLoader(),
                        logger::info, logger::warn)
                .migrate();
    }

    public void reloadData() {
        File dataFolder = dataDirectory.toFile();
        config = new VelocityConfig(dataFolder);

        MessageConfig configHandler = new VelocityMessageConfig(dataFolder, "messages.yml");
        messageData = new MessageData(configHandler);

        if (api != null) {
            logger.info("Reloading BedrockGUI with fresh instances to avoid stale cache...");
            try {
                api.shutdown();
            } catch (Exception ex) {
                logger.warn("Error shutting down API during reload: " + ex.getMessage());
            }
        }

        it.pintux.life.velocity.platform.VelocityCommandExecutor commandExecutor = new it.pintux.life.velocity.platform.VelocityCommandExecutor(getServer());
        FormSender formSender = new FormSender();
        VelocityTitleManager titleManager = new VelocityTitleManager();
        VelocityPluginManager pluginManager = new VelocityPluginManager(server);
        VelocityPlayerManager playerManager = new VelocityPlayerManager(server);
        if (assetServer != null) {
            assetServer.shutdown();
        }
        assetServer = AssetServer.fromConfig(config, server.getBoundAddress().getHostString(), 8192, dataFolder);
        if (assetServer != null) {
            assetServer.start();
        }

        api = new BedrockGUIApi(config, messageData, commandExecutor, new VelocitySoundManager(), null,
                formSender, titleManager, pluginManager, playerManager, new it.pintux.life.velocity.platform.VelocityScheduler(getServer(), this), null);

        it.pintux.life.velocity.placeholders.CorePlaceholders.register(api.getPlaceholderRegistry(), getServer());

        formMenuUtil = api.getFormMenuUtil();
        formMenuUtil.setAssetServer(assetServer);
        logger.info("Using FormMenuUtil from BedrockGUIApi");

        logger.info("BedrockGUI for Velocity loaded and enabled");

        formCommands.forEach(server.getCommandManager()::unregister);
        formCommands.clear();
        formMenuUtil.getFormMenus().forEach((key, formMenu) -> {
            String formCmd = formMenu.getFormCommand();
            if (formCmd != null && !formCmd.isEmpty()) {
                String base = formCmd.trim().split("\\s+")[0].toLowerCase();
                server.getCommandManager().register(base, new FormCommand(this, key, formMenu.getPermission()));
                formCommands.add(base);
            }
        });
    }

    public ProxyServer getServer() {
        return server;
    }

    public Logger getLogger() {
        return logger;
    }

    public Path getDataDirectory() {
        return dataDirectory;
    }

    public FormMenuUtil getFormMenuUtil() {
        return formMenuUtil;
    }

    public MessageData getMessageData() {
        return messageData;
    }

    public BedrockGUIApi getApi() {
        return api;
    }
}
