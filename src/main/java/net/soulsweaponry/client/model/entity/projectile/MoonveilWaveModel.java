package net.soulsweaponry.client.model.entity.projectile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.MoonveilWave;

public class MoonveilWaveModel extends GeoModel<MoonveilWave> {

    public static final DataTicket<String> TEXTURE_ID = DataTicket.create("soulsweapons_moonveil_texture", String.class);

    @Override
    public void addAdditionalStateData(MoonveilWave animatable, Object relatedObject, GeoRenderState renderState) {
        renderState.addGeckolibData(TEXTURE_ID, animatable.getTextureId());
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/moonveil_wave.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        String id = renderState.getOrDefaultGeckolibData(TEXTURE_ID, "moonveil_wave");
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/" + id + ".png");
    }

    @Override
    public Identifier getAnimationResource(MoonveilWave animatable) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/moonveil_wave.animation.json");
    }
}
