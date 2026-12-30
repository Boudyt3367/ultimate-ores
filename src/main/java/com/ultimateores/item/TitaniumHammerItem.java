package com.ultimateores.item;

import com.ultimateores.ability.Targets;
import com.ultimateores.registry.ModSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.state.BlockState;

/** Ground shockwave. The player has to stand on the ground. */
public class TitaniumHammerItem extends AbilityWeaponItem {
    private static final double RADIUS = 6.0;

    public TitaniumHammerItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    protected int activate(ServerLevel level, ServerPlayer player) {
        if (!player.onGround()) {
            return 0;
        }
        for (LivingEntity target : Targets.visibleIn(player, player.getBoundingBox().inflate(RADIUS, 1.5, RADIUS))) {
            if (player.distanceTo(target) <= RADIUS
                    && target.hurt(player.damageSources().playerAttack(player), 6.0F)) {
                target.knockback(1.8, player.getX() - target.getX(), player.getZ() - target.getZ());
                double resistance = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                double lift = 0.3 * Math.max(0.0, 1.0 - resistance);
                target.setDeltaMovement(target.getDeltaMovement().add(0.0, lift, 0.0));
                target.hurtMarked = true;
            }
        }
        BlockState ground = level.getBlockState(player.blockPosition().below());
        if (!ground.isAir()) {
            BlockParticleOption debris = new BlockParticleOption(ParticleTypes.BLOCK, ground);
            for (double radius = 1.5; radius <= RADIUS; radius += 1.5) {
                ring(level, player, debris, radius, 24);
            }
        }
        ring(level, player, ParticleTypes.CLOUD, 2.0, 24);
        sound(level, player, ModSounds.SHOCKWAVE.get(), 0.8F);
        return 160;
    }
}
