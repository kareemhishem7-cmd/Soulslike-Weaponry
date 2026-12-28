package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AbsorbedProjectilesOrb extends NoClipEntity {

    private final List<EntityType<?>> projectileTypes = new ArrayList<>();
    private final List<Float> projectileDamage = new ArrayList<>();
    private int currentIndex = 0;
    private UUID targetUuid;

    public AbsorbedProjectilesOrb(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    public AbsorbedProjectilesOrb(Level world, LivingEntity target) {
        super(EntityRegistry.ABSORBED_PROJECTILES_ORB_ENTITY, world);
        this.targetUuid = target.getUUID();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.tickCount % 5 == 0) {
                List<Vec3> list = ParticleHandler.getSphereParticleCords(50, 1f);
                for (Vec3 vec : list) {
                    this.level().addParticle(ParticleRegistry.NIGHTFALL_PARTICLE,
                            this.getX() + vec.x(),
                            this.getY() + vec.y(),
                            this.getZ() + vec.z(),
                            0, 0, 0);
                }
            }
        } else {
            if (this.tickCount > 20 && this.tickCount % 5 == 0 && !projectileTypes.isEmpty() && this.getTarget() != null) {
                try {
                    Entity target = this.getTarget();
                    double d = target.getX() - this.getX();
                    double e = target.getEyeY() - this.getY(0.5f);
                    double f = target.getZ() - this.getZ();
                    double g = Math.sqrt(d * d + f * f);
                    EntityType<?> entityType = projectileTypes.get(currentIndex);
                    float damage = projectileDamage.get(currentIndex);
                    Entity entity = entityType.create(this.level());
                    if (entity instanceof Projectile projectile) {
                        entity.setPosRaw(this.getX(), this.getEyeY(), this.getZ());
                        projectile.shoot(d, e + g * 0.2F, f, 1.6F, 1f);
                        projectile.setOwner(this.getOwner());
                        if (projectile instanceof AbstractArrow persistent) {
                            persistent.setBaseDamage(damage);
                        }
                        // Only spawn if it was a projectile
                        this.level().addFreshEntity(entity);
                    }
                    this.currentIndex++;
                    if (currentIndex >= projectileTypes.size()) {
                        this.discard();
                    }
                } catch (Exception e) {
                    SoulsWeaponry.LOGGER.warn("Current index exceeded amount in list. Discarding entity.");
                    this.discard();
                }
            }
            if (projectileTypes.isEmpty()) {
                this.discard();
            }
        }
    }

    @Nullable
    public Entity getTarget() {
        if (!this.level().isClientSide()) {
            return ((ServerLevel)this.level()).getEntity(this.targetUuid);
        }
        return null;
    }

    public void setProjectiles(List<EntityType<?>> projectileTypes, List<Float> projectileDamage) {
        this.projectileTypes.addAll(projectileTypes);
        this.projectileDamage.addAll(projectileDamage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("Target")) {
            this.targetUuid = nbt.getUUID("Target");
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putUUID("Target", this.targetUuid);
    }
}