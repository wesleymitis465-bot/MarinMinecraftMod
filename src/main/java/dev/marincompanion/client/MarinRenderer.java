package dev.marincompanion.client;

import dev.marincompanion.MarinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public final class MarinRenderer extends MobRenderer<MarinEntity, MarinRenderState, MarinModel> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("marincompanion", "textures/entity/marin.png");

    public MarinRenderer(EntityRendererProvider.Context context) {
        super(context, new MarinModel(context.bakeLayer(MarinModelLayers.MARIN)), 0.35F);
    }

    @Override
    public void extractRenderState(MarinEntity entity, MarinRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.outfit = entity.getOutfit();
        state.sitting = entity.isMarinSitting();
    }

    @Override
    public MarinRenderState createRenderState() {
        return new MarinRenderState();
    }

    @Override
    public Identifier getTextureLocation(MarinRenderState state) {
        return TEXTURE;
    }
}
