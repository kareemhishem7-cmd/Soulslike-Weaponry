package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.client.model.entity.mobs.DarkSorcererModel;
import net.soulsweaponry.entity.mobs.DarkSorcerer;

public class DarkSorcererParentRenderer<T extends DarkSorcerer, M extends DarkSorcererModel<DarkSorcererModel.State>> extends HumanoidMobRenderer<T, DarkSorcererModel.State, M> {

    public DarkSorcererParentRenderer(Context ctx, M model, M legsArmorModel, M bodyArmorModel) {
        super(ctx, model, 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new ArmorModelSet<>(bodyArmorModel, bodyArmorModel, legsArmorModel, bodyArmorModel), ctx.getEquipmentRenderer()));
    }

    @Override
    public DarkSorcererModel.State createRenderState() {
        return new DarkSorcererModel.State();
    }

    @Override
    public void extractRenderState(T entity, DarkSorcererModel.State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.beaming = entity.getBeaming();
    }

    @Override
    public Identifier getTextureLocation(DarkSorcererModel.State state) {
        return Identifier.fromNamespaceAndPath(SoulsWeaponry.ModId, "textures/entity/dark_sorcerer.png");
    }
}
