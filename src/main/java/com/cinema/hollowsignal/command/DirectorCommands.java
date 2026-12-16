package com.cinema.hollowsignal.command;

import com.cinema.hollowsignal.entity.WatcherEntity;
import com.cinema.hollowsignal.registry.ModSounds;
import com.cinema.hollowsignal.story.StoryDirector;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.permission.PermissionPredicate;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;

public class DirectorCommands {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("horror")
            .requires(source -> source.getPermissions() != PermissionPredicate.NONE)

            .then(CommandManager.literal("story")
                .then(CommandManager.literal("start")
                    .then(CommandManager.argument("chapter", IntegerArgumentType.integer(1, 5))
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            int chapter = IntegerArgumentType.getInteger(ctx, "chapter");
                            StoryDirector.startChapter(player, chapter);
                            ctx.getSource().sendFeedback(() -> Text.literal("Started Horror Story Chapter " + chapter).formatted(Formatting.RED), false);
                            return 1;
                        })))
                .then(CommandManager.literal("stop")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        StoryDirector.stopStory(player);
                        ctx.getSource().sendFeedback(() -> Text.literal("Stopped automated storyline.").formatted(Formatting.GRAY), false);
                        return 1;
                    })))

            .then(CommandManager.literal("spawn")
                .then(CommandManager.argument("distance", DoubleArgumentType.doubleArg(3.0, 60.0))
                    .then(CommandManager.argument("freezePose", BoolArgumentType.bool())
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            double dist = DoubleArgumentType.getDouble(ctx, "distance");
                            boolean freeze = BoolArgumentType.getBool(ctx, "freezePose");
                            StoryDirector.spawnWatcherBehindPlayer(player, dist, freeze);
                            ctx.getSource().sendFeedback(() -> Text.literal("Spawned The Watcher " + dist + "m behind camera.").formatted(Formatting.DARK_RED), false);
                            return 1;
                        }))))

            .then(CommandManager.literal("jumpscare")
                .executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                    StoryDirector.triggerJumpscare(player);
                    return 1;
                }))

            .then(CommandManager.literal("blackout")
                .then(CommandManager.argument("seconds", IntegerArgumentType.integer(1, 60))
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        int sec = IntegerArgumentType.getInteger(ctx, "seconds");
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, sec * 20, 1, false, false));
                        player.getEntityWorld().playSound(null, player.getBlockPos(), ModSounds.HEARTBEAT_RISER, SoundCategory.AMBIENT, 1.0f, 0.8f);
                        return 1;
                    })))

            .then(CommandManager.literal("title")
                .then(CommandManager.argument("headline", StringArgumentType.string())
                    .then(CommandManager.argument("subtitle", StringArgumentType.string())
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            String h = StringArgumentType.getString(ctx, "headline");
                            String s = StringArgumentType.getString(ctx, "subtitle");
                            StoryDirector.sendCinematicTitle(player, h, s, Formatting.DARK_RED);
                            return 1;
                        }))))

            .then(CommandManager.literal("vanish")
                .executes(ctx -> {
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                    var list = player.getEntityWorld().getEntitiesByClass(
                        WatcherEntity.class, new Box(player.getBlockPos()).expand(96.0), e -> true
                    );
                    list.forEach(WatcherEntity::vanishInSmoke);
                    ctx.getSource().sendFeedback(() -> Text.literal("Vanished " + list.size() + " Watcher entities.").formatted(Formatting.GRAY), false);
                    return 1;
                }))
        );
    }
}
