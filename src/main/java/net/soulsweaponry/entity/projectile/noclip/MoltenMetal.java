package net.soulsweaponry.entity.projectile.noclip;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.DamageSourceRegistry;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Map;

public class MoltenMetal extends NoClipEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    public MoltenMetal(EntityType<? extends MoltenMetal> entityType, Level world) {
        super(entityType, world);
    }

    public MoltenMetal(Level world, float width, float height) {
        super(EntityRegistry.MOLTEN_METAL, world);
        this.setBoundingBoxWidth(width);
        this.setBoundingBoxHeight(height);
        this.setDespawnParticle(ParticleTypes.LAVA);
        this.setDespawnParticleCount(50);
        this.setAreaParticle(ParticleTypes.LAVA);
    }

    public MoltenMetal(Level world, float width) {
        super(EntityRegistry.MOLTEN_METAL, world);
        this.setBoundingBoxWidth(width);
        this.setBoundingBoxHeight(0.3f + world.random.nextIntBetweenInclusive(-20, 20) * 0.01f);
        this.setDespawnParticle(ParticleTypes.LAVA);
        this.setDespawnParticleCount(50);
        this.setAreaParticle(ParticleTypes.LAVA);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount % this.random.nextIntBetweenInclusive(20, 70) == 0) {
            this.playSound(SoundEvents.LAVA_POP, 1f, 1f);
            if (this.tickCount < this.getMaxAge() - 80) {
                this.playSound(SoundEvents.LAVA_AMBIENT, 1f, 1f);
            }
        }
        if (this.level().isClientSide) {
            if (this.tickCount % 3 == 0) {
                double d = this.getRandomX(0.5f);
                double e = this.getY();
                double f = this.getRandomZ(0.5f);
                this.level().addParticle(this.getAreaParticle(), d, e, f, 0.0, 0.0, 0.0);
            }
        }
        List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2D));
        for (LivingEntity livingEntity : list) {
            if (!livingEntity.isAlive() || livingEntity.isInvulnerable()) {
                continue;
            }
            if (this.getOwner() != null && (livingEntity.isAlliedTo(this.getOwner()) || this.ownedBy(livingEntity))) {
                continue;
            }
            livingEntity.hurt(DamageSourceRegistry.create(this.level(), DamageSourceRegistry.PLAYER_FIRE, this, this.getOwner()), (float) this.getBaseDamage());
            livingEntity.igniteForSeconds((int) ConfigConstructor.supernova_molten_metal_fire_seconds);
            ItemStack stack = livingEntity.getOffhandItem();
            if (livingEntity instanceof Player player && stack.is(ConventionalItemTags.SHIELD_TOOLS) && !player.getCooldowns().isOnCooldown(stack.getItem())) {
                player.disableShield();
                stack.hurtAndBreak((int) ConfigConstructor.supernova_molten_metal_shield_damage, player, LivingEntity.getSlotForHand(InteractionHand.OFF_HAND));
            }
        }
        if (this.tickCount > this.getMaxAge() || this.level().getBlockState(this.blockPosition().below()).isAir()) {
            this.discardParticles();
            this.discard();
        }
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.LAVA_EXTINGUISH, this.getSoundSource(), 1f, 0.75f, false);
        ParticleHandler.particleOutburstMap(this.level(), 40, this.getX(), this.getY(), this.getZ(), Map.of(ParticleTypes.LARGE_SMOKE, new Vec3(1, 10, 1), ParticleTypes.FLAME, new Vec3(1, 10, 1), ParticleTypes.LAVA, new Vec3(1, 10, 1)), 1f);
    }

    private void discardParticles() {
        for (int i = 0; i < this.getDespawnParticleCount(); i++) {
            double d = this.getRandomX(0.5f);
            double e = this.getY();
            double f = this.getRandomZ(0.5f);
            this.level().addParticle(this.getDespawnParticle(), d, e, f, 0.0, 0.0, 0.0);
        }
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.LAVA_EXTINGUISH, this.getSoundSource(), 1f, 0.75f, false);
    }

    @Override
    public int getMaxAge() {
        return (int) ConfigConstructor.supernova_molten_metal_max_age_ticks;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }
}
