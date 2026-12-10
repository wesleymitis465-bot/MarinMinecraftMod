package dev.marincompanion;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MarinCompanion implements ModInitializer {
    public static final String MOD_ID = "marincompanion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        MarinEntityTypes.initialize();
        MarinItems.initialize();
        MarinCommands.register();
        LOGGER.info("Marin Companion registered. Use /summon marincompanion:marin.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
