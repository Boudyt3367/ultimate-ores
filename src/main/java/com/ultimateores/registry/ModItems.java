package com.ultimateores.registry;

import com.ultimateores.UltimateOres;
import com.ultimateores.item.AmethystStaffItem;
import com.ultimateores.item.MythrilBladeItem;
import com.ultimateores.item.RubyGreatswordItem;
import com.ultimateores.item.SapphireSpearItem;
import com.ultimateores.item.SetArmorItem;
import com.ultimateores.item.TitaniumHammerItem;
import com.ultimateores.material.OreMaterial;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, UltimateOres.MOD_ID);

    /** Every item in the order shown in the creative tab. */
    public static final List<RegistryObject<Item>> TAB_ITEMS = new ArrayList<>();
    public static final Map<OreMaterial, RegistryObject<Item>> MATERIALS = new EnumMap<>(OreMaterial.class);

    static {
        for (OreMaterial material : OreMaterial.values()) {
            add(material.id() + "_ore", () -> new BlockItem(ModBlocks.ORES.get(material).get(), new Item.Properties()));
            add("deepslate_" + material.id() + "_ore",
                    () -> new BlockItem(ModBlocks.DEEPSLATE_ORES.get(material).get(), new Item.Properties()));
        }
        for (OreMaterial material : OreMaterial.values()) {
            if (material.isMetal()) {
                add("raw_" + material.id(), () -> new Item(new Item.Properties()));
            }
            MATERIALS.put(material, add(material.itemId(), () -> new Item(new Item.Properties())));
        }
        for (OreMaterial material : OreMaterial.values()) {
            for (ArmorItem.Type type : ArmorItem.Type.values()) {
                add(material.id() + "_" + type.getName(),
                        () -> new SetArmorItem(material, type, new Item.Properties()));
            }
        }
        // Damage shown in game = 1 + tier bonus + modifier. Attacks per second = 4 + speed.
        for (OreMaterial material : OreMaterial.values()) {
            add(material.id() + "_sword",
                    () -> new SwordItem(material.tier(), 3, -2.4F, new Item.Properties()));
        }
        add("ruby_greatsword", () -> new RubyGreatswordItem(OreMaterial.RUBY.tier(), 6, -3.0F, new Item.Properties()));
        add("sapphire_spear", () -> new SapphireSpearItem(OreMaterial.SAPPHIRE.tier(), 3, -2.6F, new Item.Properties()));
        add("amethyst_staff", () -> new AmethystStaffItem(OreMaterial.AMETHYST.tier(), 0, -2.4F, new Item.Properties()));
        add("titanium_hammer", () -> new TitaniumHammerItem(OreMaterial.TITANIUM.tier(), 8, -3.4F, new Item.Properties()));
        add("mythril_blade", () -> new MythrilBladeItem(OreMaterial.MYTHRIL.tier(), 1, -1.8F, new Item.Properties()));
    }

    private static RegistryObject<Item> add(String name, Supplier<Item> supplier) {
        RegistryObject<Item> item = ITEMS.register(name, supplier);
        TAB_ITEMS.add(item);
        return item;
    }

    private ModItems() {
    }
}
