package com.ultimateores.item;

import com.ultimateores.client.ArmorModels;
import com.ultimateores.material.OreMaterial;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SetArmorItem extends ArmorItem {
    private final OreMaterial oreMaterial;

    public SetArmorItem(OreMaterial material, Type type, Properties properties) {
        super(material, type, properties);
        this.oreMaterial = material;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultimateores.set_bonus").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.ultimateores.set." + oreMaterial.id())
                .withStyle(ChatFormatting.GRAY));
    }

    /** Only called on the client. Gives each set its own 3D shape. */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                                   EquipmentSlot slot, HumanoidModel<?> original) {
                return ArmorModels.get(oreMaterial, slot, original);
            }
        });
    }
}
