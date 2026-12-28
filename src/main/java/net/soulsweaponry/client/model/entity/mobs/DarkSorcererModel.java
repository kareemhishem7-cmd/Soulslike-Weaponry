package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;

public class DarkSorcererModel<S extends DarkSorcererModel.State> extends HumanoidModel<S> {

    public static class State extends HumanoidRenderState {
        public boolean beaming;
    }

    public DarkSorcererModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(S state) {
        super.setupAnim(state);
        if (state.beaming) {
            this.head.yRot = state.yRot * 0.017453292F;
            this.head.xRot = state.xRot * 0.017453292F;
            this.rightArm.z = 0.0F;
            this.rightArm.x = -5.0F;
            this.leftArm.z = 0.0F;
            this.leftArm.x = 5.0F;
            this.rightArm.xRot = Mth.cos(state.ageInTicks * 0.6662F) * 0.25F;
            this.leftArm.xRot = Mth.cos(state.ageInTicks * 0.6662F) * 0.25F;
            this.rightArm.zRot = 2.3561945F;
            this.leftArm.zRot = -2.3561945F;
            this.rightArm.yRot = 0.0F;
            this.leftArm.yRot = 0.0F;
        }
    }
}
