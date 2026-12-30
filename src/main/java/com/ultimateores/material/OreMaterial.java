package com.ultimateores.material;

import com.ultimateores.UltimateOres;
import com.ultimateores.registry.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

/** All stats of the five materials. Each value is both an armor material and the owner of a tool tier. */
public enum OreMaterial implements ArmorMaterial {
    // name, item, durability factor, helmet, chest, legs, boots, toughness, knockback, enchant, tool uses, tool damage, level
    RUBY("ruby", "ruby", 30, 3, 7, 6, 3, 1.0F, 0.0F, 12, 1200, 3.0F, 3),
    SAPPHIRE("sapphire", "sapphire", 28, 3, 7, 5, 3, 1.0F, 0.0F, 16, 1100, 3.0F, 3),
    AMETHYST("amethyst", "amethyst_gem", 32, 2, 7, 5, 3, 1.5F, 0.0F, 22, 1300, 3.0F, 3),
    TITANIUM("titanium", "titanium_ingot", 40, 3, 8, 6, 3, 3.0F, 0.05F, 10, 1900, 4.0F, 3),
    MYTHRIL("mythril", "mythril_ingot", 38, 4, 8, 6, 3, 2.5F, 0.0F, 20, 1800, 4.0F, 4);

    private final String id;
    private final String itemId;
    private final int durabilityFactor;
    private final int helmet;
    private final int chest;
    private final int legs;
    private final int boots;
    private final float toughness;
    private final float knockbackResistance;
    private final int enchantability;
    private final Tier tier;

    OreMaterial(String id, String itemId, int durabilityFactor, int helmet, int chest, int legs, int boots,
                float toughness, float knockbackResistance, int enchantability, int uses, float damageBonus, int level) {
        this.id = id;
        this.itemId = itemId;
        this.durabilityFactor = durabilityFactor;
        this.helmet = helmet;
        this.chest = chest;
        this.legs = legs;
        this.boots = boots;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.enchantability = enchantability;
        this.tier = new ForgeTier(level, uses, 8.0F, damageBonus, enchantability,
                BlockTags.NEEDS_DIAMOND_TOOL, this::getRepairIngredient);
    }

    public String id() {
        return id;
    }

    /** Registry path of the gem or ingot. */
    public String itemId() {
        return itemId;
    }

    public boolean isMetal() {
        return this == TITANIUM || this == MYTHRIL;
    }

    public Tier tier() {
        return tier;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        int base = switch (type) {
            case HELMET -> 11;
            case CHESTPLATE -> 16;
            case LEGGINGS -> 15;
            case BOOTS -> 13;
        };
        return base * durabilityFactor;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> helmet;
            case CHESTPLATE -> chest;
            case LEGGINGS -> legs;
            case BOOTS -> boots;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return enchantability;
    }

    @Override
    public SoundEvent getEquipSound() {
        return isMetal() ? SoundEvents.ARMOR_EQUIP_NETHERITE : SoundEvents.ARMOR_EQUIP_DIAMOND;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ModItems.MATERIALS.get(this).get());
    }

    /** The namespace makes the game load textures/models/armor from this mod. */
    @Override
    public String getName() {
        return UltimateOres.MOD_ID + ":" + id;
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return knockbackResistance;
    }
}
