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
```[cite: 32]

---

### 2. `src/main/java/com/cinema/hollowsignal/entity/WatcherEntity.java`
Replaces `this.getWorld()` with `this.getEntityWorld()`:

```java
package com.cinema.hollowsignal.entity;

import com.cinema.hollowsignal.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WatcherEntity extends HostileEntity {
    private static final TrackedData<Integer> ANIM_STATE = DataTracker.registerData(WatcherEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> CINEMATIC_HOLD = DataTracker.registerData(WatcherEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private int stareTicks = 0;

    public WatcherEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createWatcherAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.MAX_HEALTH, 120.0)
            .add(EntityAttributes.MOVEMENT_SPEED, 0.34)
            .add(EntityAttributes.ATTACK_DAMAGE, 9.0)
            .add(EntityAttributes.FOLLOW_RANGE, 72.0)
            .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ANIM_STATE, 0);
        builder.add(CINEMATIC_HOLD, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.35, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.65));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 48.0f));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public int getAnimState() {
        return this.dataTracker.get(ANIM_STATE);
    }

    public void setAnimState(int state) {
        this.dataTracker.set(ANIM_STATE, state);
    }

    public boolean isCinematicHold() {
        return this.dataTracker.get(CINEMATIC_HOLD);
    }

    public void setCinematicHold(boolean hold) {
        this.dataTracker.set(CINEMATIC_HOLD, hold);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getEntityWorld().isClient()) {
            PlayerEntity nearest = this.getEntityWorld().getClosestPlayer(this, 64.0);
            if (isCinematicHold()) {
                this.getNavigation().stop();
                if (nearest != null) {
                    this.getLookControl().lookAt(nearest, 30.0f, 30.0f);
                }
                setAnimState(3);
                return;
            }

            if (nearest != null) {
                boolean lookedAt = isPlayerLookingAtMe(nearest);
                double dist = this.distanceTo(nearest);

                if (lookedAt && dist > 10.0) {
                    this.getNavigation().stop();
                    this.getLookControl().lookAt(nearest, 30.0f, 30.0f);
                    setAnimState(3);
                    stareTicks++;

                    if (stareTicks == 15) {
                        this.getEntityWorld().playSound(null, this.getBlockPos(), ModSounds.STATIC_WHISPER, SoundCategory.HOSTILE, 1.0f, 0.85f);
                        nearest.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0, false, false));
                    }
                    if (stareTicks > 70) {
                        vanishInSmoke();
                    }
                } else {
                    stareTicks = 0;
                    if (dist < 14.0) {
                        setAnimState(2);
                        nearest.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 40, 0, false, false));
                    } else if (this.getVelocity().horizontalLengthSquared() > 0.002) {
                        setAnimState(1);
                    } else {
                        setAnimState(0);
                    }
                }
            }
        }
    }

    private boolean isPlayerLookingAtMe(PlayerEntity player) {
        Vec3d lookVec = player.getRotationVec(1.0f).normalize();
        Vec3d toEntity = new Vec3d(
            this.getX() - player.getX(),
            this.getEyeY() - player.getEyeY(),
            this.getZ() - player.getZ()
        ).normalize();
        return lookVec.dotProduct(toEntity) > 0.92;
    }

    public void vanishInSmoke() {
        if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.4, this.getZ(), 45, 0.4, 0.9, 0.4, 0.03);
            serverWorld.spawnParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.4, this.getZ(), 20, 0.3, 0.8, 0.3, 0.04);
            serverWorld.playSound(null, this.getBlockPos(), ModSounds.JUMPSCARE_STINGER, SoundCategory.HOSTILE, 1.0f, 0.6f);
        }
        this.discard();
    }
}
```[cite: 36]

---

### 3. `src/main/java/com/cinema/hollowsignal/registry/ModItems.java`
Uses `Item.Settings.spawnEgg(ModEntities.THE_WATCHER)` and `new SpawnEggItem(...)` with a single `Item.Settings` argument:

```java
package com.cinema.hollowsignal.registry;

import com.cinema.hollowsignal.HollowSignalMod;
import com.cinema.hollowsignal.item.SignalDetectorItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final RegistryKey<Item> DETECTOR_KEY = RegistryKey.of(
        RegistryKeys.ITEM, Identifier.of(HollowSignalMod.MOD_ID, "signal_detector")
    );
    public static final RegistryKey<Item> TAPE_KEY = RegistryKey.of(
        RegistryKeys.ITEM, Identifier.of(HollowSignalMod.MOD_ID, "corrupted_tape")
    );
    public static final RegistryKey<Item> WATCHER_EGG_KEY = RegistryKey.of(
        RegistryKeys.ITEM, Identifier.of(HollowSignalMod.MOD_ID, "watcher_spawn_egg")
    );

    public static final Item SIGNAL_DETECTOR = Registry.register(
        Registries.ITEM, DETECTOR_KEY,
        new SignalDetectorItem(new Item.Settings().registryKey(DETECTOR_KEY).maxCount(1))
    );

    public static final Item CORRUPTED_TAPE = Registry.register(
        Registries.ITEM, TAPE_KEY,
        new Item(new Item.Settings().registryKey(TAPE_KEY).maxCount(1))
    );

    public static final Item WATCHER_SPAWN_EGG = Registry.register(
        Registries.ITEM, WATCHER_EGG_KEY,
        new SpawnEggItem(new Item.Settings().registryKey(WATCHER_EGG_KEY).spawnEgg(ModEntities.THE_WATCHER))
    );

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(SIGNAL_DETECTOR);
            entries.add(CORRUPTED_TAPE);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> {
            entries.add(WATCHER_SPAWN_EGG);
        });
    }
}
```[cite: 38]

---

### 4. `src/main/java/com/cinema/hollowsignal/item/SignalDetectorItem.java`
Calls `world.isClient()` instead of accessing `world.isClient` directly:

```java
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
```[cite: 37]

---

### 5. `src/main/java/com/cinema/hollowsignal/story/StoryDirector.java`
Replaces `player.getServerWorld()` with `player.getEntityWorld()`:

```java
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
```[cite: 33]

---

### 6. `src/main/java/com/cinema/hollowsignal/client/WatcherEntityModel.java`
Uses `ModelTransform.of(...)` and the 1.21.11 `LivingEntityRenderState` fields (`limbSwingAnimationProgress`, `limbSwingAmplitude`, `relativeHeadYaw`):

```java
package com.cinema.hollowsignal.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.util.math.MathHelper;

