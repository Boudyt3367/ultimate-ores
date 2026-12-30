package com.ultimateores.item;

import com.ultimateores.entity.IceShardEntity;
import com.ultimateores.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Tier;

public class SapphireSpearItem extends AbilityWeaponItem {
    public SapphireSpearItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    protected int activate(ServerLevel level, ServerPlayer player) {
        IceShardEntity shard = new IceShardEntity(level, player);
        shard.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.0F, 0.5F);
        level.addFreshEntity(shard);
        level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getEyeY(), player.getZ(),
                15, 0.4, 0.3, 0.4, 0.05);
        sound(level, player, ModSounds.ICE_THROW.get(), 1.2F);
        return 80;
    }
}
