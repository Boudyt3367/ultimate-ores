package com.ultimateores.item;

import com.ultimateores.entity.MagicBoltEntity;
import com.ultimateores.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Tier;

/** Right-click: magic bolt. Sneak + right-click: large exploding orb. Both share one cooldown. */
public class AmethystStaffItem extends AbilityWeaponItem {
    public AmethystStaffItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    protected int activate(ServerLevel level, ServerPlayer player) {
        boolean charged = player.isShiftKeyDown();
        MagicBoltEntity bolt = new MagicBoltEntity(level, player, charged);
        bolt.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, charged ? 1.0F : 1.8F, 0.0F);
        level.addFreshEntity(bolt);
        ring(level, player, ParticleTypes.WITCH, 1.0, charged ? 24 : 8);
        sound(level, player, ModSounds.MAGIC_CAST.get(), charged ? 0.6F : 1.3F);
        return charged ? 300 : 30;
    }
}
