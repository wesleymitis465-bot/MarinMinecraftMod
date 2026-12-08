package dev.marincompanion;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class MarinEntity extends PathfinderMob {
    private final MarinCompanionData companionData = new MarinCompanionData();
    private boolean staying;
    private boolean sitting;
    private int followRefresh;

    public MarinEntity(EntityType<? extends MarinEntity> entityType, Level level) { super(entityType, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.30);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide()) return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && held.isEmpty()) {
            staying = !staying;
            sitting = staying;
            this.getNavigation().stop();
            player.displayClientMessage(Component.literal(staying
                    ? "Marin: Okay! I'll stay right here."
                    : "Marin: Got it! I'll follow you."), false);
            return InteractionResult.SUCCESS;
        }
        if (!held.isEmpty()) {
            String itemId = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
            MarinCompanionData.Gift gift = MarinCompanionData.giftFromItemId(itemId);
            MarinCompanionData.InteractionResult result = companionData.giveGift(gift);
            held.shrink(1);
            player.displayClientMessage(Component.literal("Marin: " + result.dialogue()
                    + " (+" + result.friendshipChange() + " relationship)"), false);
            return InteractionResult.SUCCESS;
        }
        MarinCompanionData.InteractionResult result = companionData.talk();
        player.displayClientMessage(Component.literal("Marin: " + result.dialogue()), false);
        player.displayClientMessage(Component.literal("Relationship: " + companionData.getFriendshipStage()
                + " (" + companionData.getFriendship() + "/" + MarinCompanionData.MAX_FRIENDSHIP + ")"), false);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || staying) return;
        Player nearest = this.level().getNearestPlayer(this, 24.0);
        if (nearest != null && this.distanceToSqr(nearest) > 16.0 && ++followRefresh >= 10) {
            this.getNavigation().moveTo(nearest, 1.15);
            followRefresh = 0;
        }
        if (nearest != null && this.distanceToSqr(nearest) > 144.0) {
            this.teleportTo(nearest.getX() + 1.0, nearest.getY(), nearest.getZ() + 1.0);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MarinFriendship", companionData.getFriendship());
        tag.putInt("MarinTalks", companionData.getTalks());
        tag.putBoolean("MarinStaying", staying);
        tag.putBoolean("MarinSitting", sitting);
        tag.putString("MarinMood", companionData.getMood().name());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        companionData.setFriendship(tag.getInt("MarinFriendship"));
        companionData.setTalks(tag.getInt("MarinTalks"));
        staying = tag.getBoolean("MarinStaying");
        sitting = tag.getBoolean("MarinSitting");
        try { companionData.setMood(MarinCompanionData.Mood.valueOf(tag.getString("MarinMood"))); }
        catch (IllegalArgumentException ignored) { companionData.setMood(MarinCompanionData.Mood.CALM); }
    }
}
