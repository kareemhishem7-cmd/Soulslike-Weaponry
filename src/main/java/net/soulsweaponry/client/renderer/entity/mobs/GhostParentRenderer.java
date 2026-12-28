package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.RemnantModel;
import net.soulsweaponry.entity.mobs.Remnant;

public class GhostParentRenderer<T extends Remnant, M extends RemnantModel<RemnantModel.State>> extends HumanoidMobRenderer<T, RemnantModel.State, M> {

    public GhostParentRenderer(Context ctx, M model, M legsArmorModel, M bodyArmorModel) {
        super(ctx, model, 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new ArmorModelSet<>(bodyArmorModel, bodyArmorModel, legsArmorModel, bodyArmorModel), ctx.getEquipmentRenderer()));
    }

    @Override
    public RemnantModel.State createRenderState() {
        return new RemnantModel.State();
    }

    @Override
    public void extractRenderState(T entity, RemnantModel.State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.aggressive = entity.isAggressive();
        state.emptyMainHand = entity.getMainHandItem().isEmpty();
    }

    @Override
    public Identifier getTextureLocation(RemnantModel.State state) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/remnant.png");
    }
}
