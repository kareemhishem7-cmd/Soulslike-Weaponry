package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.Moonknight;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import com.geckolib.model.data.EntityModelData;

public class MoonknightModel extends GeoModel<Moonknight> {

    @Override
    public Identifier getAnimationResource(Moonknight animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/moonknight.animation.json");
    }

    @Override
    public Identifier getModelResource(Moonknight object) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/moonknight.geo.json");
    }

    @Override
    public Identifier getTextureResource(Moonknight object) {
        String phase = object.isPhaseTwo() || object.initiatedPhaseTwo() ? "phase_2" : "phase_1";
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/moonknight/moonknight_" + phase + ".png");
    }

    @Override
    public void setCustomAnimations(Moonknight animatable, long instanceId, AnimationTest<Moonknight> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        GeoBone head = getAnimationProcessor().getBone("head");

        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

            head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
            head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
        }
    }
}
