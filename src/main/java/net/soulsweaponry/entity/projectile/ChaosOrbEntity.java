package net.soulsweaponry.entity.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.mobs.DayStalker;
import net.soulsweaponry.entity.mobs.NightProwler;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

public class ChaosOrbEntity extends Entity implements GeoEntity, ItemSupplier {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private int lifespan;

    public ChaosOrbEntity(EntityType<? extends ChaosOrbEntity> entityType, Level world) {
        super(entityType, world);
    }

    private PlayState predicate(AnimationState<?> event){
        event.getController().setAnimation(RawAnimation.begin().then("spin", Animation.LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 vec3d = this.getDeltaMovement();
        double d = this.getX() + vec3d.x;
        double e = this.getY() + vec3d.y + 0.1f;
        double f = this.getZ() + vec3d.z;
        double g = vec3d.horizontalDistance();
        if (!this.level().isClientSide) {
            double h = this.getX() - d;
            double i = this.getZ() - f;
            float j = (float)Math.sqrt(h * h + i * i);
            float k = (float)Mth.atan2(i, h);
            double l = Mth.lerp(0.0025, g, j);
            double m = vec3d.y;
            if (j < 1.0f) {
                l *= 0.8;
                m *= 0.8;
            }
            vec3d = new Vec3(Math.cos(k) * l, m + (1D - m) * (double)0.015f, Math.sin(k) * l);
            this.setDeltaMovement(vec3d);
        }
        if (this.isInWater()) {
            for (int p = 0; p < 4; ++p) {
                this.level().addParticle(ParticleTypes.BUBBLE, d - vec3d.x * 0.25, e - vec3d.y * 0.25, f - vec3d.z * 0.25, vec3d.x, vec3d.y, vec3d.z);
            }
        } else {
            this.level().addParticle(ParticleTypes.PORTAL, d - vec3d.x * 0.25 + this.random.nextDouble() * 0.6 - 0.3, e - vec3d.y * 0.25 - 0.5, f - vec3d.z * 0.25 + this.random.nextDouble() * 0.6 - 0.3, vec3d.x, vec3d.y, vec3d.z);
        }
        if (!this.level().isClientSide && level() instanceof ServerLevel) {
            this.setPos(d, e, f);
            ++this.lifespan;
            if (this.lifespan > 100 && !this.level().isClientSide) {
                this.playSound(SoundEvents.ENDER_EYE_DEATH, 1.0f, 1.0f);
                this.discard();
                this.level().levelEvent(LevelEvent.PARTICLES_EYE_OF_ENDER_DEATH, this.blockPosition(), 0);

                NightProwler prowler = new NightProwler(EntityRegistry.NIGHT_PROWLER, this.level());
                DayStalker stalker = new DayStalker(EntityRegistry.DAY_STALKER, this.level());
                prowler.setPosRaw(this.getX(), this.getY(), this.getZ());
                stalker.setPosRaw(this.getX(), this.getY(), this.getZ());
                prowler.setDeltaMovement(1 / 5f, -0.1f, - 1 / 5f);
                stalker.setDeltaMovement(- 1 / 5f, -0.1f, 1 / 5f);
                prowler.setFlying(true);
                stalker.setFlying(true);
                prowler.setAttackAnimation(NightProwler.Attacks.SPAWN);
                stalker.setAttackAnimation(DayStalker.Attacks.SPAWN);
                prowler.setPartnerUuid(stalker.getUUID());
                stalker.setPartnerUuid(prowler.getUUID());
                this.level().addFreshEntity(stalker);
                this.level().addFreshEntity(prowler);
                for (ServerPlayer player : ((ServerLevel) level()).players()) {
                    level().playSound(null, player.blockPosition(), SoundRegistry.HARD_BOSS_SPAWN_EVENT, SoundSource.HOSTILE, 0.3f, 1f);
                }
            }
        } else {
            this.setPosRaw(d, e, f);
        }
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ItemRegistry.CHAOS_ORB);
    }
}
