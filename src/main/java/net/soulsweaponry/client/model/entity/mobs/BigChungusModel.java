package net.soulsweaponry.client.model.entity.mobs;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

@Environment(EnvType.CLIENT)
public class BigChungusModel<S extends LivingEntityRenderState> extends EntityModel<S> {

    public BigChungusModel(ModelPart modelPart) {
        super(modelPart);
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("earRight", CubeListBuilder.create().texOffs(2, 0).addBox(1.0F, 0F, -1.0F, 2.0F, 7.0F, 1.0F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("earLeft", CubeListBuilder.create().texOffs(3, 0).addBox(-3.0F, 0F, -1.0F, 2.0F, 7.0F, 1.0F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("feetRight", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 23F, -3.0F, 2.0F, 1.0F, 6.0F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("feetLeft", CubeListBuilder.create().texOffs(32, 0).addBox(2.0F, 23F, -3.0F, 2.0F, 1.0F, 6.0F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 19).addBox(-6.0F, 15F, -6.0F, 12.0F, 8.0F, 12.0F), PartPose.ZERO);
        modelPartData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 7F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);

        return LayerDefinition.create(modelData, 64, 64);
    }
}
