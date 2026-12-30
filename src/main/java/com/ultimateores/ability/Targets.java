package com.ultimateores.ability;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/** Decides what abilities may hit, so they never hurt the user, teammates or the user's pets. */
public final class Targets {
    public static boolean canHit(Entity attacker, Entity target) {
        if (!(target instanceof LivingEntity living) || !living.isAlive() || target == attacker
                || target instanceof ArmorStand || target.isSpectator()) {
            return false;
        }
        if (attacker == null) {
            return true;
        }
        if (attacker.isAlliedTo(target)) {
            return false;
        }
        if (target instanceof OwnableEntity pet && attacker.getUUID().equals(pet.getOwnerUUID())) {
            return false;
        }
        // Respects team friendly fire.
        if (attacker instanceof Player player && target instanceof Player other) {
            // On servers this also covers the PvP setting.
            return player.canHarmPlayer(other);
        }
        return true;
    }

    /** Valid targets inside the box that the player can see (no hitting through walls). */
    public static List<LivingEntity> visibleIn(Player player, AABB box) {
        return player.level().getEntitiesOfClass(LivingEntity.class, box,
                target -> canHit(player, target) && player.hasLineOfSight(target));
    }

    private Targets() {
    }
}
