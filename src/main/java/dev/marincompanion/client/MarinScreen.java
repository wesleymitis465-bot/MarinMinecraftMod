package dev.marincompanion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A compact in-game control panel for the nearby Marin companion. */
public final class MarinScreen extends Screen {
    public MarinScreen() {
        super(Component.literal("Marin · Companion"));
    }

    @Override
    protected void init() {
        int panelWidth = 230;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - 150) / 2;
        int buttonWidth = 106;
        int right = left + 118;
        int row = top + 38;

        addRenderableWidget(Button.builder(Component.literal("Talk"), b -> run("talk"))
                .bounds(left + 8, row, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Follow / Stay"), b -> run("follow"))
                .bounds(right, row, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Sit / Stand"), b -> run("sit"))
                .bounds(left + 8, row + 25, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Change Outfit"), b -> run("outfit"))
                .bounds(right, row + 25, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Friendship"), b -> run("friendship"))
                .bounds(left + 8, row + 50, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Gift Preferences"), b -> run("gifts"))
                .bounds(right, row + 50, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(left + 8, row + 80, panelWidth - 16, 20).build());
    }

    private void run(String action) {
        if (Minecraft.getInstance().getConnection() != null) {
            Minecraft.getInstance().getConnection().sendCommand("marin " + action);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
