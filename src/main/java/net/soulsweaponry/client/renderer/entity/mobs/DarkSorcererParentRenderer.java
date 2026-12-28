package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.DarkSorcererModel;
import net.soulsweaponry.entity.mobs.DarkSorcerer;

public class DarkSorcererParentRenderer<T extends DarkSorcerer, M extends DarkSorcererModel<T>> extends HumanoidMobRenderer<T, M> {

    public DarkSorcererParentRenderer(Context ctx, M model, M legsArmorModel, M bodyArmorModel) {
        super(ctx, model, 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, legsArmorModel, bodyArmorModel, ctx.getModelManager()));
    }

    public Identifier getTexture(T entity) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/dark_sorcerer.png");
    }
}
