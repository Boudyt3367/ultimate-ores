package com.ultimateores.entity;

import com.ultimateores.ability.Targets;
import com.ultimateores.registry.ModEntities;
import com.ultimateores.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class IceShardEntity extends ThrowableItemProjectile {
    public IceShardEntity(EntityType<? extends IceShardEntity> type, Level level) {
        super(type, level);
    }

    public IceShardEntity(Level level, LivingEntity owner) {
        super(ModEntities.ICE_SHARD.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.PRISMARINE_SHARD;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 2, 0.05, 0.05, 0.05, 0.0);
            if (tickCount > 60) {
                discard();
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && Targets.canHit(getOwner(), target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide && result.getEntity() instanceof LivingEntity target
                && target.hurt(damageSources().thrown(this, getOwner()), 6.0F)) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), getOwner());
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 30, 0.3, 0.3, 0.3, 0.08);
            server.playSound(null, getX(), getY(), getZ(), ModSounds.ICE_HIT.get(), SoundSource.PLAYERS, 1.0F, 1.2F);
            discard();
        }
    }
}
