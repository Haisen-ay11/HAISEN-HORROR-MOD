package com.cinema.hollowsignal.registry;

import com.cinema.hollowsignal.HollowSignalMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    public static final SoundEvent STATIC_WHISPER = registerSound("static_whisper");
    public static final SoundEvent HEARTBEAT_RISER = registerSound("heartbeat_riser");
    public static final SoundEvent JUMPSCARE_STINGER = registerSound("jumpscare_stinger");
    public static final SoundEvent RADIO_TRANSMISSION = registerSound("radio_transmission");

    private static SoundEvent registerSound(String name) {
        Identifier id = Identifier.of(HollowSignalMod.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void register() {}
}
