package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.Moonknight;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MoonknightModel extends GeoModel<Moonknight> {

    @Override
    public ResourceLocation getAnimationResource(Moonknight animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/moonknight.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(Moonknight object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/moonknight.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(Moonknight object) {
        String phase = object.isPhaseTwo() || object.initiatedPhaseTwo() ? "phase_2" : "phase_1";
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/moonknight/moonknight_" + phase + ".png");
    }

    @Override
    public void setCustomAnimations(Moonknight animatable, long instanceId, AnimationState<Moonknight> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        GeoBone head = getAnimationProcessor().getBone("head");

        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

            head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
            head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
        }
    }
}
