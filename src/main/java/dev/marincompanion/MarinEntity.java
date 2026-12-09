package dev.marincompanion;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class MarinEntity extends PathfinderMob {
    private final MarinCompanionData companionData = new MarinCompanionData();
    private boolean staying;
    private boolean sitting;
    private int followRefresh;
    private MarinAppearance.Outfit outfit = MarinAppearance.DEFAULT_OUTFIT;

    public MarinEntity(EntityType<? extends MarinEntity> entityType, Level level) {
        super(entityType, level);
    }

    public MarinAppearance.Outfit getOutfit() {
        return outfit;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new AvoidEntityGoal<>(this, Monster.class, 8.0F, 1.25, 1.35));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.9) {
            @Override
            public boolean canUse() {
                return !staying && !sitting
                        && MarinEntity.this.level().getNearestPlayer(MarinEntity.this, 12.0) == null
                        && super.canUse();
            }
        });
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide()) return InteractionResult.SUCCESS;

        ItemStack held = player.getItemInHand(hand);
        String itemId = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();

        // Clock: follow/stay. Stick: sit/stand. Book: show the companion controls.
        if (itemId.endsWith(":clock")) {
            staying = !staying;
            sitting = false;
            this.getNavigation().stop();
            player.sendSystemMessage(Component.literal(staying
                    ? "Marin: I'll wait here until you ask me to follow."
                    : "Marin: Okay! I'll come with you."));
            return InteractionResult.SUCCESS;
        }
        if (itemId.endsWith(":stick")) {
            sitting = !sitting;
            staying = sitting;
            this.getNavigation().stop();
            player.sendSystemMessage(Component.literal(sitting
                    ? "Marin: This spot looks nice. I'll sit for a bit."
                    : "Marin: Ready! Let's go."));
            return InteractionResult.SUCCESS;
        }
        if (itemId.endsWith(":book") || itemId.endsWith(":written_book")) {
            openCompanionMenu(player);
            return InteractionResult.SUCCESS;
        }

        // Dye is used as an outfit selector; each use cycles the available looks.
        if (itemId.contains("dye") || itemId.contains("armor_trim")) {
            MarinAppearance.Outfit[] outfits = MarinAppearance.Outfit.values();
            outfit = outfits[(outfit.ordinal() + 1) % outfits.length];
            if (!player.getAbilities().instabuild) held.shrink(1);
            player.sendSystemMessage(Component.literal("Marin: Outfit selection changed to "
                    + outfit.name().replace('_', ' ').toLowerCase() + "."));
            return InteractionResult.SUCCESS;
        }

        if (!held.isEmpty()) {
            MarinCompanionData.Gift gift = MarinCompanionData.giftFromItemId(itemId);
            MarinCompanionData.InteractionResult result = companionData.giveGift(gift);
            if (!player.getAbilities().instabuild) held.shrink(1);
            player.sendSystemMessage(Component.literal("Marin: " + result.dialogue()
                    + " (" + (result.friendshipChange() >= 0 ? "+" : "")
                    + result.friendshipChange() + " friendship)"));
            return InteractionResult.SUCCESS;
        }

        MarinCompanionData.InteractionResult result = companionData.talk();
        player.sendSystemMessage(Component.literal("Marin: " + result.dialogue()));
        player.sendSystemMessage(Component.literal("Friendship: " + companionData.getFriendshipStage()
                + " (" + companionData.getFriendship() + "/" + MarinCompanionData.MAX_FRIENDSHIP + ")"));
        player.sendSystemMessage(Component.literal("Companion controls: hold a clock to toggle follow/stay, "
                + "a stick to sit/stand, a book for help, or dye to change outfits."));
        return InteractionResult.SUCCESS;
    }

    public void openCompanionMenu(Player player) {
        player.sendSystemMessage(Component.literal("━━━━━━━━ MARIN · COMPANION MENU ━━━━━━━━")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        player.sendSystemMessage(Component.literal("Choose an action:"));
        player.sendSystemMessage(menuButton("Talk", "/marin talk", ChatFormatting.GREEN)
                .append(Component.literal("   "))
                .append(menuButton(staying ? "Follow me" : "Stay here", "/marin follow", ChatFormatting.AQUA)));
        player.sendSystemMessage(menuButton(sitting ? "Stand up" : "Sit down", "/marin sit", ChatFormatting.YELLOW)
                .append(Component.literal("   "))
                .append(menuButton("Change outfit", "/marin outfit", ChatFormatting.LIGHT_PURPLE)));
        player.sendSystemMessage(menuButton("Friendship", "/marin friendship", ChatFormatting.GOLD)
                .append(Component.literal("   "))
                .append(menuButton("Gift preferences", "/marin gifts", ChatFormatting.BLUE)));
        player.sendSystemMessage(Component.literal("Current outfit: "
                + outfit.name().replace('_', ' ').toLowerCase().replace('_', ' '))
                .withStyle(ChatFormatting.GRAY));
        player.sendSystemMessage(Component.literal("Tip: click any green/colored option above.")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    private MutableComponent menuButton(String label, String command, ChatFormatting color) {
        return Component.literal("[ " + label + " ]").withStyle(style ->
                style.withColor(color).withBold(true).withClickEvent(new ClickEvent.RunCommand(command)));
    }

    public void runMenuAction(Player player, String action) {
        switch (action) {
            case "talk" -> {
                MarinCompanionData.InteractionResult result = companionData.talk();
                player.sendSystemMessage(Component.literal("Marin: " + result.dialogue()));
            }
            case "follow" -> {
                staying = !staying;
                sitting = false;
                this.getNavigation().stop();
                player.sendSystemMessage(Component.literal(staying
                        ? "Marin: I'll wait here until you ask me to follow."
                        : "Marin: Okay! I'll come with you."));
            }
            case "sit" -> {
                sitting = !sitting;
                staying = sitting;
                this.getNavigation().stop();
                player.sendSystemMessage(Component.literal(sitting
                        ? "Marin: This spot looks nice. I'll sit for a bit."
                        : "Marin: Ready! Let's go."));
            }
            case "outfit" -> {
                MarinAppearance.Outfit[] outfits = MarinAppearance.Outfit.values();
                outfit = outfits[(outfit.ordinal() + 1) % outfits.length];
                player.sendSystemMessage(Component.literal("Marin's outfit is now "
                        + outfit.name().replace('_', ' ').toLowerCase() + "."));
            }
            case "friendship" -> player.sendSystemMessage(Component.literal("Friendship: "
                    + companionData.getFriendshipStage() + " ("
                    + companionData.getFriendship() + "/" + MarinCompanionData.MAX_FRIENDSHIP + ")"));
            case "gifts" -> {
                player.sendSystemMessage(Component.literal("Marin's favorite gifts: cosmetics, fabric, "
                        + "amethyst, sweets, flowers, books, and music."));
                player.sendSystemMessage(Component.literal("Try offering one directly to her."));
            }
            default -> player.sendSystemMessage(Component.literal("Unknown Marin menu action."));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        if (staying || sitting) {
            this.getNavigation().stop();
            return;
        }

        Player nearest = this.level().getNearestPlayer(this, 32.0);
        if (nearest != null && this.distanceToSqr(nearest) > 16.0 && ++followRefresh >= 8) {
            this.getNavigation().moveTo(nearest, 1.2);
            followRefresh = 0;
        }
        if (nearest != null && this.distanceToSqr(nearest) > 400.0) {
            this.teleportTo(nearest.getX() + 1.0, nearest.getY(), nearest.getZ() + 1.0);
            this.getNavigation().stop();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("MarinFriendship", companionData.getFriendship());
        output.putInt("MarinTalks", companionData.getTalks());
        output.putInt("MarinStaying", staying ? 1 : 0);
        output.putInt("MarinSitting", sitting ? 1 : 0);
        output.putInt("MarinOutfit", outfit.ordinal());
        output.putString("MarinMood", companionData.getMood().name());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        companionData.setFriendship(input.getInt("MarinFriendship").orElse(0));
        companionData.setTalks(input.getInt("MarinTalks").orElse(0));
        staying = input.getInt("MarinStaying").orElse(0) != 0;
        sitting = input.getInt("MarinSitting").orElse(0) != 0;
        int savedOutfit = input.getInt("MarinOutfit").orElse(0);
        MarinAppearance.Outfit[] outfits = MarinAppearance.Outfit.values();
        outfit = outfits[Math.max(0, Math.min(outfits.length - 1, savedOutfit))];
        String savedMood = input.getString("MarinMood").orElse("CALM");
        try {
            companionData.setMood(MarinCompanionData.Mood.valueOf(savedMood));
        } catch (IllegalArgumentException ignored) {
            companionData.setMood(MarinCompanionData.Mood.CALM);
        }
    }
}
