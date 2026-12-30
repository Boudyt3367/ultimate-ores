package com.ultimateores.client;

import com.ultimateores.UltimateOres;
import com.ultimateores.material.OreMaterial;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Vanilla armor shape plus a helmet crest and shoulder plates that differ per material. Client only. */
public final class ArmorModels {
    private static final Map<OreMaterial, HumanoidModel<LivingEntity>> CACHE = new HashMap<>();

    public static ModelLayerLocation layer(OreMaterial material) {
        return new ModelLayerLocation(new ResourceLocation(UltimateOres.MOD_ID, material.id() + "_armor"), "main");
    }

    public static HumanoidModel<?> get(OreMaterial material, EquipmentSlot slot, HumanoidModel<?> original) {
        // Leggings and boots keep the vanilla shape (they also use a different inflation).
        if (slot != EquipmentSlot.HEAD && slot != EquipmentSlot.CHEST) {
            return original;
        }
        return CACHE.computeIfAbsent(material,
                key -> new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(layer(key))));
    }

    /** Models are re-baked after a resource reload. */
    public static void clearCache() {
        CACHE.clear();
    }

    public static LayerDefinition create(OreMaterial material) {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1.0F), 0.0F);
        PartDefinition root = mesh.getRoot();
        // The unused hat area of the texture (x 32-64, y 0-16) colors the extra pieces.
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition head = root.getChild("head");
        PartDefinition rightArm = root.getChild("right_arm");
        PartDefinition leftArm = root.getChild("left_arm");

        switch (material) {
            case RUBY -> { // two horns
                box(head, "horn_right", -6.0F, -12.0F, -1.0F, 2, 5, 2);
                box(head, "horn_left", 4.0F, -12.0F, -1.0F, 2, 5, 2);
            }
            case SAPPHIRE -> // tall front-to-back fin
                    box(head, "fin", -0.5F, -13.0F, -4.0F, 1, 4, 8);
            case AMETHYST -> { // three crystals
                box(head, "crystal_middle", -1.0F, -13.0F, -5.0F, 2, 4, 2);
                box(head, "crystal_right", -4.0F, -11.0F, -5.0F, 2, 2, 2);
                box(head, "crystal_left", 2.0F, -11.0F, -5.0F, 2, 2, 2);
            }
            case TITANIUM -> // heavy brow plate
                    box(head, "brow", -5.0F, -10.0F, -6.0F, 10, 2, 2);
            case MYTHRIL -> { // side wings
                box(head, "wing_right", -6.0F, -11.0F, -1.0F, 1, 5, 6);
                box(head, "wing_left", 5.0F, -11.0F, -1.0F, 1, 5, 6);
            }
        }
        int height = material == OreMaterial.TITANIUM ? 3 : 2;
        box(rightArm, "pauldron", -4.5F, -3.0F - height, -3.0F, 5, height, 6);
        box(leftArm, "pauldron", -0.5F, -3.0F - height, -3.0F, 5, height, 6);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static void box(PartDefinition parent, String name, float x, float y, float z, int w, int h, int d) {
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(32, 0).addBox(x, y, z, w, h, d), PartPose.ZERO);
    }

    private ArmorModels() {
    }
}
