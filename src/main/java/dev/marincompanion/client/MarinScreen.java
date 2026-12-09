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
        int top = Math.max(12, (this.height - 224) / 2);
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
        addRenderableWidget(button("Status", x2, y, BUTTON_WIDTH, () -> run("status")));
        y += ROW_GAP + 5;
        addRenderableWidget(button("Close", left + 8, y, PANEL_WIDTH - 16, () -> onClose()));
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
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = Math.max(12, (this.height - 224) / 2);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 256, 0xE8201828);
        graphics.fill(left + 1, top + 1, left + PANEL_WIDTH - 1, top + 2, 0xFFFFA6D7);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, top + 12, 0xFFFFC8E8);
        graphics.drawCenteredString(this.font, "Choose an action for the nearby Marin", this.width / 2,
                top + 25, 0xFFE8DCE8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
