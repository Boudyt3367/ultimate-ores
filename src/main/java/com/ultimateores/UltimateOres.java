package com.ultimateores;

import com.ultimateores.registry.ModBlocks;
import com.ultimateores.registry.ModEntities;
import com.ultimateores.registry.ModItems;
import com.ultimateores.registry.ModSounds;
import com.ultimateores.registry.ModTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(UltimateOres.MOD_ID)
public class UltimateOres {
    public static final String MOD_ID = "ultimateores";

    public UltimateOres() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModTabs.TABS.register(bus);
    }
}
