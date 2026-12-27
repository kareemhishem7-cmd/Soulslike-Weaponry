package net.soulsweaponry.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.NightShade;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;
import net.soulsweaponry.entity.projectile.ShadowOrb;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.particles.ParticleHandler;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;

public class NightShadeGoal extends Goal {

    private int attackCooldown;
    private int attackStatus;
    private final NightShade boss;

    public NightShadeGoal(NightShade boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean canUse() {
        LivingEntity target = this.boss.getTarget();
        return target != null && target.isAlive() && this.boss.canAttack(target) && this.boss.getRandom().nextInt(7) == 0 && !this.boss.isSpawning();
    }

    public boolean canContinueToUse() {
        return this.boss.getCharging() && this.boss.getTarget() != null && this.boss.getTarget().isAlive();
    }

    public void start() {
        LivingEntity livingEntity = this.boss.getTarget();
        if (livingEntity == null) return;
        Vec3 vec3d = livingEntity.getEyePosition();
        this.boss.getMoveControl().setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.0D);
        this.boss.setCharging(true);
    }

    public void stop() {
        this.boss.setCharging(false);
        this.reset(0);
    }

    private void reset(float cooldownModifier) {
        this.attackStatus = 0;
        this.attackCooldown = (int) Math.floor(BossConfig.frenzied_shade_cooldown * cooldownModifier);
    }

