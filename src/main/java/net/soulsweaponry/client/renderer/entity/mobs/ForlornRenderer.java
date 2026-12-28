package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.ForlornModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.mobs.Forlorn;

public class ForlornRenderer extends ForlornParentRenderer<Forlorn, ForlornModel<ForlornModel.State>> {

    public ForlornRenderer(Context context) {
        super(context,
                new ForlornModel<>(context.bakeLayer(EntityModelLayerModRegistry.FORLORN_LAYER)),
                new ForlornModel<>(context.bakeLayer(EntityModelLayerModRegistry.FORLORN_INNER_ARMOR)),
                new ForlornModel<>(context.bakeLayer(EntityModelLayerModRegistry.FORLORN_OUTER_ARMOR)));
        this.shadowRadius = 0.7f;
    }

    @Override
    public Identifier getTextureLocation(ForlornModel.State state) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/dark_sorcerer.png");
    }
}
