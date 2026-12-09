package dev.marincompanion;

import dev.marincompanion.client.MarinModelLayers;
import dev.marincompanion.client.MarinRenderer;
import dev.marincompanion.client.MarinScreen;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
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
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide() || entity.getType() != MarinEntityTypes.MARIN) {
                return InteractionResult.PASS;
            }
            if (player.getItemInHand(hand).is(Items.BOOK)
                    || player.getItemInHand(hand).is(Items.WRITTEN_BOOK)) {
                Minecraft.getInstance().setScreen(new MarinScreen());
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
        LOGGER.info("Marin's 3D model and renderer registered.");
    }
}
