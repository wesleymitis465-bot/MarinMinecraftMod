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
    private String followTargetId = "";
    private MarinAppearance.Outfit outfit = MarinAppearance.DEFAULT_OUTFIT;

    public MarinEntity(EntityType<? extends MarinEntity> entityType, Level level) {
        super(entityType, level);
    }

    public MarinAppearance.Outfit getOutfit() {
        return outfit;
    }

    public boolean isMarinSitting() {
        return sitting;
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

        followTargetId = player.getStringUUID();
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
                .append(menuButton(staying ? "Follow me" : "Stay here", "/marin follow", ChatFormatting.AQUA)));
        player.sendSystemMessage(menuButton(sitting ? "Stand up" : "Sit down", "/marin sit", ChatFormatting.YELLOW)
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
                .append(menuButton("Relax", "/marin activity relax", ChatFormatting.YELLOW)));
        player.sendSystemMessage(Component.literal("OUTFITS").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)
                .append(Component.literal("  "))
                .append(menuButton("School", "/marin outfit school", outfit == MarinAppearance.Outfit.SCHOOL_UNIFORM ? ChatFormatting.GREEN : ChatFormatting.GRAY))
                .append(Component.literal(" "))
                .append(menuButton("Casual", "/marin outfit casual", outfit == MarinAppearance.Outfit.CASUAL ? ChatFormatting.GREEN : ChatFormatting.GRAY)));
        player.sendSystemMessage(menuButton("Summer", "/marin outfit summer", outfit == MarinAppearance.Outfit.SUMMER ? ChatFormatting.GREEN : ChatFormatting.GRAY)
                .append(Component.literal(" "))
                .append(menuButton("Cosplay", "/marin outfit cosplay", outfit == MarinAppearance.Outfit.COSPLAY ? ChatFormatting.GREEN : ChatFormatting.GRAY))
                .append(Component.literal("   "))
                .append(menuButton("Status", "/marin status", ChatFormatting.AQUA)));
        player.sendSystemMessage(Component.literal("Current outfit: "
                + outfit.name().replace('_', ' ').toLowerCase())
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
            case "outfit_school" -> setOutfit(player, MarinAppearance.Outfit.SCHOOL_UNIFORM);
            case "outfit_casual" -> setOutfit(player, MarinAppearance.Outfit.CASUAL);
            case "outfit_summer" -> setOutfit(player, MarinAppearance.Outfit.SUMMER);
            case "outfit_cosplay" -> setOutfit(player, MarinAppearance.Outfit.COSPLAY);
            case "activity_explore" -> doActivity(player, MarinCompanionData.Activity.EXPLORE);
            case "activity_cosplay" -> doActivity(player, MarinCompanionData.Activity.COSPLAY);
            case "activity_relax" -> doActivity(player, MarinCompanionData.Activity.RELAX);
            case "status" -> {
                player.sendSystemMessage(Component.literal("MARIN'S STATUS").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
                player.sendSystemMessage(Component.literal("Mood: " + companionData.getMood().name().toLowerCase()
                        + "  |  " + (sitting ? "Sitting" : staying ? "Staying" : "Following")));
                player.sendSystemMessage(Component.literal("Friendship: " + companionData.getFriendshipStage()
                        + " (" + companionData.getFriendship() + "/" + MarinCompanionData.MAX_FRIENDSHIP + ")"));
                player.sendSystemMessage(Component.literal("Conversations: " + companionData.getTalks()
                        + "  |  Gifts received: " + companionData.getGiftsReceived()));
                player.sendSystemMessage(Component.literal("Activities completed: " + companionData.getActivitiesCompleted()));
                player.sendSystemMessage(Component.literal("Outfit: " + outfit.name().replace('_', ' ').toLowerCase()));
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
        outfit = selected;
        player.sendSystemMessage(Component.literal("Marin changed into her "
                + selected.name().replace('_', ' ').toLowerCase() + " outfit!"));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        if (staying || sitting) {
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
        if (target != null && this.distanceToSqr(target) > 16.0 && ++followRefresh >= 8) {
            this.getNavigation().moveTo(target, 1.2);
            followRefresh = 0;
        }
        if (target != null && this.distanceToSqr(target) > 400.0) {
            this.teleportTo(target.getX() + 1.0, target.getY(), target.getZ() + 1.0);
            this.getNavigation().stop();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("MarinFriendship", companionData.getFriendship());
        output.putInt("MarinTalks", companionData.getTalks());
        output.putInt("MarinGiftsReceived", companionData.getGiftsReceived());
        output.putInt("MarinActivitiesCompleted", companionData.getActivitiesCompleted());
        output.putInt("MarinStaying", staying ? 1 : 0);
        output.putInt("MarinSitting", sitting ? 1 : 0);
        output.putInt("MarinOutfit", outfit.ordinal());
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
        staying = input.getInt("MarinStaying").orElse(0) != 0;
        sitting = input.getInt("MarinSitting").orElse(0) != 0;
        followTargetId = input.getString("MarinFollowTarget").orElse("");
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
