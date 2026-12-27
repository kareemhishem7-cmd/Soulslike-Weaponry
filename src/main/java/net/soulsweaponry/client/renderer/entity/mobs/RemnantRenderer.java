package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.RemnantModel;
import net.soulsweaponry.client.registry.EntityModelLayerModRegistry;
import net.soulsweaponry.entity.mobs.Remnant;
import org.jetbrains.annotations.Nullable;

public class RemnantRenderer extends GhostParentRenderer<Remnant, RemnantModel<Remnant>>{
    
    public RemnantRenderer(Context context) {
        super(context, new RemnantModel<>(context.bakeLayer(EntityModelLayerModRegistry.REMNANT_LAYER)), new RemnantModel<>(context.bakeLayer(EntityModelLayerModRegistry.REMNANT_INNER_ARMOR)), new RemnantModel<>(context.bakeLayer(EntityModelLayerModRegistry.REMNANT_OUTER_ARMOR)));
        this.shadowRadius = 0.7f;
    }

    public ResourceLocation getTexture(Remnant remnant) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/remnant_merged.png");
    }

    @Nullable
    @Override
    protected RenderType getRenderLayer(Remnant entity, boolean showBody, boolean translucent, boolean showOutline) {
        return super.getRenderType(entity, showBody, true, showOutline);
    }
}
