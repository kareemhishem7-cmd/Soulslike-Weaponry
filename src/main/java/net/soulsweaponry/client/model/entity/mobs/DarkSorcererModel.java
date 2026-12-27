package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.soulsweaponry.entity.mobs.DarkSorcerer;

public class DarkSorcererModel <T extends DarkSorcerer> extends HumanoidModel<T> {

    public DarkSorcererModel(ModelPart root) {
        super(root);
    }

    public void setAngles(T entity, float f, float g, float h, float i, float j) {
        super.setupAnim(entity, f, g, h, i, j);
        if (entity.getBeaming()) {
            this.head.yRot = i * 0.017453292F;
            this.head.xRot = j * 0.017453292F;
            this.rightArm.z = 0.0F;
            this.rightArm.x = -5.0F;
            this.leftArm.z = 0.0F;
            this.leftArm.x = 5.0F;
            this.rightArm.xRot = Mth.cos(h * 0.6662F) * 0.25F;
            this.leftArm.xRot = Mth.cos(h * 0.6662F) * 0.25F;
            this.rightArm.zRot = 2.3561945F;
            this.leftArm.zRot = -2.3561945F;
            this.rightArm.yRot = 0.0F;
            this.leftArm.yRot = 0.0F;
        }
    }
}
