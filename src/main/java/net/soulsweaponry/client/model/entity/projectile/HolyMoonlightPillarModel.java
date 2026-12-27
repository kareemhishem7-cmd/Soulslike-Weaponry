package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.HolyMoonlightPillar;
import software.bernie.geckolib.model.GeoModel;

public class HolyMoonlightPillarModel extends GeoModel<HolyMoonlightPillar> {

    @Override
    public ResourceLocation getAnimationResource(HolyMoonlightPillar animatable) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "animations/entity/holy_moonlight_pillar.animation.json");
    }

    @Override
    public ResourceLocation getModelResource(HolyMoonlightPillar object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/holy_moonlight_pillar.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(HolyMoonlightPillar object) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/holy_moonlight_pillar.png");
    }
}
