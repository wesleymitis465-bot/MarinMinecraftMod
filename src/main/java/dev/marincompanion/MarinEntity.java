package dev.marincompanion;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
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
            showCompanionMenu(player);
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

    private void showCompanionMenu(Player player) {
        player.sendSystemMessage(Component.literal("===== MARIN · COMPANION MENU ====="));
        player.sendSystemMessage(Component.literal("1. Talk — interact with an empty hand"));
        player.sendSystemMessage(Component.literal("2. Follow / Stay — use a clock"));
        player.sendSystemMessage(Component.literal("3. Sit / Stand — use a stick"));
        player.sendSystemMessage(Component.literal("4. Friendship — empty-hand conversation shows your progress"));
        player.sendSystemMessage(Component.literal("5. Give a gift — offer flowers, sweets, fabric, cosmetics, or gems"));
        player.sendSystemMessage(Component.literal("6. Change outfit — use any dye or armor-trim material"));
        player.sendSystemMessage(Component.literal("Current outfit: " + outfit.name().replace('_', ' ')));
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
