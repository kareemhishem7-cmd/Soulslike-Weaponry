package net.soulsweaponry.entity.projectile.arrow;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.registry.EntityRegistry;

/**
 * Used in {@link net.soulsweaponry.items.bow.KrakenSlayer} and {@link net.soulsweaponry.items.crossbow.KrakenSlayerCrossbow}
 */
public class TrueDamageArrow extends ModArrow {
    private float trueDamage;

    public TrueDamageArrow(EntityType<? extends Arrow> entityType, Level world) {
        super(entityType, world);
    }

    public TrueDamageArrow(Level world, LivingEntity owner, ItemStack arrowStack, ItemStack weaponStack) {
        super(EntityRegistry.KRAKEN_SLAYER_PROJECTILE, owner, world, arrowStack, weaponStack);
    }

    public void setTrueDamage(float trueDamage) {
        this.trueDamage = trueDamage;
    }

    public float getTrueDamage() {
        return trueDamage;
    }

    public void tick() {
        if (!this.inGround) {
            Vec3 vec3d = this.getDeltaMovement();
            double e = vec3d.x;
            double f = vec3d.y + 0.2f;
            double g = vec3d.z;
            for (int i = 0; i < 4; ++i) {
                this.level().addParticle(this.getParticleType(), this.getX() + e * (double)i / 4.0D, this.getY() + f * (double)i / 4.0D, this.getZ() + g * (double)i / 4.0D, 0, 0, 0); //-e, -f + 0.2D, -g
            }
        }
        super.tick();
    }

    protected ParticleOptions getParticleType() {
        return ParticleTypes.FIREWORK;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("trueDamage")) {
            this.trueDamage = nbt.getFloat("trueDamage");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("trueDamage", this.trueDamage);
    }

    @Override
    public boolean canHaveArrowEffects() {
        return ConfigConstructor.kraken_slayer_can_apply_arrow_effects;
    }
}
