package dev.marincompanion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Companion control panel. Buttons issue the same nearby-companion commands
 * as the clickable chat menu, so the server remains authoritative.
 */
public final class MarinScreen extends Screen {
    private static final int PANEL_WIDTH = 250;
    private static final int BUTTON_WIDTH = 112;
    private static final int BUTTON_HEIGHT = 20;
    private static final int ROW_GAP = 24;

    public MarinScreen() {
        super(Component.literal("Marin - Companion"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int panelHeight = 350;
        int top = Math.max(8, (this.height - panelHeight) / 2);
        int right = left + 126;
        int x1 = left + 8;
        int x2 = right;
        int y = top + 38;

        addRenderableWidget(button("Talk", x1, y, BUTTON_WIDTH, () -> run("talk")));
        addRenderableWidget(button("Follow / Stay", x2, y, BUTTON_WIDTH, () -> run("follow")));
        y += ROW_GAP;
        addRenderableWidget(button("Sit / Stand", x1, y, BUTTON_WIDTH, () -> run("sit")));
        addRenderableWidget(button("Cycle Outfit", x2, y, BUTTON_WIDTH, () -> run("outfit")));
        y += ROW_GAP;
        addRenderableWidget(button("Friendship", x1, y, BUTTON_WIDTH, () -> run("friendship")));
        addRenderableWidget(button("Gift Guide", x2, y, BUTTON_WIDTH, () -> run("gifts")));
        y += ROW_GAP + 5;
        addRenderableWidget(button("School", x1, y, BUTTON_WIDTH, () -> run("outfit school")));
        addRenderableWidget(button("Casual", x2, y, BUTTON_WIDTH, () -> run("outfit casual")));
        y += ROW_GAP;
        addRenderableWidget(button("Summer", x1, y, BUTTON_WIDTH, () -> run("outfit summer")));
        addRenderableWidget(button("Cosplay Outfit", x2, y, BUTTON_WIDTH, () -> run("outfit cosplay")));
        y += ROW_GAP + 5;
        addRenderableWidget(button("Explore", x1, y, BUTTON_WIDTH, () -> run("activity explore")));
        addRenderableWidget(button("Relax", x2, y, BUTTON_WIDTH, () -> run("activity relax")));
        y += ROW_GAP;
        addRenderableWidget(button("Cosplay Activity", x1, y, BUTTON_WIDTH, () -> run("activity cosplay")));
        addRenderableWidget(button("Wave", x2, y, BUTTON_WIDTH, () -> run("wave")));
        y += ROW_GAP;
        addRenderableWidget(button("Dance", x1, y, BUTTON_WIDTH, () -> run("dance")));
        y += ROW_GAP;
        addRenderableWidget(button("Build Together", x1, y, BUTTON_WIDTH, () -> run("activity build")));
        addRenderableWidget(button("Photoshoot", x2, y, BUTTON_WIDTH, () -> run("activity photoshoot")));
        y += ROW_GAP;
        addRenderableWidget(button("Status", x1, y, BUTTON_WIDTH, () -> run("status")));
        addRenderableWidget(button("Close", x2, y, BUTTON_WIDTH, () -> onClose()));
    }

    private Button button(String label, int x, int y, int width, Runnable action) {
        return Button.builder(Component.literal(label), ignored -> action.run())
                .bounds(x, y, width, BUTTON_HEIGHT)
                .build();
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
