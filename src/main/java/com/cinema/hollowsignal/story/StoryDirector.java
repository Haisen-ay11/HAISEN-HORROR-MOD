package com.cinema.hollowsignal.story;

import com.cinema.hollowsignal.entity.WatcherEntity;
import com.cinema.hollowsignal.registry.ModEntities;
import com.cinema.hollowsignal.registry.ModItems;
import com.cinema.hollowsignal.registry.ModSounds;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StoryDirector {
    private static final Map<UUID, Integer> ACTIVE_CHAPTER = new HashMap<>();
    private static final Map<UUID, Integer> CHAPTER_TIMER = new HashMap<>();

    public static void startChapter(ServerPlayerEntity player, int chapter) {
        ACTIVE_CHAPTER.put(player.getUuid(), chapter);
        CHAPTER_TIMER.put(player.getUuid(), 0);

        switch (chapter) {
            case 1 -> {
                sendCinematicTitle(player, "CHAPTER I", "DEAD FREQUENCY", Formatting.GRAY);
                player.giveItemStack(new ItemStack(ModItems.SIGNAL_DETECTOR));
                player.sendMessage(Text.literal("[LOG 01] Outpost 7 stopped transmitting at 03:14 AM. Use your Signal Detector to trace the anomaly.").formatted(Formatting.DARK_GRAY), false);
            }
            case 2 -> {
                sendCinematicTitle(player, "CHAPTER II", "SOMETHING IN THE TREES", Formatting.DARK_RED);
                player.getEntityWorld().setTimeOfDay(18000);
                spawnWatcherBehindPlayer(player, 22.0, true);
                player.sendMessage(Text.literal("[LOG 02] The treeline is moving. Do NOT break eye contact if you see it.").formatted(Formatting.RED), false);
            }
            case 3 -> {
                sendCinematicTitle(player, "CHAPTER III", "LIGHTS OUT", Formatting.DARK_RED);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 240, 0, false, false));
                player.getEntityWorld().playSound(null, player.getBlockPos(), ModSounds.HEARTBEAT_RISER, SoundCategory.AMBIENT, 1.0f, 0.9f);
                player.sendMessage(Text.literal("[LOG 03] Power grid offline. Acoustic sensors detect footsteps circling your position.").formatted(Formatting.RED), false);
            }
            case 4 -> {
                sendCinematicTitle(player, "CHAPTER IV", "THE HUNT", Formatting.DARK_RED);
                spawnWatcherBehindPlayer(player, 14.0, false);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 0, false, false));
                player.sendMessage(Text.literal("[LOG 04] IT FOUND YOU. RUN.").formatted(Formatting.DARK_RED, Formatting.BOLD), false);
            }
            case 5 -> {
                sendCinematicTitle(player, "EPILOGUE", "SIGNAL LOST", Formatting.BLACK);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 80, 0, false, false));
                player.getEntityWorld().playSound(null, player.getBlockPos(), ModSounds.JUMPSCARE_STINGER, SoundCategory.MASTER, 1.0f, 0.7f);
                ACTIVE_CHAPTER.remove(player.getUuid());
            }
        }
    }

    public static void stopStory(ServerPlayerEntity player) {
        ACTIVE_CHAPTER.remove(player.getUuid());
        CHAPTER_TIMER.remove(player.getUuid());
    }

    public static void tickServer(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();
            if (!ACTIVE_CHAPTER.containsKey(id)) continue;

            int chapter = ACTIVE_CHAPTER.get(id);
            int ticks = CHAPTER_TIMER.getOrDefault(id, 0) + 1;
            CHAPTER_TIMER.put(id, ticks);

            ServerWorld world = player.getEntityWorld();

            if (ticks % 160 == 0) {
                world.playSound(null, player.getBlockPos(), ModSounds.STATIC_WHISPER, SoundCategory.AMBIENT, 0.6f, 0.8f);
            }

            if (chapter == 1 && ticks == 400) {
                startChapter(player, 2);
            } else if (chapter == 2 && ticks == 450) {
                startChapter(player, 3);
            } else if (chapter == 3 && ticks == 360) {
                startChapter(player, 4);
            } else if (chapter == 4 && ticks == 500) {
                startChapter(player, 5);
            }
        }
    }

    public static WatcherEntity spawnWatcherBehindPlayer(ServerPlayerEntity player, double distance, boolean holdPose) {
        ServerWorld world = player.getEntityWorld();
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d spawnPos = new Vec3d(player.getX() - look.x * distance, player.getY(), player.getZ() - look.z * distance);
        BlockPos topPos = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(spawnPos));

        WatcherEntity watcher = new WatcherEntity(ModEntities.THE_WATCHER, world);
        watcher.refreshPositionAndAngles(topPos.getX() + 0.5, topPos.getY(), topPos.getZ() + 0.5, player.getYaw() + 180f, 0f);
        watcher.setCinematicHold(holdPose);
        world.spawnEntity(watcher);
        return watcher;
    }

    public static void triggerJumpscare(ServerPlayerEntity player) {
        ServerWorld world = player.getEntityWorld();
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d front = new Vec3d(player.getX() + look.x * 2.2, player.getY(), player.getZ() + look.z * 2.2);

        WatcherEntity scare = new WatcherEntity(ModEntities.THE_WATCHER, world);
        scare.refreshPositionAndAngles(front.x, player.getY(), front.z, player.getYaw() + 180f, 0f);
        scare.setCinematicHold(true);
        world.spawnEntity(scare);

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 65, 1, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 70, 0, false, false));
        world.playSound(null, player.getBlockPos(), ModSounds.JUMPSCARE_STINGER, SoundCategory.MASTER, 1.0f, 0.85f);
        world.spawnParticles(ParticleTypes.SMOKE, front.x, player.getY() + 1.2, front.z, 35, 0.5, 0.9, 0.5, 0.05);
    }

    public static void sendCinematicTitle(ServerPlayerEntity player, String title, String subtitle, Formatting color) {
        player.networkHandler.sendPacket(new TitleFadeS2CPacket(15, 70, 20));
        player.networkHandler.sendPacket(new TitleS2CPacket(Text.literal(title).formatted(color, Formatting.BOLD)));
        player.networkHandler.sendPacket(new SubtitleS2CPacket(Text.literal(subtitle).formatted(Formatting.GRAY)));
    }
}
