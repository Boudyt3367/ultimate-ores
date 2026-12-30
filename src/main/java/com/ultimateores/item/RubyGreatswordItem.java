package com.ultimateores.item;

import com.ultimateores.ability.Targets;
import com.ultimateores.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Tier;

/** Fire burst around the player. Does not break blocks or start block fires. */
public class RubyGreatswordItem extends AbilityWeaponItem {
    private static final double RADIUS = 5.0;

    public RubyGreatswordItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    protected int activate(ServerLevel level, ServerPlayer player) {
        for (LivingEntity target : Targets.visibleIn(player, player.getBoundingBox().inflate(RADIUS, 2.0, RADIUS))) {
            if (player.distanceTo(target) <= RADIUS
                    && target.hurt(player.damageSources().playerAttack(player), 7.0F)) {
                target.setSecondsOnFire(4);
            }
        }
        for (double radius = 1.5; radius <= RADIUS; radius += 1.75) {
            ring(level, player, ParticleTypes.FLAME, radius, 32);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 1.0, player.getZ(),
                6, 1.5, 0.3, 1.5, 0.0);
        sound(level, player, ModSounds.FIRE_BURST.get(), 1.0F);
        return 200;
    }
}
