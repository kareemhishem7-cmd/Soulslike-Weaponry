package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.items.abilities.posthit.Permafrost;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;

import java.util.ArrayList;
import java.util.List;

public class FrozenLightning extends Entity {

    public List<Long> seeds = new ArrayList<>();
    private int health = 10;

    public FrozenLightning(EntityType<? extends Entity> entityType, Level world) {
        super(entityType, world);
        for (int i = 0; i < 5; i++) {
            this.seeds.add(this.random.nextLong());
        }
        this.noCulling = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount % 30 == 0 && this.random.nextBoolean()) {
            this.playSound(SoundEvents.GUARDIAN_ATTACK, 1f, this.random.nextIntBetweenInclusive(4, 8) / 10f);
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player) {
            if (this.level().isClientSide()) {
                ParticleHandler.particleSphere(this.level(), 100, this.getX(), this.getY(0.5f), this.getZ(), ParticleEvents.ICE_PARTICLE, 1f);
            }
            this.playSound(SoundEvents.GLASS_BREAK, 1f, 0.85f - (float)health / 40f);
            this.health--;
            if (this.health <= 0) {
                if (this.level().isClientSide()) {
                    ParticleHandler.particleSphere(this.level(), 500, this.getX(), this.getY(0.25f), this.getZ(), ParticleEvents.ICE_PARTICLE, 2f);
                }
                this.level().explode(null, this.getX(), this.getY(), this.getZ(), 6.0F, true, Level.ExplosionInteraction.TNT);
                Permafrost.iceExplosion(level(), this.blockPosition(), this, 7.5f, 5);
                LightningBolt lightningEntity = EntityType.LIGHTNING_BOLT.create(this.level());
                lightningEntity.moveTo(Vec3.atBottomCenterOf(this.blockPosition()));
                lightningEntity.setCause(null);
                this.level().addFreshEntity(lightningEntity);
                this.playSound(SoundEvents.TRIDENT_THUNDER.value(), 1f, 1.0f);
                this.discard();
            }
        }
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        long[] seedArray = this.seeds.stream().mapToLong(Long::longValue).toArray();
        nbt.putLongArray("seeds", seedArray);
        nbt.putInt("health", this.health);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        if (nbt.contains("seeds")) {
            long[] seedArray = nbt.getLongArray("seeds");
            this.seeds.clear();
            for (long seed : seedArray) {
                this.seeds.add(seed);
            }
        } else if (nbt.contains("seed")) {
            this.seeds.clear();
            this.seeds.add(nbt.getLong("seed"));
        }
        if (nbt.contains("health")) {
            this.health = nbt.getInt("health");
        }
    }
}
