package dev.marincompanion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A merchant-style companion screen with separate action categories. */
public final class MarinScreen extends Screen {
    private static final int PANEL_WIDTH = 310;
    private static final int PANEL_HEIGHT = 238;
    private Tab selectedTab = Tab.MAIN;

    private enum Tab { MAIN, OUTFITS, ACTIVITIES, FRIENDSHIP }

    public MarinScreen() {
        super(Component.literal("Marin"));
    }

    @Override
    protected void init() {
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        clearWidgets();
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        int tabY = top + 34;
        int tabW = 72;
        addRenderableWidget(tab("Main", left + 10, tabY, tabW, Tab.MAIN));
        addRenderableWidget(tab("Outfits", left + 86, tabY, tabW, Tab.OUTFITS));
        addRenderableWidget(tab("Activities", left + 162, tabY, tabW, Tab.ACTIVITIES));
        addRenderableWidget(tab("Bond", left + 238, tabY, tabW, Tab.FRIENDSHIP));

        int x1 = left + 16;
        int x2 = left + 160;
        int y = top + 78;
        int bw = 134;
        int bh = 22;
        switch (selectedTab) {
            case MAIN -> {
                addAction("Talk", x1, y, bw, bh, "talk");
                addAction("Follow / Stay", x2, y, bw, bh, "follow");
                addAction("Sit / Stand", x1, y + 30, bw, bh, "sit");
                addAction("Wave", x2, y + 30, bw, bh, "wave");
                addAction("Dance", x1, y + 60, bw, bh, "dance");
                addAction("Current Status", x2, y + 60, bw, bh, "status");
            }
            case OUTFITS -> {
                addAction("School Uniform", x1, y, bw, bh, "outfit school");
                addAction("Summer / Beach", x2, y, bw, bh, "outfit beach");
                addAction("Casual", x1, y + 34, bw, bh, "outfit casual");
                addAction("Cosplay", x2, y + 34, bw, bh, "outfit cosplay");
                addAction("Cycle Outfit", x1, y + 68, bw, bh, "outfit");
            }
            case ACTIVITIES -> {
                addAction("Explore", x1, y, bw, bh, "activity explore");
                addAction("Relax", x2, y, bw, bh, "activity relax");
                addAction("Cosplay Activity", x1, y + 34, bw, bh, "activity cosplay");
                addAction("Build Together", x2, y + 34, bw, bh, "activity build");
                addAction("Photoshoot", x1, y + 68, bw, bh, "activity photoshoot");
            }
            case FRIENDSHIP -> {
                addAction("Friendship Level", x1, y, bw, bh, "friendship");
                addAction("Gift Guide", x2, y, bw, bh, "gifts");
            }
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(left + PANEL_WIDTH - 88, top + PANEL_HEIGHT - 31, 76, 20).build());
    }

    private Button tab(String label, int x, int y, int width, Tab tab) {
        String shown = selectedTab == tab ? "• " + label : label;
        return Button.builder(Component.literal(shown), button -> {
            selectedTab = tab;
            rebuildWidgets();
        }).bounds(x, y, width, 20).build();
    }

    private void addAction(String label, int x, int y, int width, int height, String command) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> run(command))
                .bounds(x, y, width, height).build());
    }

    private void run(String action) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getConnection() != null) {
            minecraft.getConnection().sendCommand("marin " + action);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        // Warm merchant-menu frame with a darker inset and gold trim.
        graphics.fill(left - 2, top - 2, left + PANEL_WIDTH + 2, top + PANEL_HEIGHT + 2, 0xFF392B35);
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFFE2D3B7);
        graphics.fill(left + 3, top + 3, left + PANEL_WIDTH - 3, top + PANEL_HEIGHT - 3, 0xFF4A3B45);
        graphics.fill(left + 5, top + 5, left + PANEL_WIDTH - 5, top + 29, 0xFF755263);
        graphics.drawCenteredString(font, Component.literal("MARIN  •  COMPANION"), width / 2, top + 12, 0xFFFFE8C7);
        graphics.drawCenteredString(font, Component.literal("Choose what you'd like to do"), width / 2, top + 62, 0xFFFFE8C7);
        String hint = switch (selectedTab) {
            case MAIN -> "Spend time together";
            case OUTFITS -> "Choose her look";
            case ACTIVITIES -> "Pick an activity";
            case FRIENDSHIP -> "Get to know Marin";
        };
        graphics.drawCenteredString(font, Component.literal(hint), width / 2, top + PANEL_HEIGHT - 48, 0xFFE8D8C8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
