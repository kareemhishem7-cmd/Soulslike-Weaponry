package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.projectile.arrow.MoonlightArrow;
import net.soulsweaponry.mixin.PersistentProjectileEntityInvoker;

public class ArrowStormEntity extends NoClipEntity {

    private int maxArrowAge = 1000;

    public ArrowStormEntity(EntityType<? extends ArrowStormEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            for (int i = 0; i < 60; ++i) {
                this.level().addParticle(ParticleTypes.CLOUD, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0D, 0.0D, 0.0D);
            }
        } else if (this.getOwner() instanceof LivingEntity) {
            for (int i = 0; i < 6; i++) {
                MoonlightArrow arrow = new MoonlightArrow(this.level(), (LivingEntity) this.getOwner(), Items.ARROW.getDefaultInstance(), this.getDefaultPickupItem());
                arrow.setPosRaw(this.getRandomX(0.5), this.getY(), this.getRandomZ(0.5));
                Vec3 vec = this.getLookAngle().scale(0.1f).add(this.position());
                double e = vec.x() - this.getX();
                double f = (this.getY() - 1f) - this.getY();
                double g = vec.z() - this.getZ();
                arrow.setDeltaMovement(e, f, g);
                arrow.setBaseDamage(this.getBaseDamage());
                arrow.setXRot(-90);
                ((PersistentProjectileEntityInvoker)this).invokeSetPierceLevel((byte) 4);
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                arrow.setOwner(this.getOwner());
                arrow.setMaxArrowAge(this.getMaxArrowAge());
                this.level().addFreshEntity(arrow);
            }
        }
        if (this.tickCount > 30) {
            this.discard();
        }
    }

    public void setMaxArrowAge(int maxArrowAge) {
        this.maxArrowAge = maxArrowAge;
    }

    public int getMaxArrowAge() {
        return maxArrowAge;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("maxArrowAge")) {
            this.maxArrowAge = nbt.getInt("maxArrowAge");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("maxArrowAge", this.maxArrowAge);
    }
}