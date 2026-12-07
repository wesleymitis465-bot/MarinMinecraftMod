package dev.marincompanion.client;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public final class MarinModelLayers {
    public static final ModelLayerLocation MARIN = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("marincompanion", "marin"), "main");

    private MarinModelLayers() {
    }

    public static void register() {
        ModelLayerRegistry.registerModelLayer(MARIN, MarinModel::createLayer);
    }
}
