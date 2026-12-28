package net.soulsweaponry.client.model.entity.mobs;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.mobs.Moonknight;

public class MoonknightModel extends GeoModel<Moonknight> {

    public static final DataTicket<Boolean> IS_PHASE_TWO = DataTicket.create("soulsweapons_moonknight_phase2", Boolean.class);

    @Override
    public void addAdditionalStateData(Moonknight animatable, Object relatedObject, GeoRenderState renderState) {
        renderState.addGeckolibData(IS_PHASE_TWO, animatable.isPhaseTwo() || animatable.initiatedPhaseTwo());
    }

    @Override
    public Identifier getAnimationResource(Moonknight animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/moonknight.animation.json");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/moonknight.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        boolean phaseTwo = renderState.getOrDefaultGeckolibData(IS_PHASE_TWO, false);
        String phase = phaseTwo ? "phase_2" : "phase_1";
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/moonknight/moonknight_" + phase + ".png");
    }
}
