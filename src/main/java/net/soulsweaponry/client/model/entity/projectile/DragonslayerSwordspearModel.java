package net.soulsweaponry.client.model.entity.projectile;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class DragonslayerSwordspearModel extends EntityModel<EntityRenderState> {

    public DragonslayerSwordspearModel(ModelPart modelPart) {
        super(modelPart);
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -4F, -1.0F, 3.0F, 8.0F, 1.0F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("sword_top", CubeListBuilder.create().texOffs(2, 0).addBox(2.1F, -3.5F, -0.95F, 2.1F, 2.1F, 0.9F), PartPose.rotation(0.0F, 0.0F, -0.7854F));

        modelPartData.addOrReplaceChild("middle", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, 5.0F, -1F, 7.0F, 1.0F, 1.0F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 0).mirror(true).addBox(-6.75F, 1.25F, -1.1F, 4.1F, 1.0F, 1.2F), PartPose.rotation(0.0F, 0.0F, -0.7854F));
        modelPartData.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 0).addBox(3.3F, 0.6F, -1.1F, 4.1F, 1.0F, 1.2F), PartPose.rotation(0.0F, 0.0F, 0.7854F));

        modelPartData.addOrReplaceChild("middle_detail", CubeListBuilder.create().texOffs(11, 11).addBox(-0.1F, 4.9F, -1.1F, 1.2F, 1.2F, 1.2F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("sword_detail1", CubeListBuilder.create().texOffs(5, 11).addBox(-0.5F, 0F, -1.1F, 0.5F, 3F, 1.2F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("sword_detail2", CubeListBuilder.create().texOffs(5, 11).addBox(1F, 0F, -1.1F, 0.5F, 3F, 1.2F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("sword_detail3", CubeListBuilder.create().texOffs(5, 11).addBox(0.25F, -3F, -1.1F, 0.5F, 3F, 1.2F), PartPose.ZERO);

        modelPartData.addOrReplaceChild("main_handle", CubeListBuilder.create().texOffs(12, 0).addBox(0.0F, 5F, -1.0F, 1.0F, 16.0F, 1.0F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("bot_part", CubeListBuilder.create().texOffs(11, 11).addBox(-0.1F, 20.2F, -1.1F, 1.2F, 1.0F, 1.2F), PartPose.ZERO);

        modelPartData.addOrReplaceChild("holding_handle", CubeListBuilder.create().texOffs(9, 6).addBox(-0.1F, 10F, -1.1F, 1.2F, 2.0F, 1.2F), PartPose.ZERO);

        modelPartData.addOrReplaceChild("detail_1", CubeListBuilder.create().texOffs(0, 9).addBox(-0.1F, 7F, -1.1F, 1.2F, 0.5F, 1.2F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("detail_2", CubeListBuilder.create().texOffs(0, 9).addBox(-0.1F, 14F, -1.1F, 1.2F, 0.5F, 1.2F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("detail_3", CubeListBuilder.create().texOffs(0, 9).addBox(-0.1F, 16F, -1.1F, 1.2F, 0.5F, 1.2F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("detail_4", CubeListBuilder.create().texOffs(0, 9).addBox(-0.1F, 18F, -1.1F, 1.2F, 0.5F, 1.2F), PartPose.ZERO);

        return LayerDefinition.create(modelData, 16, 16);
    }
}
