package com.hostiletame.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.hostiletame.HostileTameMod;
import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

import java.util.List;

public final class HostileTameCommand {
    private static final double COMMAND_RADIUS = 64.0;

    private HostileTameCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("hostiletame")
                .then(CommandManager.literal("list")
                        .executes(ctx -> listCompanions(ctx.getSource())))
                .then(CommandManager.literal("recall")
                        .executes(ctx -> recallCompanions(ctx.getSource())))
                .then(CommandManager.literal("mode")
                        .then(CommandManager.argument("state", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("follow");
                                    builder.suggest("stay");
                                    builder.suggest("wander");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> setAllModes(
                                        ctx.getSource(),
                                        StringArgumentType.getString(ctx, "state")
                                )))));
    }

    private static List<MobEntity> findOwnedNearby(ServerPlayerEntity player) {
        Box box = player.getBoundingBox().expand(COMMAND_RADIUS);
        return player.getServerWorld().getEntitiesByClass(
                MobEntity.class,
                box,
                mob -> mob instanceof TameableHostile tamed && tamed.hostiletame$isOwnedBy(player)
        );
    }

    private static int listCompanions(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;
        List<MobEntity> pets = findOwnedNearby(player);
        if (pets.isEmpty()) {
            source.sendFeedback(() -> Text.translatable("message." + HostileTameMod.MOD_ID + ".list_empty"), false);
            return 0;
        }
        for (MobEntity mob : pets) {
            TameableHostile tamed = (TameableHostile) mob;
            source.sendFeedback(() -> Text.literal(
                    "- " + mob.getDisplayName().getString()
                            + " [" + tamed.hostiletame$getMode().getDisplayName() + "] "
                            + Math.round(mob.getHealth()) + "/" + Math.round(mob.getMaxHealth()) + " HP"
            ), false);
        }
        return pets.size();
    }

    private static int recallCompanions(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;
        List<MobEntity> pets = findOwnedNearby(player);
        int count = 0;
        for (MobEntity mob : pets) {
            TameableHostile tamed = (TameableHostile) mob;
            if (tamed.hostiletame$getMode() == TameMode.STAY) {
                continue;
            }
            mob.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), mob.getYaw(), mob.getPitch());
            mob.getNavigation().stop();
            count++;
        }
        int finalCount = count;
        source.sendFeedback(() -> Text.translatable("message." + HostileTameMod.MOD_ID + ".recalled", finalCount), false);
        return count;
    }

    private static int setAllModes(ServerCommandSource source, String rawState) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) return 0;
        TameMode mode = TameMode.fromString(rawState);
        List<MobEntity> pets = findOwnedNearby(player);
        for (MobEntity mob : pets) {
            TameableHostile tamed = (TameableHostile) mob;
            tamed.hostiletame$setMode(mode);
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        source.sendFeedback(() -> Text.translatable(
                "message." + HostileTameMod.MOD_ID + ".mode_bulk",
                pets.size(),
                mode.getDisplayName()
        ), false);
        return pets.size();
    }
}
