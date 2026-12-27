package net.soulsweaponry.client.model.entity.mobs;

import org.spongepowered.include.com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Mob;

@Environment(EnvType.CLIENT)
public class BigChungusModel<T extends Mob> extends HierarchicalModel<T> {

    private final ModelPart root;
    

    public BigChungusModel(ModelPart modelPart) {
        this.root = modelPart;
        //this.base = modelPart.getChild(EntityModelPartNames.BODY);
        //modelPart.getChild(EntityModelPartNames.HEAD);
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        //modelPartData.addChild(EntityModelPartNames.CUBE, ModelPartBuilder.create().uv(0, 0).cuboid(-6F, 12F, -6F, 12F, 12F, 12F), ModelTransform.pivot(0F, 0F, 0F));
        //modelPartData.addChild("body", ModelPartBuilder.create().uv(0,20).cuboid(-6F, 7F, -6F, 12F, 7F, 12F, false), ModelTransform.NONE); //offset så størrelse
        //modelPartData.addChild("head", ModelPartBuilder.create().uv(0,16).cuboid(-6F, 3F, -6F, 8F, 10F, 8F, false), ModelTransform.NONE);
        modelPartData.addOrReplaceChild("earRight", CubeListBuilder.create().texOffs(2,0).addBox(1.0F, 0F, -1.0F, 2.0F, 7.0F, 1.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("earLeft", CubeListBuilder.create().texOffs(3,0).addBox(-3.0F, 0F, -1.0F, 2.0F, 7.0F, 1.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("feetRight", CubeListBuilder.create().texOffs(32,0).addBox(-4.0F, 23F, -3.0F, 2.0F, 1.0F, 6.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("feetLeft", CubeListBuilder.create().texOffs(32,0).addBox(2.0F, 23F, -3.0F, 2.0F, 1.0F, 6.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0,19).addBox(-6.0F, 15F, -6.0F, 12.0F, 8.0F, 12.0F, false), PartPose.ZERO);
        modelPartData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0,0).addBox(-4.0F, 7F, -4.0F, 8.0F, 8.0F, 8.0F, false), PartPose.ZERO);
        
        return LayerDefinition.create(modelData, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        ImmutableList.of(this.root).forEach((modelRenderer) -> {
            modelRenderer.render(matrices, vertices, light, overlay, color);
        });
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw,
            float headPitch) {
        
    }
}