public class WatcherEntityModel extends EntityModel<WatcherEntityRenderer.WatcherRenderState> {
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public WatcherEntityModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        ModelPartData body = root.addChild("body",
            ModelPartBuilder.create().uv(16, 16).cuboid(-4.0f, -18.0f, -2.0f, 8.0f, 18.0f, 4.0f),
            ModelTransform.of(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        );

        body.addChild("head",
            ModelPartBuilder.create().uv(0, 0).cuboid(-4.5f, -9.0f, -4.5f, 9.0f, 9.0f, 9.0f),
            ModelTransform.of(0.0f, -18.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        );

        body.addChild("left_arm",
            ModelPartBuilder.create().uv(40, 16).cuboid(-1.5f, -1.0f, -1.5f, 3.0f, 24.0f, 3.0f),
            ModelTransform.of(5.5f, -16.5f, 0.0f, 0.0f, 0.0f, 0.0f)
        );
        body.addChild("right_arm",
            ModelPartBuilder.create().uv(40, 16).mirrored().cuboid(-1.5f, -1.0f, -1.5f, 3.0f, 24.0f, 3.0f),
            ModelTransform.of(-5.5f, -16.5f, 0.0f, 0.0f, 0.0f, 0.0f)
        );

        root.addChild("left_leg",
            ModelPartBuilder.create().uv(0, 16).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 22.0f, 3.0f),
            ModelTransform.of(2.2f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        );
        root.addChild("right_leg",
            ModelPartBuilder.create().uv(0, 16).mirrored().cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 22.0f, 3.0f),
            ModelTransform.of(-2.2f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f)
        );

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(WatcherEntityRenderer.WatcherRenderState state) {
        super.setAngles(state);
        float age = state.age;
        float limbAngle = state.limbSwingAnimationProgress;
        float limbDist = state.limbSwingAmplitude;

        this.head.yaw = state.relativeHeadYaw * MathHelper.RADIANS_PER_DEGREE;
        this.head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE;

        float breathe = MathHelper.sin(age * 0.08f) * 0.04f;
        this.body.pitch = 0.12f + breathe;

        switch (state.animState) {
            case 3 -> {
                float snapAngle = (MathHelper.sin(age * 0.15f) > 0.3f) ? 0.42f : -0.35f;
                float jitter = MathHelper.sin(age * 1.9f) * 0.06f;
                this.head.roll = snapAngle + jitter;
                this.body.pitch = 0.22f;
                this.leftArm.roll = -0.15f + jitter;
                this.rightArm.roll = 0.15f - jitter;
                this.leftLeg.pitch = 0.0f;
                this.rightLeg.pitch = 0.0f;
            }
            case 2 -> {
                this.body.pitch = 0.48f;
                this.head.pitch -= 0.35f;
                this.head.roll = MathHelper.sin(age * 0.7f) * 0.25f;
                this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.9f) * 1.3f * limbDist;
                this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.9f + MathHelper.PI) * 1.3f * limbDist;
                this.leftArm.pitch = -0.6f + MathHelper.cos(limbAngle * 0.9f + MathHelper.PI) * 1.1f * limbDist;
                this.rightArm.pitch = -0.6f + MathHelper.cos(limbAngle * 0.9f) * 1.1f * limbDist;
            }
            case 1 -> {
                this.head.roll = 0.18f + MathHelper.sin(age * 0.06f) * 0.08f;
                this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.85f * limbDist;
                this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + MathHelper.PI) * 0.85f * limbDist;
                this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6662f + MathHelper.PI) * 0.5f * limbDist;
                this.rightArm.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.5f * limbDist;
                this.leftArm.roll = -0.08f + breathe;
                this.rightArm.roll = 0.08f - breathe;
            }
            default -> {
                this.head.roll = MathHelper.sin(age * 0.04f) * 0.24f;
                this.leftArm.roll = -0.06f + breathe;
                this.rightArm.roll = 0.06f - breathe;
                this.leftLeg.pitch = 0.0f;
                this.rightLeg.pitch = 0.0f;
            }
        }
    }
}
```[cite: 35]

Update those six files in your repository (`HAISEN-HORROR-MOD`) and push to trigger the GitHub Actions build[cite: 23]. If `:compileJava` or `:remapJar` reports any remaining symbol mismatch, paste the new build log here.
