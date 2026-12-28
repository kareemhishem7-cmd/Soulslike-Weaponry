package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;

public class WarmupLightningEntity extends DamagingWarmupEntity {

    public WarmupLightningEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
        this.setBaseDamage(0);
        this.setEventId(DamagingWarmupEntityEvents.SPAWN_LIGHTNING);
    }

    @Override
    public void handleSoundStatus(byte status) {

    }

    @Override
    public void applyDamageEffects(boolean wasHit, LivingEntity target) {

    }
}