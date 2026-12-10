package dev.marincompanion.client;

import dev.marincompanion.MarinAppearance;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class MarinRenderState extends LivingEntityRenderState {
    public MarinAppearance.Outfit outfit = MarinAppearance.DEFAULT_OUTFIT;
    public boolean sitting;
    public boolean waving;
    public boolean dancing;
}
