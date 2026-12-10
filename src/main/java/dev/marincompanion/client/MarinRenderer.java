package dev.marincompanion.client;

import dev.marincompanion.MarinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public final class MarinRenderer extends MobRenderer<MarinEntity, MarinRenderState, MarinModel> {
    public MarinRenderer(EntityRendererProvider.Context context) {
        super(context, new MarinModel(context.bakeLayer(MarinModelLayers.MARIN)), 0.35F);
    }

    @Override
    public void extractRenderState(MarinEntity entity, MarinRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.outfit = entity.getOutfit();
        state.sitting = entity.isMarinSitting();
        state.waving = entity.isWaving();
        state.dancing = entity.isDancing();
    }

    @Override
    public MarinRenderState createRenderState() {
        return new MarinRenderState();
    }

    @Override
    public Identifier getTextureLocation(MarinRenderState state) {
        String texture = switch (state.outfit) {
            case SCHOOL_UNIFORM -> "marin_school.png";
            case CASUAL -> "marin_casual.png";
            case SUMMER -> "marin_summer.png";
            case COSPLAY -> "marin_cosplay.png";
        };
        return Identifier.fromNamespaceAndPath("marincompanion", "textures/entity/" + texture);
    }
}
