package com.ultimateores.registry;

import com.ultimateores.UltimateOres;
import com.ultimateores.material.OreMaterial;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, UltimateOres.MOD_ID);

    public static final Map<OreMaterial, RegistryObject<Block>> ORES = new EnumMap<>(OreMaterial.class);
    public static final Map<OreMaterial, RegistryObject<Block>> DEEPSLATE_ORES = new EnumMap<>(OreMaterial.class);

    static {
        for (OreMaterial material : OreMaterial.values()) {
            ORES.put(material, ore(material.id() + "_ore", material, false));
            DEEPSLATE_ORES.put(material, ore("deepslate_" + material.id() + "_ore", material, true));
        }
    }

    private static RegistryObject<Block> ore(String name, OreMaterial material, boolean deepslate) {
        // Gem ores give experience when mined. Metal ores give it when smelted, like iron.
        return BLOCKS.register(name, () -> new DropExperienceBlock(
                BlockBehaviour.Properties.copy(deepslate ? Blocks.DEEPSLATE_DIAMOND_ORE : Blocks.DIAMOND_ORE),
                material.isMetal() ? ConstantInt.of(0) : UniformInt.of(2, 6)));
    }

    private ModBlocks() {
    }
}
