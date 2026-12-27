package net.soulsweaponry.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.soulsweaponry.entitydata.ParryData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class BipedEntityModelMixin<T extends LivingEntity> {

    @Unique
    private float parryProgress;

    @Inject(at = @At("HEAD"), method = "animateArms")
    protected void animateArms(T entity, float animationProgress, CallbackInfo info) {
        var model = ((HumanoidModel<?>)(Object)this);
        // Parry animation TODO rewrite, also make use other hand if item is in other hand
        if (entity instanceof AbstractClientPlayer abstractClientPlayerEntity) {
            int ticks = ParryData.getParryTicks(abstractClientPlayerEntity);
            int maxTicks = ParryData.getMaxParryTicks(abstractClientPlayerEntity);
            if (ticks >= 1) {
                this.parryProgress = ticks == 1 ? 0.1f : parryProgress;
                float added = (1f / (float) maxTicks) / 6f;
                this.parryProgress = Math.min(this.parryProgress + added, 1f);
                ModelPart modelPart = model.leftArm;
                float f = parryProgress;
                model.body.yRot = Mth.sin(Mth.sqrt(f) * ((float)Math.PI * 2)) * 0.2f;
                model.leftArm.z = -Mth.sin(model.body.yRot) * 5.0f;
                model.leftArm.x = Mth.cos(model.body.yRot) * 5.0f;
                model.leftArm.yRot += model.body.yRot;
                model.leftArm.xRot += model.body.yRot;
                f = 1.0f - parryProgress;
                f *= f;
                f *= f;
                f = 1.0f - f;
                float g = Mth.sin(f * (float)Math.PI);
                float h = Mth.sin(parryProgress * (float)Math.PI) * -(model.head.xRot - 0.7f) * 0.75f;
                modelPart.xRot -= g * 1.2f + h;
                modelPart.yRot += model.body.yRot * 2.0f;
                modelPart.zRot += Mth.sin(parryProgress * (float)Math.PI) * -0.8f; //0.4
            }
        }
    }
}
