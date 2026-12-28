package net.soulsweaponry.client.model.entity.mobs;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class RemnantModel<S extends RemnantModel.State> extends HumanoidModel<S> {

    public static class State extends HumanoidRenderState {
        public boolean aggressive;
        public boolean emptyMainHand;
    }

    public RemnantModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(S state) {
        super.setupAnim(state);
        if (state.aggressive) {
            this.rightArm.xRot = 80f;
            if (state.emptyMainHand) {
                this.leftArm.xRot = 80f;
            }
        }
        if (state.isCrouching) {
            this.body.xRot = 0.5F;
            this.rightArm.xRot += 0.4F;
            this.leftArm.xRot += 0.4F;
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
