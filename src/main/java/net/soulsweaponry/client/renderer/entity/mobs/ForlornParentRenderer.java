package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.ForlornModel;
import net.soulsweaponry.entity.mobs.Forlorn;

public class ForlornParentRenderer<T extends Forlorn, M extends ForlornModel<ForlornModel.State>> extends HumanoidMobRenderer<T, ForlornModel.State, M> {

    public ForlornParentRenderer(Context ctx, M model, M legsArmorModel, M bodyArmorModel) {
        super(ctx, model, 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new ArmorModelSet<>(bodyArmorModel, bodyArmorModel, legsArmorModel, bodyArmorModel), ctx.getEquipmentRenderer()));
    }

    @Override
    public ForlornModel.State createRenderState() {
        return new ForlornModel.State();
    }

    @Override
    public void extractRenderState(T entity, ForlornModel.State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.holdingCrossbow = entity.getMainHandItem().getItem() == Items.CROSSBOW;
    }

    @Override
    public Identifier getTextureLocation(ForlornModel.State state) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/forlorn_inner.png");
    }
}
