package com.ultimateores.client;

import com.ultimateores.UltimateOres;
import com.ultimateores.material.OreMaterial;
import com.ultimateores.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltimateOres.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ICE_SHARD.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.MAGIC_BOLT.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (OreMaterial material : OreMaterial.values()) {
            event.registerLayerDefinition(ArmorModels.layer(material), () -> ArmorModels.create(material));
        }
    }

    @SubscribeEvent
    public static void clearModels(EntityRenderersEvent.AddLayers event) {
        ArmorModels.clearCache();
    }

    private ClientEvents() {
    }
}
