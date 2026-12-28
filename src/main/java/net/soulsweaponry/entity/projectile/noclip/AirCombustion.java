package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.mobs.DayStalker;
import net.soulsweaponry.entity.mobs.NightProwler;
import net.soulsweaponry.entity.mobs.WarmthEntity;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EntityRegistry;

public class AirCombustion extends DamagingWarmupEntity {

    private boolean isEmpowered;

    public AirCombustion(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    public AirCombustion(Level world, LivingEntity livingEntity, float damage, float radius, int warmup) {
        super(EntityRegistry.AIR_COMBUSTION, world);
        this.setOwner(livingEntity);
        this.setBaseDamage(damage);
        this.setRadius(radius);
        this.setWarmup(warmup);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            ParticleHandler.particleOutburst(this.level(), 20, this.getX(), this.getY(0.5f), this.getZ(), ParticleTypes.FLAME, new Vec3(15 ,15 ,15), 1f);
        }
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_AMBIENT, this.getSoundSource(), 1f, 1f, true);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, this.getSoundSource(), 1f, 1f, true);
    }

    @Override
    public void handleSoundStatus(byte status) {
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), this.getSoundSource(), 1f, 1f, true);
    }

    @Override
    public void applyDamageEffects(boolean wasHit, LivingEntity target) {
        if (target instanceof WarmthEntity) {
            return;
        }
        if (this.level() instanceof ServerLevel serverWorld && this.getOwner() instanceof DayStalker stalker) {
            NightProwler prowler = stalker.getPartner(serverWorld);
            if (target.equals(prowler)) {
                return;
            }
        }
        DamageSource source = this.getOwner() instanceof LivingEntity living ? this.level().damageSources().mobAttack(living) : this.level().damageSources().mobProjectile(this, null);
        target.hurt(source, (float) this.getBaseDamage());
        if (this.isEmpowered()) {
            target.igniteForSeconds(4);
        }
    }

    @Override
    public void onTrigger() {
        super.onTrigger();
        ParticleEvents.airCombustionEvent(this.level(), this.getX(), this.getY(0.5f), this.getZ());
    }

    public boolean isEmpowered() {
        return isEmpowered;
    }

    public void setEmpowered(boolean empowered) {
        isEmpowered = empowered;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("isEmpowered")) {
            this.setEmpowered(nbt.getBoolean("isEmpowered"));
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("isEmpowered", this.isEmpowered);
    }
}
