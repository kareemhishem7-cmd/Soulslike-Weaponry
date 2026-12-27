package net.soulsweaponry.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.DraugrBoss;
import net.soulsweaponry.entity.mobs.DraugrBoss.States;
import net.soulsweaponry.entitydata.BleedData;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

import static net.soulsweaponry.entity.mobs.DraugrBoss.States;

public class DraugrBossGoal extends MeleeAttackGoal {

    // NOTE: Unlike Goal.java, MeleeAttackGoal.java ticks EVERY TICK, not every other tick.
    private final DraugrBoss boss;
    private int attackCooldown;
    private int specialCooldown;
    private int attackStatus;
    private int postureBreakTimer;
    private boolean hasPostureBroken;

    public DraugrBossGoal(DraugrBoss boss) {
        super(boss, 1D, false);
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public void reset(float cooldownModifier, boolean shieldUp) {
        this.attackStatus = 0;
        this.attackCooldown = (int)Math.floor((BossConfig.old_champions_remains_attack_cooldown_ticks * cooldownModifier) /
                this.boss.getHealth() <= this.boss.getMaxHealth() / 2.0F ? 2 : 1);
        this.boss.setState(States.IDLE);
        this.boss.updateDisableShield(false);
        this.boss.setShielding(shieldUp);
    }

    public boolean applyDamage(LivingEntity target, float baseDamage) {
        float modified = baseDamage * BossConfig.old_champions_remains_damage_modifier;
        if (this.boss.hasEffect(MobEffects.DAMAGE_BOOST)) {
            modified += 4 + Objects.requireNonNull(this.boss.getEffect(MobEffects.DAMAGE_BOOST)).getAmplifier() * 4;
        }
        return target.hurt(this.boss.level().damageSources().mobAttack(this.boss), modified);
    }

    @Override
    public void stop() {
        super.stop();
        this.boss.setAggressive(false);
        this.boss.updateDisableShield(false);
        this.reset(0, false);
    }

    protected boolean isInMeleeRange(LivingEntity target) {
        double distanceToEntity = this.boss.distanceToSqr(target);
        return distanceToEntity <= this.getSquaredMaxAttackDistance(target) * 2;
    }

    protected boolean isTargetRanged(LivingEntity target) {
        return target.getHandSlots().iterator().next().getItem() instanceof ProjectileWeaponItem;
    }

    //TODO move this into parent class when it is made
    protected double getSquaredMaxAttackDistance(LivingEntity target) {
        float reach = this.boss.getBbWidth() * 2.0F;
        return reach * reach + target.getBbWidth();
    }

    protected boolean isTargetHealing(LivingEntity target) {
        ItemStack stack = target.getHandSlots().iterator().next();
        if (target.isUsingItem()) {
            switch (stack.getUseAnimation()) {
                case EAT, DRINK -> {
                    return true;
                }
            }
        }
        return false;
    }

    private void randomAttack(@Nullable States specificAttack, LivingEntity target, boolean ignoreChecks) {
        if (target == null || specificAttack == States.IDLE) {
            this.boss.setState(States.IDLE);
            return;
        }
        int rand = this.boss.getRandom().nextInt(States.values().length);
        States attack = States.values()[rand];
        if (specificAttack != null) {
            attack = specificAttack;
        }
        double distanceToEntity = this.boss.distanceToSqr(target);
        if (this.boss.isShielding()) {
            switch (attack) {
                case COUNTER, SHIELD_BASH, GROUND_SLAM, PARRY -> {
                    if (this.isInMeleeRange(target)) {
                        this.boss.setState(attack);
                    }
                }
                case SHIELD_VAULT, LEAP -> {
                    if (distanceToEntity < 100f && !this.isInMeleeRange(target) || ignoreChecks) {
                        this.boss.setState(attack);
                    }
                }
                default -> this.boss.setState(States.IDLE);
            }
        } else {
            switch (attack) {
                case SWIPES, HEAVY -> {
                    if (this.isInMeleeRange(target)) {
                        this.boss.setState(attack);
                    }
                }
                case BACKSTEP -> {
                    if (this.isTargetRanged(target) || this.isInMeleeRange(target)) {
                        this.boss.setState(attack);
                    }
                }
                case BATTLE_CRY -> {
                    if (distanceToEntity < 240f && specialCooldown < 0) {
                        this.boss.setState(attack);
                    }
                }
                case RUN_THRUST -> {
                    if (distanceToEntity < 100f && !this.isInMeleeRange(target) || ignoreChecks) {
                        this.boss.setState(attack);
                    }
                }
                default -> this.boss.setState(States.IDLE);
            }
        }

    }

    public void tick() {
        if (this.boss.isSpawning() || this.boss.isDeadOrDying()) return;
        this.attackCooldown--;
        this.specialCooldown--;
        this.postureBreakTimer--;
        if (postureBreakTimer < -25) {
            postureBreakTimer = -5;
        }
        super.tick();
        LivingEntity target = this.boss.getTarget();
        if (target != null) {
            this.boss.setAggressive(true);

            if (this.boss.getHealth() <= this.boss.getMaxHealth() / 2.0F && !this.hasPostureBroken) {
                this.hasPostureBroken = true;
                this.postureBreakTimer = 50;
                this.boss.setPostureBroken(true);
                this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 20));
            }
            if (postureBreakTimer < 0) {
                this.boss.setPostureBroken(false);
            }
            if (this.boss.isPostureBroken()) return;

            if (this.isTargetHealing(target) && this.boss.getState().equals(States.IDLE) && !this.boss.isPostureBroken()) {
                if (this.boss.isShielding()) {
                    States[] leaps = {States.LEAP, States.SHIELD_VAULT};
                    this.randomAttack(leaps[this.boss.getRandom().nextInt(leaps.length)], target, true);
                } else {
                    this.randomAttack(States.RUN_THRUST, target, true);
                }
            }

            if (this.attackCooldown > 0 && !this.boss.isPostureBroken()) {
                this.boss.setState(States.IDLE);
            }
            if (this.attackCooldown < 0 && this.boss.getState().equals(States.IDLE) && !this.boss.isPostureBroken()) {
                this.randomAttack(null, target, false);
            }

            switch (this.boss.getState()) {
                case COUNTER -> this.singleTarget(target, 30, new int[]{18}, 20f, 0, true, true, true);
                case SHIELD_BASH -> this.singleTarget(target, 30, new int[]{18}, 10f, 4f, false, false, true);
                case SHIELD_VAULT -> this.leapAttack(target, 10f, true);
                case SWIPES -> {
                    int[] frames = {10, 18, 26};
                    this.singleTarget(target, 33, frames, 16f, 0, false, false, false);
                }
                case BACKSTEP -> this.backstep(target);
                case HEAVY -> this.heavyBlow(target);
                case GROUND_SLAM -> this.aoe(30, 14, 8f, 3f, List.of(), 4D, false);
                case PARRY -> this.parry(target);
                case BATTLE_CRY -> {
                    this.aoe(50, 30, 0, 0, List.of(MobEffects.MOVEMENT_SLOWDOWN, MobEffects.WEAKNESS), 10D, true);
                }
                case LEAP -> this.leapAttack(target, 18f, false);
                case RUN_THRUST -> this.runThrust(target);
                default -> this.boss.setState(States.IDLE);
            }
        }
    }

    private void singleTarget(LivingEntity target, int maxTicks, int[] frames, float damage, float knockback,
                              boolean applyBleed, boolean disableShield, boolean shieldUpWhenDone) {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20, false, true));
        if (disableShield) this.boss.updateDisableShield(true);
        for (int frame : frames) {
            if (attackStatus == frame && this.isInMeleeRange(target)) {
                if (this.applyDamage(target, damage)) {
                    this.boss.level().playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1f, 1f);
                    if (!this.boss.level().isClientSide) {
                        ParticleHandler.singleParticle(this.boss.level(), ParticleTypes.SWEEP_ATTACK, target.getX(), target.getEyeY(), target.getZ(), 0, 0, 0);
                    }
                    if (applyBleed) {
                        BleedData.addBleed(target, (int) BossConfig.old_champions_remains_bleed_applied);
                        target.addEffect(new MobEffectInstance(EffectRegistry.BLEED, 200, 0));
                    }
                    if (knockback > 0) {
                        double x = target.getX() - this.boss.getX();
                        double z = target.getZ() - this.boss.getZ();
                        target.knockback(knockback, -x, -z);
                    }
                }
            }
        }
        if (this.attackStatus >= maxTicks) {
            this.reset(1f, shieldUpWhenDone);
        }
    }

    private void leapAttack(LivingEntity target, float damage, boolean stunTarget) {
        this.attackStatus++;
        this.boss.updateDisableShield(true);
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20, false, true));
        if (attackStatus == 18) {
            double e = target.getX() - (this.boss.getX());
            double g = target.getZ() - this.boss.getZ();
            this.boss.push(e/4, 0.35D, g/4);
        }
        if (attackStatus == 26) {
            this.boss.level().playSound(null, target.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1f, 1f);
            if (this.isInMeleeRange(target)) {
                if (this.applyDamage(target, damage)) {
                    if (stunTarget) {
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 10));
                    }
                    if (!this.boss.level().isClientSide) {
                        ParticleHandler.particleSphereList(this.boss.level(), 10, target.getX(), target.getY(), target.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
                    }
                }
            }
        }
        if (this.attackStatus >= 35) {
            this.reset(0f, false);
        }
    }

    private void parry(LivingEntity target) {
        int[] frame = {26};
        this.singleTarget(target, 40, frame, 18f, 0, false, true, false);
        if (attackStatus == 8 && this.isInMeleeRange(target)) {
            if (!target.hasEffect(EffectRegistry.POSTURE_BREAK)) {
                this.boss.level().playSound(null, target.blockPosition(), SoundRegistry.POSTURE_BREAK_EVENT, SoundSource.HOSTILE, .5f, 1f);
            }
            target.addEffect(new MobEffectInstance(EffectRegistry.POSTURE_BREAK, 40, 0));
        }
    }

    private void aoe(int maxTicks, int frame, float damage, float knockback, List<Holder<MobEffect>> effects, double boxSize, boolean shieldUpWhenDone) {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20, false, true));
        if (!effects.isEmpty() && (attackStatus == 12 || attackStatus == 20)) this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.SWORD_HIT_SHIELD_EVENT, SoundSource.HOSTILE, 1f, 1f);
        if (attackStatus == frame) {
            if (damage > 0) {
                if (!this.boss.level().isClientSide) {
                    ParticleHandler.particleOutburstMap(this.boss.level(), 300, this.boss.getX(), this.boss.getY(), this.boss.getZ(), ParticleEvents.OBLITERATE_MAP, 1f);
                }
                this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 0.8f, 1f);
            }
            for (Entity entity : this.boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(boxSize))) {
                if (entity instanceof LivingEntity living) {
                    for (Holder<MobEffect> effect : effects) {
                        living.addEffect(new MobEffectInstance(effect, 200, 0));
                    }
                    if (damage > 0) {
                        this.applyDamage(living, damage);
                        double x = living.getX() - this.boss.getX();
                        double z = living.getZ() - this.boss.getZ();
                        living.knockback(knockback, -x, -z);
                    }
                }
            }
        }
        if (this.attackStatus >= maxTicks) {
            this.reset(2f, shieldUpWhenDone);
            if (!effects.isEmpty()) {
                this.specialCooldown = (int) BossConfig.old_champions_remains_special_cooldown_ticks;
            }
        }
    }

    private void backstep(LivingEntity target) {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20, false, true));
        if (attackStatus == 6) {
            double e = target.getX() - (this.boss.getX());
            double g = target.getZ() - this.boss.getZ();
            this.boss.push(-e/4, 0.35D, -g/4);
        }
        if (attackStatus >= 30) {
            this.reset(0f, true);
        }
    }

    private void runThrust(LivingEntity target) {
        this.attackStatus++;
        if (attackStatus <= 10) {
            this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 3));
        } else {
            this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20, false, true));
        }
        if (attackStatus == 13 && this.isInMeleeRange(target)) {
            if (this.applyDamage(target, 16f)) {
                BleedData.addBleed(target, (int) BossConfig.old_champions_remains_bleed_applied);
                target.addEffect(new MobEffectInstance(EffectRegistry.BLEED, 100, 0));
                this.boss.level().playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1f, 1f);
                if (!this.boss.level().isClientSide) {
                    ParticleHandler.singleParticle(this.boss.level(), ParticleTypes.SWEEP_ATTACK, target.getX(), target.getEyeY(), target.getZ(), 0, 0, 0);
                }
            }
        }
        if (attackStatus >= 23) {
            this.reset(1f, false);
        }
    }

    private void heavyBlow(LivingEntity target) {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20, false, true));
        if (attackStatus == 1 && target.blockPosition() != null) this.boss.setTargetPos(target.blockPosition());
        BlockPos pos = this.boss.getTargetPos();
        if (pos != null && isPosNotNullish(pos)) {
            this.boss.getLookControl().setLookAt(pos.getX(), pos.getY(), pos.getZ());
        }
        if (attackStatus == 24 && pos != null && isPosNotNullish(pos)) {
            this.boss.level().playSound(null, pos, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1f, 1f);
            if (!this.boss.level().isClientSide) {
                ParticleHandler.particleSphereList(this.boss.level(), 100, pos.getX(), pos.getY(), pos.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
            }
            for (Entity entity : this.boss.level().getEntities(this.boss, new AABB(pos).inflate(1D))) {
                if (entity instanceof LivingEntity living) {
                    this.applyDamage(living, 25f);
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                }
            }
        }
        if (attackStatus >= 40) {
            this.reset(1f, false);
        }
    }

    public static boolean isPosNotNullish(BlockPos pos) {
        return pos.getX() != 0 || pos.getY() != 0 || pos.getZ() != 0;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {}
}
