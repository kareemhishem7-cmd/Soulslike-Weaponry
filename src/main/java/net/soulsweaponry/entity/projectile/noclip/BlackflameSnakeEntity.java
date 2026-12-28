package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.mobs.NightProwler;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EntityRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class BlackflameSnakeEntity extends NoClipEntity {

    private boolean hasHitPlayer;
    private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID = SynchedEntityData.defineId(BlackflameSnakeEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    public BlackflameSnakeEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    public BlackflameSnakeEntity(Level world) {
        super(EntityRegistry.BLACKFLAME_SNAKE_ENTITY, world);
    }

    @Override
    public void tick() {
        super.tick();
        Entity target;
        if (!this.level().isClientSide()) {
            if ((target = this.getSavedTarget((ServerLevel) this.level())) != null) {
                double f = target.getX() - this.getX();
                double g = (target.getY(0.5) - (this.getY(0.5D))) / 4f;
                double h = target.getZ() - this.getZ();
                this.shoot(f, g, h, 0.3f, 1f);
                this.hurtMarked = true;
            }
            if (this.tickCount % 4 == 0) {
                for (Entity entity : this.level().getEntities(this, this.getBoundingBox())) {
                    if (entity instanceof LivingEntity living && !this.ownedBy(living) && !(entity instanceof NightProwler)) {
                        if (living.hurt(this.level().damageSources().mobProjectile(this, (LivingEntity) this.getOwner()), (float) this.getBaseDamage())) {
                            living.push(0, 1.5f, 0);
                            if (living instanceof Player) {
                                this.hasHitPlayer = true;
                            }
                        }
                    }
                }
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1f, 1f);
            }
        } else {
            if (this.tickCount % 4 == 0) {
                ParticleHandler.particleOutburstMap(this.level(), 100, this.getX(), this.getY(), this.getZ(), ParticleEvents.BLACKFLAME_SNAKE_PARTICLE_MAP, 1f);
            }
        }
        if (this.tickCount > 100 || this.hasHitPlayer) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 2f, true, Level.ExplosionInteraction.TNT);
            this.discard();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TARGET_UUID, Optional.empty());
    }

    public void setTargetUuid(@Nullable UUID uuid) {
        this.entityData.set(TARGET_UUID, Optional.ofNullable(uuid));
    }

    public UUID getTargetUuid() {
        return this.entityData.get(TARGET_UUID).orElse(null);
    }

    @Nullable
    public Entity getSavedTarget(ServerLevel world) {
        return world.getEntity(this.getTargetUuid());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        UUID uUID = null;
        if (nbt.hasUUID("TargetUuid")) {
            uUID = nbt.getUUID("TargetUuid");
        }
        if (uUID != null) {
            try {
                this.setTargetUuid(uUID);
            } catch (Throwable ignored) {}
        }
        if (nbt.contains("HasHitPlayer")) {
            this.hasHitPlayer = nbt.getBoolean("HasHitPlayer");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (this.getTargetUuid() != null) {
            nbt.putUUID("TargetUuid", this.getTargetUuid());
        }
        nbt.putBoolean("HasHitPlayer", this.hasHitPlayer);
    }
}