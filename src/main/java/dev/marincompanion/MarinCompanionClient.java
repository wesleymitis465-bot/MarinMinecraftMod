package dev.marincompanion;

import dev.marincompanion.client.MarinModelLayers;
import dev.marincompanion.client.MarinRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MarinCompanionClient implements ClientModInitializer {
    public static final String MOD_ID = "marincompanion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        MarinModelLayers.register();
        EntityRendererRegistry.register(MarinEntityTypes.MARIN, MarinRenderer::new);
        LOGGER.info("Marin's 3D model and renderer registered.");
    }
}
