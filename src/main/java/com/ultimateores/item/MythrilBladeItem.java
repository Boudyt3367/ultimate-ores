package com.ultimateores.item;

import com.ultimateores.ability.Targets;
import com.ultimateores.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.phys.Vec3;

/** Forward dash that damages enemies along the path. */
public class MythrilBladeItem extends AbilityWeaponItem {
    public MythrilBladeItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    @Override
    protected int activate(ServerLevel level, ServerPlayer player) {
        if (player.isPassenger() || player.isFallFlying()) {
            return 0;
        }
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0E-4) {
            return 0; // looking straight up or down
        }
        Vec3 direction = flat.normalize();
        Vec3 path = direction.scale(6.0);
        for (LivingEntity target : Targets.visibleIn(player,
                player.getBoundingBox().expandTowards(path).inflate(0.75))) {
            target.hurt(player.damageSources().playerAttack(player), 6.0F);
        }
        player.setDeltaMovement(direction.x * 1.7, 0.25, direction.z * 1.7);
        player.hurtMarked = true; // sends the new velocity to the player's client
        for (double step = 0.0; step <= 6.0; step += 0.5) {
            level.sendParticles(ParticleTypes.END_ROD, player.getX() + direction.x * step, player.getY() + 1.0,
                    player.getZ() + direction.z * step, 2, 0.15, 0.2, 0.15, 0.01);
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + direction.x * 2.0, player.getY() + 1.0,
                player.getZ() + direction.z * 2.0, 3, 0.5, 0.1, 0.5, 0.0);
        sound(level, player, ModSounds.DASH.get(), 1.4F);
        return 100;
    }
}
