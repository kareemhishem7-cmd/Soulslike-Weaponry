package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.entity.projectile.noclip.MoltenMetal;
import software.bernie.geckolib.model.GeoModel;

public class MoltenMetalModel extends GeoModel<MoltenMetal> {

    @Override
    public ResourceLocation getModelResource(MoltenMetal moltenMetal) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "geo/entity/molten_metal.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MoltenMetal moltenMetal) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/molten_metal.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MoltenMetal moltenMetal) {
        return null;
    }
}
