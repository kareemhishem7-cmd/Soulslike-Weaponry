package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.MoonveilWave;
import software.bernie.geckolib.model.GeoModel;

public class MoonveilWaveModel extends GeoModel<MoonveilWave> {

    @Override
    public ResourceLocation getAnimationResource(MoonveilWave animatable) {
        return null;
    }

    @Override
    public ResourceLocation getModelResource(MoonveilWave object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/moonlight_projectile_big.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MoonveilWave object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/" + object.getTextureId() + ".png");
    }
}
