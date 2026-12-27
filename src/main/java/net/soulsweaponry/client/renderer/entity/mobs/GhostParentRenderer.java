package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.RemnantModel;
import net.soulsweaponry.entity.mobs.Remnant;

public class GhostParentRenderer<T extends Remnant, M extends RemnantModel<T>> extends HumanoidMobRenderer<T, M> {

    public GhostParentRenderer(Context ctx, M model, M legsArmorModel, M bodyArmorModel) {
        super(ctx, model, 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, legsArmorModel, bodyArmorModel, ctx.getModelManager()));
    }

    public ResourceLocation getTexture(Remnant entity) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/remnant.png");
    }
}
