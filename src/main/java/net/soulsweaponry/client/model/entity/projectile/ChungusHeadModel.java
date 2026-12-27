package net.soulsweaponry.client.model.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.item.PrimedTnt;

public class ChungusHeadModel extends EntityModel<PrimedTnt> {

    private final ModelPart main;

    public ChungusHeadModel(ModelPart root) {
        this.main = root.getChild("main");
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        PartDefinition main = modelPartData.addOrReplaceChild("main", CubeListBuilder.create().texOffs(2, 0).addBox(1.0F, -12.3333F, -0.6667F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.5F))
                .texOffs(3, 0).addBox(-3.0F, -12.3333F, -0.6667F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.5F))
                .texOffs(0, 0).addBox(-4.0F, -4.3333F, -3.6667F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 15.8333F, -0.3333F));
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void setAngles(PrimedTnt entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertexConsumer, int light, int overlay, int color) {
        main.render(matrices, vertexConsumer, light, overlay, color);
    }
}
