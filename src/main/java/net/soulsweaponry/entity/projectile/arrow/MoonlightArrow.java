package net.soulsweaponry.entity.projectile.arrow;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ParticleRegistry;

public class MoonlightArrow extends ModArrow {

    private int maxArrowAge = 1000;

    public MoonlightArrow(EntityType<? extends Arrow> entityType, Level world) {
        super(entityType, world);
        this.pickup = Pickup.DISALLOWED;
    }

    public MoonlightArrow(Level world, LivingEntity owner, ItemStack arrowStack, ItemStack weaponStack) {
        super(EntityRegistry.MOONLIGHT_ARROW, owner, world, arrowStack, weaponStack);
        this.pickup = Pickup.DISALLOWED;
    }

    @Override
    public boolean canHaveArrowEffects() {
        return ConfigConstructor.darkmoon_longbow_can_apply_arrow_effects;
    }

    @Override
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
        if (this.tickCount > this.maxArrowAge) {
            this.discard();
        }
    }

    @Override
    public byte getPierceLevel() {
        return 4;
    }

    @Override
    protected boolean tryPickup(Player player) {
        if (this.maxArrowAge > 100) {
            return super.tryPickup(player);
        } else {
            return false;
        }
    }

    protected ParticleOptions getParticleType() {
        return ParticleRegistry.NIGHTFALL_PARTICLE;
    }

    public void setMaxArrowAge(int maxArrowAge) {
        this.maxArrowAge = maxArrowAge;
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