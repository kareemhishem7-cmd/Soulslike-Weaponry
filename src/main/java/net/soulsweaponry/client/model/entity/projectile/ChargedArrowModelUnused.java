package net.soulsweaponry.client.model.entity.projectile;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.soulsweaponry.entity.projectile.arrow.ChargedArrow;

public class ChargedArrowModelUnused extends EntityModel<ChargedArrow>{
    
    private final ModelPart base;

    public ChargedArrowModelUnused(ModelPart modelPart) {
        this.base = modelPart;
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("1", CubeListBuilder.create().texOffs(0,0).addBox(-1.0F, 0.0F, -6.0F, 1.0F, 1.0F, 8.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("2", CubeListBuilder.create().texOffs(10,0).addBox(-1.0F, -2.0F, 0.0F, 1.0F, 1.0F, 2.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("3", CubeListBuilder.create().texOffs(10,0).addBox(-3.0F, 0.0F, 0.0F, 1.0F, 1.0F, 2.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("4", CubeListBuilder.create().texOffs(10,0).addBox(-1.0F, 2.0F, 0.0F, 1.0F, 1.0F, 2.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("5", CubeListBuilder.create().texOffs(10,0).addBox(1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 2.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("6", CubeListBuilder.create().texOffs(0,9).addBox(-3.0F, 0.0F, -1.0F, 5.0F, 1.0F, 1.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("7", CubeListBuilder.create().texOffs(0,0).addBox(-1.0F, -2.0F, -1.0F, 1.0F, 5.0F, 1.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(10,3).addBox(-1.0F, 1F, 1F, 1.0F, 2.0F, 2.0F, false), PartPose.rotation(-0.7854F, 0.0F, 0.0F));
        return LayerDefinition.create(modelData, 16, 16); //-6
    }

    @Override
    public void setAngles(ChargedArrow entity, float limbAngle, float limbDistance,
            float animationProgress, float headYaw, float headPitch) {
        
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        ImmutableList.of(this.base).forEach((modelRenderer) -> {
            modelRenderer.render(matrices, vertices, light, overlay, color);
        });
    }
}
