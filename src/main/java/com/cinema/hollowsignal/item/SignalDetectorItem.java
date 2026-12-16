package com.cinema.hollowsignal.item;

import com.cinema.hollowsignal.entity.WatcherEntity;
import com.cinema.hollowsignal.registry.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

public class SignalDetectorItem extends Item {
    public SignalDetectorItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient()) {
            List<WatcherEntity> entities = world.getEntitiesByClass(
                WatcherEntity.class,
                new Box(user.getBlockPos()).expand(80.0),
                entity -> true
            );

            if (entities.isEmpty()) {
                user.sendMessage(Text.literal("[FREQ 104.8 MHz] No anomalous signal detected...").formatted(Formatting.DARK_GRAY), true);
            } else {
                WatcherEntity nearest = entities.stream()
                    .min(Comparator.comparingDouble(e -> e.squaredDistanceTo(user)))
                    .get();
                double dist = Math.sqrt(nearest.squaredDistanceTo(user));
                float pitch = Math.max(0.5f, Math.min(2.0f, (float)(40.0 / Math.max(1.0, dist))));
                world.playSound(null, user.getBlockPos(), ModSounds.RADIO_TRANSMISSION, SoundCategory.PLAYERS, 0.8f, pitch);

                String bars = dist < 12 ? "█████ CRITICAL" : dist < 28 ? "███░░ STRONG" : "█░░░░ FAINT";
                user.sendMessage(
                    Text.literal(String.format("[SIGNAL %s] Distance: %.1fm", bars, dist))
                        .formatted(dist < 12 ? Formatting.DARK_RED : Formatting.RED),
                    true
                );
            }
            user.getItemCooldownManager().set(this.getDefaultStack(), 25);
        }
        return ActionResult.SUCCESS;
    }
}
