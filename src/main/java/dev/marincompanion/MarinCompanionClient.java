package dev.marincompanion;

import com.mojang.blaze3d.platform.InputConstants;
import dev.marincompanion.client.MarinModelLayers;
import dev.marincompanion.client.MarinRenderer;
import dev.marincompanion.client.MarinScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MarinCompanionClient implements ClientModInitializer {
    public static final String MOD_ID = "marincompanion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "controls")
    );
    private static final KeyMapping OPEN_MENU_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.marincompanion.open_menu", InputConstants.Type.KEYSYM,
                    InputConstants.KEY_M, KEY_CATEGORY)
    );

    @Override
    public void onInitializeClient() {
        MarinModelLayers.register();
        EntityRendererRegistry.register(MarinEntityTypes.MARIN, MarinRenderer::new);

        // Empty-hand right-click (or book click) opens the real client screen.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() && entity instanceof MarinEntity) {
                String itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM
                        .getKey(player.getItemInHand(hand).getItem()).toString();
                if (player.getItemInHand(hand).isEmpty()
                        || itemId.endsWith(":book") || itemId.endsWith(":written_book")) {
                    Minecraft.getInstance().gui.setScreen(new MarinScreen());
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU_KEY.consumeClick()) {
                if (client.player != null && client.level != null) {
                    client.gui.setScreen(new MarinScreen());
                }
            }
        });
        LOGGER.info("Marin's merchant-style companion menu registered.");
    }
}
