package com.ultimateores.event;

import com.ultimateores.UltimateOres;
import com.ultimateores.ability.Cooldowns;
import com.ultimateores.material.OreMaterial;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Armor set bonuses and cooldown restoring. */
@Mod.EventBusSubscriber(modid = UltimateOres.MOD_ID)
public final class CommonEvents {
    // Fixed ids, so a bonus can never be added twice.
    private static final UUID DAMAGE_ID = UUID.fromString("7a1d5f0e-2b7c-4c59-9f4e-0d6f8a4b1c01");
    private static final UUID SPEED_ID = UUID.fromString("7a1d5f0e-2b7c-4c59-9f4e-0d6f8a4b1c02");
    private static final UUID KNOCKBACK_ID = UUID.fromString("7a1d5f0e-2b7c-4c59-9f4e-0d6f8a4b1c03");

    private static boolean wearsFullSet(LivingEntity entity, OreMaterial material) {
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(entity.getItemBySlot(slot).getItem() instanceof ArmorItem armor) || armor.getMaterial() != material) {
                return false;
            }
        }
        return true;
    }

    private static void setBonus(Player player, Attribute attribute, UUID id, double amount,
                                 AttributeModifier.Operation operation, boolean active) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        boolean present = instance.getModifier(id) != null;
        if (active && !present) {
            instance.addTransientModifier(new AttributeModifier(id, "Ultimate Ores set bonus", amount, operation));
        } else if (!active && present) {
            instance.removeModifier(id);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side.isClient()) {
            return;
        }
        Player player = event.player;
        setBonus(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID, 3.0,
                AttributeModifier.Operation.ADDITION, wearsFullSet(player, OreMaterial.RUBY));
        setBonus(player, Attributes.MOVEMENT_SPEED, SPEED_ID, 0.2,
                AttributeModifier.Operation.MULTIPLY_TOTAL, wearsFullSet(player, OreMaterial.SAPPHIRE));
        setBonus(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, 0.5,
                AttributeModifier.Operation.ADDITION, wearsFullSet(player, OreMaterial.TITANIUM));
        // Mythril: half a heart every 3 seconds.
        if (player.tickCount % 60 == 0 && player.isAlive() && player.getHealth() < player.getMaxHealth()
                && wearsFullSet(player, OreMaterial.MYTHRIL)) {
            player.heal(1.0F);
        }
    }

    /** Amethyst: 20% less damage, except from the void and /kill. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof Player player
                && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && wearsFullSet(player, OreMaterial.AMETHYST)) {
            event.setAmount(event.getAmount() * 0.8F);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        restore(event);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        restore(event);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        restore(event);
    }

    private static void restore(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Cooldowns.restore(player);
        }
    }

    private CommonEvents() {
    }
}
