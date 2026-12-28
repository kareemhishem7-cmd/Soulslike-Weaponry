package net.soulsweaponry.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.level.Level;

public class NoDragWitherSkull extends WitherSkull {

    public NoDragWitherSkull(EntityType<? extends WitherSkull> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected float getInertia() {
        return 1f;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 200) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.0f, false, Level.ExplosionInteraction.MOB);
            this.discard();
        }
    }
}
