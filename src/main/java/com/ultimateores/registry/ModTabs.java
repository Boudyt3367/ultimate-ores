package com.ultimateores.registry;

import com.ultimateores.UltimateOres;
import com.ultimateores.material.OreMaterial;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UltimateOres.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.ultimateores"))
            .icon(() -> new ItemStack(ModItems.MATERIALS.get(OreMaterial.RUBY).get()))
            .displayItems((parameters, output) -> ModItems.TAB_ITEMS.forEach(item -> output.accept(item.get())))
            .build());

    private ModTabs() {
    }
}
