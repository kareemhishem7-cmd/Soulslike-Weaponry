package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.RemnantModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.mobs.Remnant;
import org.jetbrains.annotations.Nullable;

public class RemnantRenderer extends GhostParentRenderer<Remnant, RemnantModel<RemnantModel.State>> {

    public RemnantRenderer(Context context) {
        super(context,
                new RemnantModel<>(context.bakeLayer(EntityModelLayerModRegistry.REMNANT_LAYER)),
                new RemnantModel<>(context.bakeLayer(EntityModelLayerModRegistry.REMNANT_INNER_ARMOR)),
                new RemnantModel<>(context.bakeLayer(EntityModelLayerModRegistry.REMNANT_OUTER_ARMOR)));
        this.shadowRadius = 0.7f;
    }

    @Override
    public Identifier getTextureLocation(RemnantModel.State state) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/remnant_merged.png");
    }

    @Nullable
    @Override
    protected RenderType getRenderType(RemnantModel.State state, boolean showBody, boolean translucent, boolean showOutline) {
        return super.getRenderType(state, showBody, true, showOutline);
    }
}
