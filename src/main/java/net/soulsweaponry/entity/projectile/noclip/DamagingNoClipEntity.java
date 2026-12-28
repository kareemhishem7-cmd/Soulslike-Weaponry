package net.soulsweaponry.entity.projectile.noclip;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public abstract class DamagingNoClipEntity extends NoClipEntity {

    private final Set<UUID> entitiesHit = new HashSet<>();

    public DamagingNoClipEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
        this.setMaxAge(100);
    }

    public DamagingNoClipEntity(EntityType<? extends AbstractArrow> entityType, Level world, LivingEntity owner, int maxAge) {
        super(entityType, world);
        this.setMaxAge(maxAge);
        this.setOwner(owner);
    }

    @Override
    public void tick() {
        // NOTE: This is needed because no-clip makes the entity rotate in weird ways
        this.setXRot(0f);
        this.setYRot(0f);
        super.tick();
        this.setXRot(0f);
        this.setYRot(0f);
        if (this.level() instanceof ServerLevel serverWorld) {
            List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.4D));
            DamageSource source;
            for (LivingEntity living : list) {
                if (this.ownedBy(living) || this.entitiesHit.contains(living.getUUID())) {
                    continue;
                }
                if (this.getOwner() instanceof LivingEntity) {
                    source = this.damageSources().mobProjectile(this, (LivingEntity) this.getOwner());
                } else {
                    source = this.damageSources().mobProjectile(this, null);
                }
                this.updateEntityDamage(serverWorld, living, source);
                boolean wasHit = living.hurt(source, (float) this.getBaseDamage());
                this.applyDamageEffects(wasHit, living);
                this.entitiesHit.add(living.getUUID());
            }
        }
        if (this.tickCount > this.getMaxAge()) {
            this.discard();
        }
    }

    /**
     * Apply custom effects after damage has been dealt, like adding effects.
     */
    public abstract void applyDamageEffects(boolean wasHit, LivingEntity target);

    public void updateEntityDamage(ServerLevel serverWorld, LivingEntity target, DamageSource source) {
        this.setBaseDamage(this.getBaseDamage() + EnchantmentHelper.modifyDamage(serverWorld, this.getPickupItemStackOrigin(), target, source, 0));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("EntitiesHit", 9)) {
            ListTag list = nbt.getList("EntitiesHit", 10);
            this.entitiesHit.clear();
            for (int i = 0; i < list.size(); ++i) {
                CompoundTag tag = list.getCompound(i);
                this.entitiesHit.add(tag.getUUID("UUID"));
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        ListTag list = new ListTag();
        for (UUID uuid : this.entitiesHit) {
            list.add(this.saveUuid(uuid));
        }
        nbt.put("EntitiesHit", list);
    }

    private CompoundTag saveUuid(UUID uuid) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("UUID", uuid);
        return tag;
    }
}