    private void damageTarget(LivingEntity target, float damage) {
        if (target instanceof NightShade) return;
        target.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(damage));
    }

    private float getModifiedDamage(float damage) {
        return damage * BossConfig.frenzied_shade_damage_modifier * (this.boss.isCopy() ? 0.35f : 1f);
    }

    private void randomAttack(LivingEntity target) {
        if (target == null) {
            this.boss.setAttackState(NightShade.AttackStates.IDLE);
            return;
        }
        int rand = this.boss.getRandom().nextInt(NightShade.AttackStates.values().length);
        NightShade.AttackStates attack = NightShade.AttackStates.values()[rand];
        switch (attack) {
            case GENERIC_CHARGE, AOE, BIG_SWIPES -> {
                this.boss.setCharging(true);
                this.boss.setAttackState(attack);
            }
            case THROW_MOONLIGHT, SHADOW_ORBS -> {
                if (!this.boss.isInWall()) {
                    this.boss.setCharging(true);
                    this.boss.setAttackState(attack);
                }
            }
            default -> this.boss.setAttackState(NightShade.AttackStates.IDLE);
        }
    }

    public void tick() {
        if (this.boss.isDeadOrDying() || this.boss.getAttackState().equals(NightShade.AttackStates.DUPLICATE) || this.boss.isSpawning()) {
            return;
        }
        attackCooldown--;
        LivingEntity target = this.boss.getTarget();
        if (target != null) {
            Vec3 vec3d = target.getEyePosition();
            if (this.attackCooldown > 0) {
                this.boss.setAttackState(NightShade.AttackStates.IDLE);
                this.moveRandomSpot(vec3d);
            }
            if (this.attackCooldown < 0 && this.boss.getAttackState().equals(NightShade.AttackStates.IDLE)) {
                this.randomAttack(target);
                this.boss.getMoveControl().setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.0D);
            }
            switch (this.boss.getAttackState()) {
                case BIG_SWIPES -> this.bigSwipes(target);
                case GENERIC_CHARGE -> this.genericCharge(target);
                case AOE -> this.aoe(target);
                case THROW_MOONLIGHT -> this.throwMoonlight(target);
                case SHADOW_ORBS -> {
                    this.boss.getNavigation().stop();
                    this.shadowBall(target);
                }
            }
        }
    }

    private void moveRandomSpot(Vec3 vec3d) {
        this.boss.getMoveControl().setWantedPosition(vec3d.x + this.boss.getRandom().nextInt(60) - 30, vec3d.y + this.boss.getRandom().nextInt(20) - 10, vec3d.z + this.boss.getRandom().nextInt(60) - 30, 1.5D);
    }

    private void bigSwipes(LivingEntity target) {
        this.attackStatus++;
        if (attackStatus == 1 && target.blockPosition() != null) this.boss.setTargetPos(target.blockPosition());
        if (DraugrBossGoal.isPosNotNullish(this.boss.getTargetPos())) {
            BlockPos pos = this.boss.getTargetPos();
            this.boss.getLookControl().setLookAt(pos.getX(), pos.getY(), pos.getZ());
            this.boss.getMoveControl().setWantedPosition(pos.getX() + 2.5f, pos.getY() + 2f, pos.getZ() + .5f, 3.0D);
            if (this.attackStatus == 9 || this.attackStatus == 16) {
                this.boss.level().playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1f, 1f);
                if (!this.boss.level().isClientSide) {
                    for (int i = 0; i < 3; i++) {
                        for (int j = -10; j <= 10; j++) {
                            ParticleHandler.singleParticle(this.boss.level(), ParticleTypes.GLOW, pos.getX(), pos.getY() + 0.3f + (float) i / 1.5f, pos.getZ() + (float) j / 10f, 0, 0, 0);
                        }
                    }
                }
                for (Entity entity : this.boss.level().getEntities(this.boss, new AABB(pos).inflate(2D))) {
                    if (entity instanceof LivingEntity living) {
                        this.damageTarget(living, 20f);
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
                    }
                }
            }
        }
        if (attackStatus >= 22) {
            this.reset(1f);
        }
    }

    private void genericCharge(LivingEntity target) {
        this.attackStatus++;
        Vec3 vec3d = target.getEyePosition();
        if (attackStatus == 1) {
            this.moveRandomSpot(vec3d);
        } else {
            this.boss.getMoveControl().setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 1.0D);
        }
        if (attackStatus > 6 && attackStatus % 2 == 0 && attackStatus <= 14) {
            for (Entity entity : this.boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(1D))) {
                if (entity instanceof LivingEntity living) {
                    this.damageTarget(living, this.attackStatus == 14 ? 18f : 12f);
                }
            }
        }
        if (attackStatus >= 20) {
            this.reset(1f);
        }
    }

    private void aoe(LivingEntity target) {
        this.attackStatus++;
        if (attackStatus == 1 && target.blockPosition() != null) this.boss.setTargetPos(target.blockPosition());
        if (DraugrBossGoal.isPosNotNullish(this.boss.getTargetPos())) {
            BlockPos pos = this.boss.getTargetPos();
            this.boss.getLookControl().setLookAt(pos.getX(), pos.getY(), pos.getZ());
            if (attackStatus < 10) {
                this.boss.getMoveControl().setWantedPosition(pos.getX(), pos.getY() + 10f, pos.getZ(), 3.0D);
            }
            if (attackStatus > 10) {
                this.boss.getMoveControl().setWantedPosition(pos.getX(), pos.getY(), pos.getZ(), 4.0D);
                if (attackStatus == 16) {
                    if (!this.boss.level().isClientSide) {
                        HashMap<ParticleOptions, Vec3> map = new HashMap<>();
                        map.put(ParticleTypes.LARGE_SMOKE, new Vec3(1, 1, 1));
                        map.put(ParticleTypes.SOUL_FIRE_FLAME, new Vec3(1, 1, 1));
                        ParticleHandler.particleOutburstMap(this.boss.level(), 600, this.boss.getX(), this.boss.getY(), this.boss.getZ(), map, 1f);
                    }
                    this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 0.8f, 1f);
                    for (Entity entity : this.boss.level().getEntities(this.boss, new AABB(pos).inflate(3D))) {
                        if (entity instanceof LivingEntity living) {
                            this.damageTarget(living, 25f);
                            double x = living.getX() - this.boss.getX();
                            double z = living.getZ() - this.boss.getZ();
                            living.knockback(2f, -x, -z);
                        }
                    }
                }
            }
        }
        if (attackStatus >= 22) {
            this.reset(1f);
        }
    }

    private void throwMoonlight(LivingEntity target) {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(target);
        this.boss.getNavigation().stop();
        if (attackStatus == 6) {
            double e = target.getX() - (this.boss.getX());
            double f = target.getY(0.5D) - this.boss.getY(1.0D);
            double g = target.getZ() - this.boss.getZ();
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.MOONLIGHT_BIG_EVENT, SoundSource.HOSTILE, 1f, 0.75f);
            MoonlightProjectile projectile = new MoonlightProjectile(EntityRegistry.VERTICAL_MOONLIGHT_ENTITY_TYPE, this.boss.level(), this.boss);
            projectile.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
            projectile.shoot(e, f, g, 1.5f, 1f);
            projectile.setBaseDamage(this.getModifiedDamage(25f));
            projectile.setDespawnParticleExpansion(0.5f);
            projectile.setAgeAndPoints(30, 150, (byte) 10);
            this.boss.level().addFreshEntity(projectile);
        }
        if (attackStatus >= 10) {
            this.reset(1f);
        }
    }

    private void shadowBall(LivingEntity target) {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(target);
        this.boss.getNavigation().stop();
        double e = target.getX() - (this.boss.getX());
        double f = target.getY(0.5D) - this.boss.getY(1.0D);
        double g = target.getZ() - this.boss.getZ();
        if (attackStatus >= 6 && attackStatus <= 15) {
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1f, 1f);
            ShadowOrb orb = new ShadowOrb(this.boss.level(), this.boss, new Vec3(e, f, g), List.of());
            orb.setPos(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
            orb.shoot(e, f, g, 2f, 1f);
            this.boss.level().addFreshEntity(orb);
        }
        if (attackStatus == 16) {
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.MOONLIGHT_BIG_EVENT, SoundSource.HOSTILE, 1f, 1f);
            MoonlightProjectile projectile = new MoonlightProjectile(EntityRegistry.MOONLIGHT_BIG_ENTITY_TYPE, this.boss.level(), this.boss);
            projectile.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
            projectile.shoot(e, f, g, 2f, 1f);
            projectile.setAgeAndPoints(30, 75, (byte) 4);
            projectile.setBaseDamage(this.getModifiedDamage(18f));
            this.boss.level().addFreshEntity(projectile);
        }
        if (attackStatus >= 25) {
            this.reset(1f);
        }
    }
}
