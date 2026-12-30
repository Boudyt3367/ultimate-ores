package com.ultimateores.item;

import com.ultimateores.ability.Cooldowns;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Shared right-click handling. Abilities run on the server only. */
public abstract class AbilityWeaponItem extends SwordItem {
    protected AbilityWeaponItem(Tier tier, int damage, float speed, Properties properties) {
        super(tier, damage, speed, properties);
    }

    /** Runs the ability and returns its cooldown in ticks, or 0 if it could not be used. */
    protected abstract int activate(ServerLevel level, ServerPlayer player);

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (Cooldowns.isActive(serverPlayer, this)) {
                return InteractionResultHolder.fail(stack);
            }
            int cooldown = activate(serverLevel, serverPlayer);
            if (cooldown <= 0) {
                return InteractionResultHolder.fail(stack);
            }
            Cooldowns.start(serverPlayer, this, cooldown);
            stack.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".ability").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(getDescriptionId() + ".cooldown").withStyle(ChatFormatting.DARK_AQUA));
    }

    protected static void sound(ServerLevel level, Player player, SoundEvent sound, float pitch) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, pitch);
    }

    protected static void ring(ServerLevel level, Player player, ParticleOptions particle, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points;
            level.sendParticles(particle, player.getX() + Math.cos(angle) * radius, player.getY() + 0.2,
                    player.getZ() + Math.sin(angle) * radius, 2, 0.1, 0.1, 0.1, 0.01);
        }
    }
}
