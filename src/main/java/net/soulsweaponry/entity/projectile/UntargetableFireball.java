package net.soulsweaponry.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class UntargetableFireball extends LargeFireball {

    public UntargetableFireball(EntityType<? extends LargeFireball> entityType, Level world) {
        super(entityType, world);
    }

    public UntargetableFireball(Level world, LivingEntity owner, Vec3 velocity, int explosionPower) {
        super(world, owner, velocity, explosionPower);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    public void assignDirectionalMovement(Vec3 velocity, double accelerationPower) {
        this.setDeltaMovement(velocity.normalize().scale(accelerationPower));
        this.hasImpulse = true;
    }
}
