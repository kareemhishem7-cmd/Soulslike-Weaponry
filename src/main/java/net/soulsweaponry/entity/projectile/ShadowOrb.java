package net.soulsweaponry.entity.projectile;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.mobs.ChaosMonarch;
import net.soulsweaponry.entity.mobs.NightShade;
import net.soulsweaponry.items.armor.ChaosRobes;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

public class ShadowOrb extends Fireball implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private final List<Holder<MobEffect>> effects;
    
    public ShadowOrb(EntityType<? extends ShadowOrb> entityType, Level world) {
        super(entityType, world);
        this.effects = List.of(MobEffects.WITHER, EffectRegistry.DECAY);
    }

    public ShadowOrb(Level world, LivingEntity owner, Vec3 velocity, List<Holder<MobEffect>> effects) {
        super(EntityRegistry.SHADOW_ORB, owner, velocity, world);
        this.effects = effects;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        Entity entity = entityHitResult.getEntity();
        if (entity instanceof LivingEntity target && this.getOwner() instanceof LivingEntity) {
            target.hurt(DamageSourceRegistry.create(this.level(), DamageSourceRegistry.SHADOW_ORB, this, this.getOwner()), 5f);
            for (Holder<MobEffect> effect : this.effects) {
                target.addEffect(new MobEffectInstance(effect, 150, 0));
            }
        }
        super.onHitEntity(entityHitResult);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 vec3d = this.getDeltaMovement();
        double d = this.getX() + vec3d.x;
        double e = this.getY() + vec3d.y;
        double f = this.getZ() + vec3d.z;
        this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0, 0, 0), d + random.nextDouble() - .5D, e + random.nextDouble() - .5D, f + random.nextDouble() - .5D, 0.0, 0.0, 0.0);
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide) {
            ParticleHandler.particleSphereList(this.level(), 10, this.getX(), this.getY(), this.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.2f);
            this.discard();
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        if (entity instanceof ChaosMonarch || entity instanceof NightShade || this.ownedBy(entity)) {
            return false;
        }
        if (entity instanceof LivingEntity target) {
            for (ItemStack stack : target.getArmorSlots()) {
                if (stack.getItem() instanceof ChaosRobes) {
                    return false;
                }
            }
        }
        return super.canHitEntity(entity);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }
}
