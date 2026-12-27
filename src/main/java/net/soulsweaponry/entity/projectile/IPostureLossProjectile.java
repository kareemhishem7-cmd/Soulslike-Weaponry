package net.soulsweaponry.entity.projectile;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.PostureData;

public interface IPostureLossProjectile {

    int getPostureLoss();
    void setPostureLoss(int postureLoss);

    default void applyPostureLoss(LivingEntity target) {
        if (ConfigConstructor.can_projectiles_apply_posture_loss) {
            int posture = this.getPostureLoss();
            if (target instanceof Player) {
                posture = Mth.floor((float) posture * ConfigConstructor.silver_bullet_posture_loss_on_player_modifier);
            }
            PostureData.addPostureLoss(target, posture);
        }
    }
}
