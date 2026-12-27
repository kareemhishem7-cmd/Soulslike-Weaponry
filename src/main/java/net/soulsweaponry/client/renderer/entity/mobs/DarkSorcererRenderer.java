package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.DarkSorcererModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.mobs.DarkSorcerer;

public class DarkSorcererRenderer extends DarkSorcererParentRenderer<DarkSorcerer, DarkSorcererModel<DarkSorcerer>>{

    public DarkSorcererRenderer(Context context) {
        super(context, new DarkSorcererModel<>(context.bakeLayer(EntityModelLayerModRegistry.DARK_SORCERER_LAYER)),
                new DarkSorcererModel<>(context.bakeLayer(EntityModelLayerModRegistry.DARK_SORCERER_INNER_ARMOR)), new DarkSorcererModel<>(context.bakeLayer(EntityModelLayerModRegistry.DARK_SORCERER_OUTER_ARMOR)));
    }

    @Override
    public ResourceLocation getTexture(DarkSorcerer remnant) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/dark_sorcerer_merged.png");
    }
}
