package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.DarkSorcererModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.mobs.DarkSorcerer;

public class DarkSorcererRenderer extends DarkSorcererParentRenderer<DarkSorcerer, DarkSorcererModel<DarkSorcererModel.State>> {

    public DarkSorcererRenderer(Context context) {
        super(context,
                new DarkSorcererModel<>(context.bakeLayer(EntityModelLayerModRegistry.DARK_SORCERER_LAYER)),
                new DarkSorcererModel<>(context.bakeLayer(EntityModelLayerModRegistry.DARK_SORCERER_INNER_ARMOR)),
                new DarkSorcererModel<>(context.bakeLayer(EntityModelLayerModRegistry.DARK_SORCERER_OUTER_ARMOR)));
    }

    @Override
    public Identifier getTextureLocation(DarkSorcererModel.State state) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/dark_sorcerer_merged.png");
    }
}
