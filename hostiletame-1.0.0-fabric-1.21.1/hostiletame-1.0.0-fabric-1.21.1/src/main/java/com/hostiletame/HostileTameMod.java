package com.hostiletame;

import com.hostiletame.command.HostileTameCommand;
import com.hostiletame.config.HostileTameConfig;
import com.hostiletame.event.TameInteractionHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HostileTameMod implements ModInitializer {
    public static final String MOD_ID = "hostiletame";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        HostileTameConfig.load();
        UseEntityCallback.EVENT.register(TameInteractionHandler::onUseEntity);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> HostileTameCommand.register(dispatcher));
        LOGGER.info("HostileTame initialized with {} tameable hostile mob rules.", HostileTameConfig.get().mobs.size());
    }
}
