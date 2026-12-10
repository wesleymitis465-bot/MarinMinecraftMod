package dev.marincompanion;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
    private static final EntityDataAccessor<Boolean> DATA_STAYING =
            SynchedEntityData.defineId(MarinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SITTING =
            SynchedEntityData.defineId(MarinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_OUTFIT =
            SynchedEntityData.defineId(MarinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_WAVING =
            SynchedEntityData.defineId(MarinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_DANCING =
            SynchedEntityData.defineId(MarinEntity.class, EntityDataSerializers.BOOLEAN);

    private int followRefresh;
    private int waveTicks;
    private int danceTicks;
    private String followTargetId = "";

    public MarinEntity(EntityType<? extends MarinEntity> entityType, Level level) {
        super(entityType, level);
    }

    public MarinAppearance.Outfit getOutfit() {
        MarinAppearance.Outfit[] outfits = MarinAppearance.Outfit.values();
        int index = this.entityData.get(DATA_OUTFIT);
        return outfits[Math.max(0, Math.min(outfits.length - 1, index))];
    }

    public boolean isMarinSitting() {
        return this.entityData.get(DATA_SITTING);
    }

    public boolean isWaving() {
        return this.entityData.get(DATA_WAVING);
    }

    public boolean isDancing() {
        return this.entityData.get(DATA_DANCING);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STAYING, false);
        builder.define(DATA_SITTING, false);
        builder.define(DATA_OUTFIT, MarinAppearance.DEFAULT_OUTFIT.ordinal());
        builder.define(DATA_WAVING, false);
        builder.define(DATA_DANCING, false);
    }

    private boolean isStaying() {
        return this.entityData.get(DATA_STAYING);
    }

    private void setStaying(boolean value) {
        this.entityData.set(DATA_STAYING, value);
    }

    private void setSitting(boolean value) {
        this.entityData.set(DATA_SITTING, value);
    }

    private void setOutfit(MarinAppearance.Outfit value) {
        this.entityData.set(DATA_OUTFIT, value.ordinal());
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
                return !isStaying() && !isMarinSitting()
                        && MarinEntity.this.level().getNearestPlayer(MarinEntity.this, 12.0) == null
                        && super.canUse();
            }
        });
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide()) return InteractionResult.SUCCESS;

        followTargetId = player.getStringUUID();
        ItemStack held = player.getItemInHand(hand);
        String itemId = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();

        // Clock: follow/stay. Stick: sit/stand. Book: show the companion controls.
        if (itemId.endsWith(":clock")) {
            setStaying(!isStaying());
            setSitting(false);
            this.getNavigation().stop();
            player.sendSystemMessage(Component.literal(isStaying()
                    ? "Marin: I'll wait here until you ask me to follow."
                    : "Marin: Okay! I'll come with you."));
            return InteractionResult.SUCCESS;
        }
        if (itemId.endsWith(":stick")) {
            setSitting(!isMarinSitting());
            setStaying(isMarinSitting());
            this.getNavigation().stop();
            player.sendSystemMessage(Component.literal(isMarinSitting()
                    ? "Marin: This spot looks nice. I'll sit for a bit."
                    : "Marin: Ready! Let's go."));
            return InteractionResult.SUCCESS;
        }
        if (itemId.endsWith(":book") || itemId.endsWith(":written_book")) {
            openCompanionMenu(player);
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
                + "a stick to sit/stand, or a book to open the controls. Use Change Outfit in the menu."));
        return InteractionResult.SUCCESS;
    }

    public void openCompanionMenu(Player player) {
        player.sendSystemMessage(Component.literal("━━━━━━━━ MARIN · COMPANION MENU ━━━━━━━━")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        player.sendSystemMessage(Component.literal("Choose an action:"));
        player.sendSystemMessage(menuButton("Talk", "/marin talk", ChatFormatting.GREEN)
                .append(Component.literal("   "))
                .append(menuButton(isStaying() ? "Follow me" : "Stay here", "/marin follow", ChatFormatting.AQUA)));
        player.sendSystemMessage(menuButton(isMarinSitting() ? "Stand up" : "Sit down", "/marin sit", ChatFormatting.YELLOW)
                .append(Component.literal("   "))
                .append(menuButton("Change outfit", "/marin outfit", ChatFormatting.LIGHT_PURPLE)));
        player.sendSystemMessage(menuButton("Friendship", "/marin friendship", ChatFormatting.GOLD)
                .append(Component.literal("   "))
                .append(menuButton("Gift preferences", "/marin gifts", ChatFormatting.BLUE)));
        player.sendSystemMessage(Component.literal("ACTIVITIES").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                .append(Component.literal("  "))
                .append(menuButton("Explore", "/marin activity explore", ChatFormatting.GREEN))
                .append(Component.literal(" "))
                .append(menuButton("Cosplay", "/marin activity cosplay", ChatFormatting.AQUA))
                .append(Component.literal(" "))
                .append(menuButton("Relax", "/marin activity relax", ChatFormatting.YELLOW))
                .append(Component.literal(" "))
                .append(menuButton("Wave", "/marin wave", ChatFormatting.LIGHT_PURPLE))
                .append(Component.literal(" "))
                .append(menuButton("Dance", "/marin dance", ChatFormatting.GOLD)));
        player.sendSystemMessage(menuButton("Build together", "/marin activity build", ChatFormatting.GREEN)
                .append(Component.literal("   "))
                .append(menuButton("Photoshoot", "/marin activity photoshoot", ChatFormatting.LIGHT_PURPLE)));
        player.sendSystemMessage(Component.literal("OUTFITS").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                .append(Component.literal("  "))
                .append(menuButton("School", "/marin outfit school", getOutfit() == MarinAppearance.Outfit.SCHOOL_UNIFORM ? ChatFormatting.GREEN : ChatFormatting.GRAY))
                .append(Component.literal(" "))
                .append(menuButton("Casual", "/marin outfit casual", getOutfit() == MarinAppearance.Outfit.CASUAL ? ChatFormatting.GREEN : ChatFormatting.GRAY)));
        player.sendSystemMessage(menuButton("Beach", "/marin outfit beach", getOutfit() == MarinAppearance.Outfit.SUMMER ? ChatFormatting.GREEN : ChatFormatting.GRAY)
                .append(Component.literal(" "))
                .append(menuButton("Cosplay", "/marin outfit cosplay", getOutfit() == MarinAppearance.Outfit.COSPLAY ? ChatFormatting.GREEN : ChatFormatting.GRAY))
                .append(Component.literal("   "))
                .append(menuButton("Status", "/marin status", ChatFormatting.AQUA)));
        player.sendSystemMessage(Component.literal("Current outfit: "
                + getOutfit().name().replace('_', ' ').toLowerCase())
                .withStyle(ChatFormatting.GRAY));
        player.sendSystemMessage(Component.literal("Tip: click any green/colored option above.")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    private MutableComponent menuButton(String label, String command, ChatFormatting color) {
        return Component.literal("[ " + label + " ]").withStyle(style ->
                style.withColor(color).withBold(true).withClickEvent(new ClickEvent.RunCommand(command)));
    }

    public void runMenuAction(Player player, String action) {
        followTargetId = player.getStringUUID();
        switch (action) {
            case "talk" -> {
                MarinCompanionData.InteractionResult result = companionData.talk();
                player.sendSystemMessage(Component.literal("Marin: " + result.dialogue()));
            }
            case "follow" -> {
                setStaying(!isStaying());
                setSitting(false);
                this.getNavigation().stop();
                player.sendSystemMessage(Component.literal(isStaying()
                        ? "Marin: I'll wait here until you ask me to follow."
                        : "Marin: Okay! I'll come with you."));
            }
            case "sit" -> {
                setSitting(!isMarinSitting());
                setStaying(isMarinSitting());
                this.getNavigation().stop();
                player.sendSystemMessage(Component.literal(isMarinSitting()
                        ? "Marin: This spot looks nice. I'll sit for a bit."
                        : "Marin: Ready! Let's go."));
            }
            case "outfit" -> {
                MarinAppearance.Outfit[] outfits = MarinAppearance.Outfit.values();
                setOutfit(outfits[(getOutfit().ordinal() + 1) % outfits.length]);
                player.sendSystemMessage(Component.literal("Marin's outfit is now "
                        + getOutfit().name().replace('_', ' ').toLowerCase() + "."));
            }
            case "outfit_school" -> setOutfit(player, MarinAppearance.Outfit.SCHOOL_UNIFORM);
            case "outfit_casual" -> setOutfit(player, MarinAppearance.Outfit.CASUAL);
            case "outfit_summer", "outfit_beach" -> setOutfit(player, MarinAppearance.Outfit.SUMMER);
            case "outfit_cosplay" -> setOutfit(player, MarinAppearance.Outfit.COSPLAY);
            case "activity_explore" -> doActivity(player, MarinCompanionData.Activity.EXPLORE);
            case "activity_cosplay" -> doActivity(player, MarinCompanionData.Activity.COSPLAY);
            case "activity_relax" -> doActivity(player, MarinCompanionData.Activity.RELAX);
            case "activity_build" -> doActivity(player, MarinCompanionData.Activity.BUILD);
            case "activity_photoshoot" -> doActivity(player, MarinCompanionData.Activity.PHOTOSHOOT);
            case "wave" -> {
                danceTicks = 0;
                this.entityData.set(DATA_DANCING, false);
                waveTicks = 40;
                this.entityData.set(DATA_WAVING, true);
                player.sendSystemMessage(Component.literal("Marin: Hey! Over here! *waves*"));
            }
            case "dance" -> {
                waveTicks = 0;
                this.entityData.set(DATA_WAVING, false);
                danceTicks = 120;
                this.entityData.set(DATA_DANCING, true);
                player.sendSystemMessage(Component.literal("Marin: Dance break! Let's have some fun!"));
            }
            case "status" -> {
                player.sendSystemMessage(Component.literal("MARIN'S STATUS").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
                player.sendSystemMessage(Component.literal("Mood: " + companionData.getMood().name().toLowerCase()
                        + "  |  " + (isMarinSitting() ? "Sitting" : isStaying() ? "Staying" : "Following")));
                player.sendSystemMessage(Component.literal("Friendship: " + companionData.getFriendshipStage()
                        + " (" + companionData.getFriendship() + "/" + MarinCompanionData.MAX_FRIENDSHIP + ")"));
                player.sendSystemMessage(Component.literal("Conversations: " + companionData.getTalks()
                        + "  |  Gifts received: " + companionData.getGiftsReceived()));
                player.sendSystemMessage(Component.literal("Activities completed: " + companionData.getActivitiesCompleted()));
                player.sendSystemMessage(Component.literal("Outfit: " + getOutfit().name().replace('_', ' ').toLowerCase()));
            }
            case "friendship" -> {
                int points = companionData.getFriendship();
                int progress = companionData.getProgressToNextStage();
                player.sendSystemMessage(Component.literal("Friendship: " + companionData.getFriendshipStage()
                        + " (" + points + "/" + MarinCompanionData.MAX_FRIENDSHIP + ")"));
                player.sendSystemMessage(Component.literal("Progress toward next stage: " + progress + "%"));
            }
            case "gifts" -> {
                player.sendSystemMessage(Component.literal("MARIN'S GIFT GUIDE").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
                for (MarinCompanionData.Gift gift : MarinCompanionData.Gift.values()) {
                    player.sendSystemMessage(Component.literal(gift.name().replace('_', ' ').toLowerCase()
                            + ": " + MarinCompanionData.preferenceFor(gift)).withStyle(ChatFormatting.GRAY));
                }
                player.sendSystemMessage(Component.literal("Gifts received so far: " + companionData.getGiftsReceived()));
            }
            default -> player.sendSystemMessage(Component.literal("Unknown Marin menu action."));
        }
    }

    private void doActivity(Player player, MarinCompanionData.Activity activity) {
        MarinCompanionData.InteractionResult result = companionData.doActivity(activity);
        player.sendSystemMessage(Component.literal("Marin: " + result.dialogue()));
        player.sendSystemMessage(Component.literal("+" + result.friendshipChange() + " friendship  |  Mood: "
                + result.mood().name().toLowerCase()).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    private void setOutfit(Player player, MarinAppearance.Outfit selected) {
        setOutfit(selected);
        player.sendSystemMessage(Component.literal("Marin changed into her "
                + selected.name().replace('_', ' ').toLowerCase() + " outfit!"));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        if (waveTicks > 0) {
            waveTicks--;
            if (waveTicks == 0) this.entityData.set(DATA_WAVING, false);
        }
        if (danceTicks > 0) {
            danceTicks--;
            if (danceTicks == 0) this.entityData.set(DATA_DANCING, false);
        }
        if (isStaying() || isMarinSitting()) {
            this.getNavigation().stop();
            return;
        }

        Player target = null;
        if (!followTargetId.isEmpty()) {
            target = this.level().players().stream()
                    .filter(Player::isAlive)
                    .filter(player -> player.getStringUUID().equals(followTargetId))
                    .findFirst().orElse(null);
        }
        // If the remembered player is unavailable, use the nearest player as a safe fallback.
        if (target == null) target = this.level().getNearestPlayer(this, 32.0);
        if (target == null) {
            this.getNavigation().stop();
            followRefresh = 0;
            return;
        }

        double distance = this.distanceToSqr(target);
        // Stop cleanly when close; otherwise refresh the path periodically.
        if (distance <= 9.0) {
            this.getNavigation().stop();
            followRefresh = 0;
            return;
        }
        if (++followRefresh >= 8) {
            // Move a little faster when catching up, without abruptly teleporting beside the player.
            this.getNavigation().moveTo(target, distance > 100.0 ? 1.35 : 1.15);
            followRefresh = 0;
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("MarinFriendship", companionData.getFriendship());
        output.putInt("MarinTalks", companionData.getTalks());
        output.putInt("MarinGiftsReceived", companionData.getGiftsReceived());
        output.putInt("MarinActivitiesCompleted", companionData.getActivitiesCompleted());
        output.putInt("MarinStaying", isStaying() ? 1 : 0);
        output.putInt("MarinSitting", isMarinSitting() ? 1 : 0);
        output.putInt("MarinOutfit", getOutfit().ordinal());
        output.putString("MarinFollowTarget", followTargetId);
        output.putString("MarinMood", companionData.getMood().name());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        companionData.setFriendship(input.getInt("MarinFriendship").orElse(0));
        companionData.setTalks(input.getInt("MarinTalks").orElse(0));
        companionData.setGiftsReceived(input.getInt("MarinGiftsReceived").orElse(0));
        companionData.setActivitiesCompleted(input.getInt("MarinActivitiesCompleted").orElse(0));
        setStaying(input.getInt("MarinStaying").orElse(0) != 0);
        setSitting(input.getInt("MarinSitting").orElse(0) != 0);
        followTargetId = input.getString("MarinFollowTarget").orElse("");
        int savedOutfit = input.getInt("MarinOutfit").orElse(0);
        MarinAppearance.Outfit[] outfits = MarinAppearance.Outfit.values();
        setOutfit(outfits[Math.max(0, Math.min(outfits.length - 1, savedOutfit))]);
        String savedMood = input.getString("MarinMood").orElse("CALM");
        try {
            companionData.setMood(MarinCompanionData.Mood.valueOf(savedMood));
        } catch (IllegalArgumentException ignored) {
            companionData.setMood(MarinCompanionData.Mood.CALM);
        }
    }
}
