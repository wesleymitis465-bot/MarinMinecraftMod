package dev.marincompanion;

import com.mojang.blaze3d.platform.InputConstants;
import dev.marincompanion.client.MarinModelLayers;
import dev.marincompanion.client.MarinRenderer;
import dev.marincompanion.client.MarinScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MarinCompanionClient implements ClientModInitializer {
    public static final String MOD_ID = "marincompanion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "controls")
    );
    private static final KeyMapping OPEN_MENU_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.marincompanion.open_menu",
                    InputConstants.Type.KEYSYM,
                    InputConstants.KEY_M,
                    KEY_CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        MarinModelLayers.register();
        EntityRendererRegistry.register(MarinEntityTypes.MARIN, MarinRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU_KEY.consumeClick()) {
                if (client.player != null && client.level != null) {
                    client.gui.setScreen(new MarinScreen());
                }
            }
        });

        LOGGER.info("Marin's 3D model, renderer, and companion menu key registered.");
    }
}
