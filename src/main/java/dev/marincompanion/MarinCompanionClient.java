package dev.marincompanion;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MarinCompanionClient implements ClientModInitializer {
    public static final String MOD_ID = "marincompanion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(
                MarinEntityTypes.MARIN,
                context -> new EntityRenderer<MarinEntity, EntityRenderState>(context) {
                    @Override
                    public EntityRenderState createRenderState() {
                        return new EntityRenderState();
                    }
                }
        );

        LOGGER.info("Marin Companion client renderer registered.");
    }
}
