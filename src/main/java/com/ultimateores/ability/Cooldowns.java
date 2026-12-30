package com.ultimateores.ability;

import com.ultimateores.UltimateOres;
import com.ultimateores.item.AbilityWeaponItem;
import com.ultimateores.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Vanilla item cooldowns are forgotten on relog and death. The end time is therefore also saved on the
 * player (on the server only), which stops cooldown resetting.
 */
public final class Cooldowns {
    private static final String KEY = UltimateOres.MOD_ID + ":cooldowns";

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        CompoundTag cooldowns = persisted.getCompound(KEY);
        persisted.put(KEY, cooldowns);
        return cooldowns;
    }

    private static String key(Item item) {
        return String.valueOf(ForgeRegistries.ITEMS.getKey(item));
    }

    public static boolean isActive(ServerPlayer player, Item item) {
        return player.level().getGameTime() < data(player).getLong(key(item));
    }

    public static void start(ServerPlayer player, Item item, int ticks) {
        data(player).putLong(key(item), player.level().getGameTime() + ticks);
        player.getCooldowns().addCooldown(item, ticks);
    }

    /** Puts the visible cooldown back after login, respawn or a dimension change. */
    public static void restore(ServerPlayer player) {
        long now = player.level().getGameTime();
        for (RegistryObject<Item> entry : ModItems.TAB_ITEMS) {
            Item item = entry.get();
            if (item instanceof AbilityWeaponItem) {
                long left = data(player).getLong(key(item)) - now;
                if (left > 0) {
                    player.getCooldowns().addCooldown(item, (int) left);
                }
            }
        }
    }

    private Cooldowns() {
    }
}
