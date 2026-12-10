package dev.marincompanion;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import com.mojang.brigadier.arguments.StringArgumentType;

import java.util.Comparator;

public final class MarinCommands {
    private MarinCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                registerCommands(dispatcher));
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("marin")
                .then(Commands.literal("menu").executes(context -> {
                    Player player = context.getSource().getPlayerOrException();
                    MarinEntity marin = findNearby(player);
                    if (marin == null) return missingMarin(player);
                    marin.openCompanionMenu(player);
                    return 1;
                }))
                .then(Commands.literal("talk").executes(context -> run(context.getSource(), "talk")))
                .then(Commands.literal("wave").executes(context -> run(context.getSource(), "wave")))
                .then(Commands.literal("dance").executes(context -> run(context.getSource(), "dance")))
                .then(Commands.literal("follow").executes(context -> run(context.getSource(), "follow")))
                .then(Commands.literal("sit").executes(context -> run(context.getSource(), "sit")))
                .then(Commands.literal("outfit")
                        .executes(context -> run(context.getSource(), "outfit"))
                        .then(Commands.literal("school").executes(context -> run(context.getSource(), "outfit_school")))
                        .then(Commands.literal("casual").executes(context -> run(context.getSource(), "outfit_casual")))
                        .then(Commands.literal("summer").executes(context -> run(context.getSource(), "outfit_summer")))
                        .then(Commands.literal("beach").executes(context -> run(context.getSource(), "outfit_beach")))
                        .then(Commands.literal("cosplay").executes(context -> run(context.getSource(), "outfit_cosplay"))))
                .then(Commands.literal("activity")
                        .then(Commands.literal("explore").executes(context -> run(context.getSource(), "activity_explore")))
                        .then(Commands.literal("cosplay").executes(context -> run(context.getSource(), "activity_cosplay")))
                        .then(Commands.literal("relax").executes(context -> run(context.getSource(), "activity_relax")))
                        .then(Commands.literal("build").executes(context -> run(context.getSource(), "activity_build")))
                        .then(Commands.literal("photoshoot").executes(context -> run(context.getSource(), "activity_photoshoot"))))
                .then(Commands.literal("name")
                        .then(Commands.argument("name", StringArgumentType.greedyString()).executes(context -> {
                            Player player = context.getSource().getPlayerOrException();
                            MarinEntity marin = findNearby(player);
                            if (marin == null) return missingMarin(player);
                            String chosenName = StringArgumentType.getString(context, "name").trim();
                            if (chosenName.isEmpty()) {
                                player.sendSystemMessage(Component.literal("Choose a name after /marin name."));
                                return 0;
                            }
                            if (chosenName.length() > 32) chosenName = chosenName.substring(0, 32);
                            marin.setCustomName(Component.literal(chosenName));
                            marin.setCustomNameVisible(true);
                            player.sendSystemMessage(Component.literal("Marin's name is now " + chosenName + "."));
                            return 1;
                        })))
                .then(Commands.literal("status").executes(context -> run(context.getSource(), "status")))
                .then(Commands.literal("friendship").executes(context -> run(context.getSource(), "friendship")))
                .then(Commands.literal("gifts").executes(context -> run(context.getSource(), "gifts"))));
    }

    private static int run(CommandSourceStack source, String action) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Player player = source.getPlayerOrException();
        MarinEntity marin = findNearby(player);
        if (marin == null) return missingMarin(player);
        marin.runMenuAction(player, action);
        return 1;
    }

    private static MarinEntity findNearby(Player player) {
        return player.level().getEntitiesOfClass(MarinEntity.class, player.getBoundingBox().inflate(32.0),
                        MarinEntity::isAlive)
                .stream()
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
    }

    private static int missingMarin(Player player) {
        player.sendSystemMessage(Component.literal("No Marin is nearby. Move within 32 blocks of her first."));
        return 0;
    }
}
