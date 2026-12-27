package net.soulsweaponry.entity.projectile.arrow;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.registry.EntityRegistry;

public class ChargedArrow extends ModArrow {

    private boolean scaleDamageHp;

    public ChargedArrow(EntityType<? extends ChargedArrow> entityType, Level world) {
        super(entityType, world);
        this.scaleDamageHp = false;
    }

    public ChargedArrow(Level world, double x, double y, double z, ItemStack arrowStack, ItemStack weaponStack, boolean scaleDamageHp) {
        super(EntityRegistry.CHARGED_ARROW_ENTITY_TYPE, x, y, z, world, arrowStack, weaponStack);
        this.scaleDamageHp = scaleDamageHp;
    }

    public ChargedArrow(Level world, LivingEntity owner, ItemStack arrowStack, ItemStack weaponStack, boolean scaleDamageHp) {
        super(EntityRegistry.CHARGED_ARROW_ENTITY_TYPE, owner, world, arrowStack, weaponStack);
        this.scaleDamageHp = scaleDamageHp;
    }

    @Override
    public void tick() {
        if (!this.inGround) {
            Vec3 vec3d = this.getDeltaMovement();
            double e = vec3d.x;
            double f = vec3d.y;
            double g = vec3d.z;
            for (int i = 0; i < 4; ++i) {
                this.level().addParticle(this.getParticleType(), this.getX() + e * (double)i / 4.0D, this.getY() + f * (double)i / 4.0D, this.getZ() + g * (double)i / 4.0D, -e, -f + 0.2D, -g);
            }
        }
        super.tick();
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("scaleDmg")) {
            this.scaleDamageHp = nbt.getBoolean("scaleDmg");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("scaleDmg", this.scaleDamageHp);
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (this.scaleDamageHp && entityHitResult.getEntity() instanceof LivingEntity target) {
            float percentMissingHp = 100f - (target.getHealth() / target.getMaxHealth()) * 100f;
            float increase = 1f + (percentMissingHp / 100f);
            this.setBaseDamage(this.getBaseDamage() * increase);
        }
        super.onHitEntity(entityHitResult);
    }

    protected ParticleOptions getParticleType() {
        return ParticleTypes.GLOW;
    }

    @Override
    public boolean canHaveArrowEffects() {
        return ConfigConstructor.galeforce_can_apply_arrow_effects;
    }
}
