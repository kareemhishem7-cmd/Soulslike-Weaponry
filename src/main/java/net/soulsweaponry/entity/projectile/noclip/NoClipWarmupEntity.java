package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;

/**
 * Invisible entity that has the warmup values built in.
 * <p>
 * Methods like {@link net.minecraft.world.entity.Entity#tick()} and {@link net.minecraft.world.entity.Entity#onClientRemoval()} should
 * still be overwritten to have custom effects such as damage and particles.
 * </p>
 * <p>NB! Remember to also register the invisible model in the client.</p>
 */
public abstract class NoClipWarmupEntity extends NoClipEntity {

    private int warmup;

    public NoClipWarmupEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    public void setWarmup(int warmup) {
        this.warmup = warmup;
    }

    public void reduceWarmup(int reduction) {
        this.warmup -= reduction;
    }

    public int getWarmup() {
        return this.warmup;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("Warmup")) {
            this.warmup = nbt.getInt("Warmup");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("Warmup", this.warmup);
    }
}
