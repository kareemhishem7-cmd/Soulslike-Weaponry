package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.item.Items;
import net.soulsweaponry.entity.mobs.Forlorn;

public class ForlornModel <T extends Forlorn> extends HumanoidModel<T>{

    public ForlornModel(ModelPart root) {
        super(root);
    }

    public void setAngles(T entity, float f, float g, float h, float i, float j) {
        super.setupAnim((T)entity, f, g, h, i, j);
        if (entity.getMainHandItem().getItem() == Items.CROSSBOW) {
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, head, true);
        }
        ModelPart var10000;
        if (entity.isShiftKeyDown()) {
            this.body.xRot = 0.5F;
            var10000 = this.rightArm;
            var10000.xRot += 0.4F;
            var10000 = this.leftArm;
            var10000.xRot += 0.4F;
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 12.2F;
            this.leftLeg.y = 12.2F;
            this.head.y = 4.2F;
            this.body.y = 3.2F;
            this.leftArm.y = 5.2F;
            this.rightArm.y = 5.2F;
        }
    }
}
