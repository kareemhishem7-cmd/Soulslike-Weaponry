package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.ForlornModel;
import net.soulsweaponry.entity.mobs.Forlorn;

public class ForlornParentRenderer<T extends Forlorn, M extends ForlornModel<T>> extends HumanoidMobRenderer<T, M> {

    public ForlornParentRenderer(Context ctx, M model, M legsArmorModel, M bodyArmorModel) {
        super(ctx, model, 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, legsArmorModel, bodyArmorModel, ctx.getModelManager()));
    }

    public ResourceLocation getTexture(T entity) {
        return ResourceLocation.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/forlorn_inner.png");
    }
}
