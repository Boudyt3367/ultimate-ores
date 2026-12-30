package com.ultimateores.entity;

import com.ultimateores.ability.Targets;
import com.ultimateores.registry.ModEntities;
import com.ultimateores.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Straight-flying magic. The charged version damages everything near the impact. */
public class MagicBoltEntity extends ThrowableItemProjectile {
    private boolean charged;

    public MagicBoltEntity(EntityType<? extends MagicBoltEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public MagicBoltEntity(Level level, LivingEntity owner, boolean charged) {
        super(ModEntities.MAGIC_BOLT.get(), owner, level);
        this.charged = charged;
        setNoGravity(true);
        if (charged) {
            setItem(new ItemStack(Items.AMETHYST_CLUSTER));
        }
    }

    @Override
    protected Item getDefaultItem() {
        return Items.AMETHYST_SHARD;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.WITCH, getX(), getY(), getZ(), charged ? 8 : 2, 0.1, 0.1, 0.1, 0.0);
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
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        Vec3 impact = result.getLocation();
        Entity owner = getOwner();
        if (charged) {
            for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(3.5),
                    entity -> Targets.canHit(owner, entity))) {
                target.hurt(damageSources().indirectMagic(this, owner), 10.0F);
            }
            server.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 8, 1.5, 1.0, 1.5, 0.0);
            server.sendParticles(ParticleTypes.DRAGON_BREATH, impact.x, impact.y, impact.z, 80, 1.5, 1.0, 1.5, 0.05);
            server.playSound(null, impact.x, impact.y, impact.z, ModSounds.MAGIC_BLAST.get(),
                    SoundSource.PLAYERS, 1.0F, 0.8F);
        } else {
            if (result instanceof EntityHitResult hit) {
                hit.getEntity().hurt(damageSources().indirectMagic(this, owner), 5.0F);
            }
            server.sendParticles(ParticleTypes.WITCH, impact.x, impact.y, impact.z, 20, 0.3, 0.3, 0.3, 0.1);
        }
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Charged", charged);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        charged = tag.getBoolean("Charged");
    }
}
