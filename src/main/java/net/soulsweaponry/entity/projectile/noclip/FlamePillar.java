package net.soulsweaponry.entity.projectile.noclip;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

public class FlamePillar extends DamagingWarmupEntity implements GeoEntity {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);

    public FlamePillar(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    public FlamePillar(Level world, LivingEntity owner, float radius, int warmup, int eventId) {
        super(EntityRegistry.FLAME_PILLAR, world);
        this.setOwner(owner);
        this.setRadius(radius);
        this.setWarmup(warmup);
        this.setEventId(eventId);
    }

    @Override
    public void handleSoundStatus(byte status) {
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundRegistry.DAY_STALKER_CHAOS_STORM, this.getSoundSource(), 1f, 1f, false);
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.PLAYERS;
    }

    @Override
    public void applyDamageEffects(boolean wasHit, LivingEntity target) {
        if (wasHit) {
            target.push(0, 0.5f, 0);
        }
    }

    private PlayState idle(AnimationState<?> state) {
        if (this.getEmerge()) {
            state.getController().setAnimation(RawAnimation.begin().then("emerge3", Animation.LoopType.HOLD_ON_LAST_FRAME));
        } else {
            state.getController().setAnimation(RawAnimation.begin().then("idle", Animation.LoopType.LOOP));
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle", 0, this::idle));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }
}