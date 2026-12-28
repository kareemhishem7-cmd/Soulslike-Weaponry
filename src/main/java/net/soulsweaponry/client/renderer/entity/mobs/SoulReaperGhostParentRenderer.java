package net.soulsweaponry.client.renderer.entity.mobs;

import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.soulsweaponry.client.model.entity.mobs.SoulReaperGhostModel;
import net.soulsweaponry.entity.mobs.SoulReaperGhost;

public abstract class SoulReaperGhostParentRenderer<T extends SoulReaperGhost, M extends SoulReaperGhostModel<HumanoidRenderState>> extends HumanoidMobRenderer<T, HumanoidRenderState, M> {

    public SoulReaperGhostParentRenderer(Context ctx, M model, M legsArmorModel, M bodyArmorModel) {
        super(ctx, model, 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, new ArmorModelSet<>(bodyArmorModel, bodyArmorModel, legsArmorModel, bodyArmorModel), ctx.getEquipmentRenderer()));
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }
}
