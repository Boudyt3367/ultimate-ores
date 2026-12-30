package com.ultimateores.registry;

import com.ultimateores.UltimateOres;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, UltimateOres.MOD_ID);

    public static final RegistryObject<SoundEvent> FIRE_BURST = sound("fire_burst");
    public static final RegistryObject<SoundEvent> ICE_THROW = sound("ice_throw");
    public static final RegistryObject<SoundEvent> ICE_HIT = sound("ice_hit");
    public static final RegistryObject<SoundEvent> MAGIC_CAST = sound("magic_cast");
    public static final RegistryObject<SoundEvent> MAGIC_BLAST = sound("magic_blast");
    public static final RegistryObject<SoundEvent> SHOCKWAVE = sound("shockwave");
    public static final RegistryObject<SoundEvent> DASH = sound("dash");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(UltimateOres.MOD_ID, name)));
    }

    private ModSounds() {
    }
}
