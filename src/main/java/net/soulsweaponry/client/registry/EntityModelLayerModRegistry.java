package net.soulsweaponry.client.registry;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.BigChungusModel;
import net.soulsweaponry.client.model.entity.projectile.ChungusHeadModel;
import net.soulsweaponry.client.model.entity.projectile.DragonslayerSwordspearModel;

public class EntityModelLayerModRegistry {

    private static final CubeDeformation HAT_DILATION = new CubeDeformation(0.5F);
    private static final CubeDeformation ARMOR_DILATION = new CubeDeformation(1.0F);

    public static final ModelLayerLocation BIG_CHUNGUS_LAYER = createMain("big_chungus");
    public static final ModelLayerLocation DRAGONSLAYER_SWORDSPEAR_LAYER = createMain("swordspear_entity");
    public static final ModelLayerLocation DARK_SORCERER_LAYER = createMain("dark_sorcerer");
    public static final ModelLayerLocation FORLORN_LAYER = createMain("forlorn");
    public static final ModelLayerLocation REMNANT_LAYER = createMain("remnant");
    public static final ModelLayerLocation SOUL_REAPER_GHOST_LAYER = createMain("soul_reaper_ghost");
    public static final ModelLayerLocation CHUNGUS_HEAD_LAYER = createMain("chungus_head");

    public static final ModelLayerLocation DARK_SORCERER_INNER_ARMOR = createInnerArmor("dark_sorcerer");
    public static final ModelLayerLocation FORLORN_INNER_ARMOR = createInnerArmor("forlorn");
    public static final ModelLayerLocation REMNANT_INNER_ARMOR = createInnerArmor("remnant");
    public static final ModelLayerLocation SOUL_REAPER_GHOST_INNER_ARMOR = createInnerArmor("soul_reaper_ghost");

    public static final ModelLayerLocation DARK_SORCERER_OUTER_ARMOR = createOuterArmor("dark_sorcerer");
    public static final ModelLayerLocation FORLORN_OUTER_ARMOR = createOuterArmor("forlorn");
    public static final ModelLayerLocation REMNANT_OUTER_ARMOR = createOuterArmor("remnant");
    public static final ModelLayerLocation SOUL_REAPER_GHOST_OUTER_ARMOR = createOuterArmor("soul_reaper_ghost");

    public static void initClient() {
        EntityModelLayerRegistry.registerModelLayer(DRAGONSLAYER_SWORDSPEAR_LAYER, DragonslayerSwordspearModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(BIG_CHUNGUS_LAYER, BigChungusModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(CHUNGUS_HEAD_LAYER, ChungusHeadModel::getTexturedModelData);

        registerBiped(DARK_SORCERER_LAYER);
        registerBiped(FORLORN_LAYER);
        registerBiped(REMNANT_LAYER);
        registerBiped(SOUL_REAPER_GHOST_LAYER);

        registerBipedInnerArmor(DARK_SORCERER_INNER_ARMOR);
        registerBipedInnerArmor(FORLORN_INNER_ARMOR);
        registerBipedInnerArmor(REMNANT_INNER_ARMOR);
        registerBipedInnerArmor(SOUL_REAPER_GHOST_INNER_ARMOR);

        registerBipedOuterArmor(DARK_SORCERER_OUTER_ARMOR);
        registerBipedOuterArmor(FORLORN_OUTER_ARMOR);
        registerBipedOuterArmor(REMNANT_OUTER_ARMOR);
        registerBipedOuterArmor(SOUL_REAPER_GHOST_OUTER_ARMOR);
    }

    private static ModelLayerLocation createOuterArmor(String id) {
        return create(id, "outer_armor");
    }

    private static ModelLayerLocation createInnerArmor(String id) {
        return create(id, "inner_armor");
    }

    private static ModelLayerLocation createMain(String id) {
        return create(id, "main");
    }

    private static ModelLayerLocation create(String id, String layer) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, id), layer);
    }

    private static void registerBiped(ModelLayerLocation layer) {
        EntityModelLayerRegistry.registerModelLayer(layer, () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
    }

    private static void registerBipedInnerArmor(ModelLayerLocation layer) {
        EntityModelLayerRegistry.registerModelLayer(layer, () -> LayerDefinition.create(HumanoidArmorModel.createBodyLayer(HAT_DILATION), 64, 32));
    }

    private static void registerBipedOuterArmor(ModelLayerLocation layer) {
        EntityModelLayerRegistry.registerModelLayer(layer, () -> LayerDefinition.create(HumanoidArmorModel.createBodyLayer(ARMOR_DILATION), 64, 32));
    }
}
