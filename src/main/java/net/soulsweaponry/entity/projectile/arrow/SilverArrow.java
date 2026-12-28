package net.soulsweaponry.entity.projectile.arrow;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.projectile.IPostureLossProjectile;
import net.soulsweaponry.registry.EntityRegistry;

public class SilverArrow extends ModArrow implements IPostureLossProjectile {

    private int postureLoss;
    private float bonusUndeadDamage;

    public SilverArrow(EntityType<? extends Arrow> entityType, Level world) {
        super(entityType, world);
    }

    public SilverArrow(double x, double y, double z, Level world, ItemStack arrowStack, ItemStack bowStack) {
        super(EntityRegistry.SILVER_ARROW, x, y, z, world, arrowStack, bowStack);
    }

    public SilverArrow(LivingEntity owner, Level world, ItemStack arrowStack, ItemStack bowStack) {
        super(EntityRegistry.SILVER_ARROW, owner, world, arrowStack, bowStack);
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (entityHitResult.getEntity() instanceof LivingEntity target) {
            this.applyPostureLoss(target);
            if (target.isInvertedHealAndHarm()) {
                this.setBaseDamage(this.getBaseDamage() + (this.getBonusUndeadDamage() / this.getDeltaMovement().length()));
            }
        }
        super.onHitEntity(entityHitResult);
    }

    @Override
    public int getPostureLoss() {
        return this.postureLoss;
    }

    @Override
    public void setPostureLoss(int postureLoss) {
        this.postureLoss = postureLoss;
    }

    public float getBonusUndeadDamage() {
        return bonusUndeadDamage;
    }

    public void setBonusUndeadDamage(float bonusUndeadDamage) {
        this.bonusUndeadDamage = bonusUndeadDamage;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("postureLoss")) {
            this.setPostureLoss(nbt.getInt("postureLoss"));
        }
        if (nbt.contains("bonusUndeadDamage")) {
            this.setBonusUndeadDamage(nbt.getFloat("bonusUndeadDamage"));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("postureLoss", this.getPostureLoss());
        nbt.putFloat("bonusUndeadDamage", this.getBonusUndeadDamage());
    }

    @Override
    public boolean canHaveArrowEffects() {
        return ConfigConstructor.simons_bowblade_silver_arrows_can_apply_arrow_effects;
    }
}
