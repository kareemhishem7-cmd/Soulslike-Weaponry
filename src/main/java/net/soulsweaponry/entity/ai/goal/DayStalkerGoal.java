package net.soulsweaponry.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.math.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.DayStalker;
import net.soulsweaponry.entity.mobs.NightProwler;
import net.soulsweaponry.entity.mobs.WarmthEntity;
import net.soulsweaponry.entity.projectile.GrowingFireball;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;
import net.soulsweaponry.entity.projectile.UntargetableFireball;
import net.soulsweaponry.entity.projectile.noclip.AirCombustion;
import net.soulsweaponry.entity.projectile.noclip.DamagingWarmupEntityEvents;
import net.soulsweaponry.entity.projectile.noclip.FlamePillar;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.CustomDeathHandler;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DayStalkerGoal extends MeleeAttackGoal {

    private final DayStalker boss;
    private int attackCooldown;
    private int specialCooldown;
    private int attackStatus;
    private int attackLength;
    private final int[] flamethrowerMeleeFrames = {18, 27, 41, 50, 58, 63};
    private float attackRotation;
    private double targetMaxY;
    private boolean hasExploded;
    //private int flightTimer; Testing only
    private int changeFlightTargetTimer;
    private Vec3 flightPosAdder;
    private float flyY = 6f;
    private float fallDistance = 0;

    public DayStalkerGoal(DayStalker boss, double speed, boolean pauseWhenMobIdle) {
        super(boss, speed, pauseWhenMobIdle);
        this.boss = boss;
    }

    /*
    * When issuing an attack, it periodically syncronises with the boss how much time that
    * is left before the animation is over. This way, if it is interrupted, the animation will go on,
    * and the next attack will have its cooldown set to how much time was left until the animation
    * is finished.
    *
    * Example:
    * Day Stalker uses an attack with 60 ticks as animation time, but the target gets in creative mode
    * or dies at 25 ticks. 35 ticks is saved in the boss class and reduced in the tickMovement or mobTick
    * method. When the AI kicks up again, it checks whether that saved cooldown is being reduced or not
    * before doing any further action.
    */

    @Override
    public boolean canUse() {
        if (this.boss.isFlying() && this.boss.getTarget() != null) {
            return true;
        }
        return super.canUse();
    }

    @Override
    public void stop() {
        super.stop();
        int remainingTicks = this.attackLength - this.attackStatus;
        if (remainingTicks > 0) this.boss.setWaitAnimation(true);
        this.boss.setRemainingAniTicks(remainingTicks);
        this.attackCooldown = 20;
        this.specialCooldown = 20;
        this.attackStatus = 0;
        this.attackLength = 0;
        this.boss.setParticleState(0);
        this.hasExploded = false;
        this.boss.setFlying(false);
        this.changeFlightTargetTimer = 0;
        this.flyY = 6f;
        this.fallDistance = 0;
        this.boss.flightTimer = 0;
    }

    private void checkAndSetAttack(LivingEntity target) {
        double distanceToEntity = this.boss.distanceToSqr(target);
        int rand = this.boss.getRandom().nextInt(DayStalker.ATTACKS_LENGTH);
        DayStalker.Attacks attack = DayStalker.Attacks.values()[rand];
        switch (attack) {
            case AIR_COMBUSTION -> this.boss.setAttackAnimation(attack);
            case BLAZE_BARRAGE, SUNFIRE_RUSH -> {
                if ((this.boss.isFlying() || this.boss.isPhaseTwo()) && !this.isInMeleeRange(target)) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case CONFLAGRATION -> {
                if (this.boss.isFlying() || (this.boss.isPhaseTwo() && this.specialCooldown <= 0)) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case DECIMATE, DAWNBREAKER -> {
                if ((this.isInMeleeRange(target) && !this.boss.isFlying()) || this.boss.isPhaseTwo()) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case FLAMES_EDGE -> {
                if (distanceToEntity < (this.boss.isPhaseTwo() ? 80D : 55D) && !this.boss.isFlying()) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case CHAOS_STORM -> {
                if (!this.boss.isFlying() && distanceToEntity < 80D && this.specialCooldown <= 0) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case FLAMETHROWER -> {
                if ((this.boss.isFlying() || this.boss.isPhaseTwo()) && distanceToEntity < 260D) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case RADIANCE -> {
                if (this.boss.isPhaseTwo()) {
                    if (this.isInMeleeRange(target) && this.specialCooldown <= 0) {
                        this.boss.setAttackAnimation(attack);
                    }
                }
            }
            case WARMTH -> {
                if (this.boss.isPhaseTwo() && this.specialCooldown <= 0 && this.boss.getRandom().nextBoolean()) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case OVERHEAT, INFERNO -> {
                if (this.boss.isPhaseTwo() && distanceToEntity < 200D) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case FLAMES_REACH -> {
                if (!this.boss.isFlying() && distanceToEntity < (this.boss.isPhaseTwo() ? 140D : 120)) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case SKY_HIGH -> {
                if (this.boss.isPhaseTwo() && this.specialCooldown <= 0) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            default -> this.boss.setAttackAnimation(DayStalker.Attacks.IDLE);
        }
    }

    @Override
    public void tick() {
        if (this.boss.getRemainingAniTicks() > 0 || this.boss.getAttackAnimation().equals(DayStalker.Attacks.SPAWN)) {
            return;
        }
        if (this.boss.isInitiatingPhaseTwo()) {
            this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 255));
            return;
        }
        this.attackCooldown = Math.max(this.attackCooldown - 1, 0);
        this.specialCooldown = Math.max(this.specialCooldown - 1, 0);
        if (!this.boss.isFlying() && this.boss.shouldChaseTarget()) {
            super.tick();
        }
        //NOTE: For testing purposes only.
        /*
        *
        if (!this.boss.isPhaseTwo()) {
            if (this.flightTimer == 0 && this.boss.getRandom().nextInt(4 ) == 1) {
                this.flightTimer = 1;
                this.boss.setFlying(true);
            }
            if (this.flightTimer >= 1) {
                this.flightTimer++;
                if (flightTimer >= 300) {
                    this.boss.setFlying(false);
                    this.flightTimer = 0;
                }
            }
        }
        * */
        LivingEntity target = this.boss.getTarget();
        if (target != null) {
            if (!this.boss.isPhaseTwo()) {
                this.tickPartnerSwitch();
            }
            if (this.boss.isFlying()) {
                this.moveAboveTarget(target);
            }
            double distanceToEntity = this.boss.distanceToSqr(target);
            if (this.attackCooldown <= 0 && this.boss.getAttackAnimation().equals(DayStalker.Attacks.IDLE)) {
                this.checkAndSetAttack(target);
            }
            switch (this.boss.getAttackAnimation()) {
                case AIR_COMBUSTION -> {
                    this.attackLength = 55;
                    this.airCombustion(target);
                }
                case DECIMATE -> {
                    this.attackLength = 60;
                    this.decimate(target);
                }
                case DAWNBREAKER -> {
                    this.attackLength = 40;
                    this.dawnbreaker(target);
                }
                case CHAOS_STORM -> {
                    this.attackLength = 90;
                    this.chaosStorm();
                }
                case FLAMETHROWER -> {
                    this.attackLength = 90;
                    this.flamethrower(target, distanceToEntity);
                }
                case SUNFIRE_RUSH -> {
                    this.attackLength = 117;
                    this.sunfireRush(target);
                }
                case CONFLAGRATION -> {
                    this.attackLength = this.boss.isPhaseTwo() ? 140 : 60;
                    this.conflagration(target);
                }
                case BLAZE_BARRAGE -> {
                    this.attackLength = 100;
                    this.blazeBarrage(target);
                }
                case FLAMES_EDGE -> {
                    this.attackLength = this.boss.isPhaseTwo() ? 90 : 60;
                    this.flamesEdge();
                }
                case RADIANCE -> {
                    this.attackLength = 120;
                    this.radiance();
                }
                case WARMTH -> {
                    this.attackLength = 100;
                    this.warmth();
                }
                case OVERHEAT -> {
                    this.attackLength = 100;
                    this.overheat(target);
                }
                case INFERNO -> {
                    this.attackLength = 160;
                    this.inferno();
                }
                case FLAMES_REACH -> {
                    this.attackLength = 60;
                    this.flamesReach(target, distanceToEntity);
                }
                case SKY_HIGH -> {
                    this.attackLength = 210;
                    this.skyHigh();
                }
            }
        }
    }

    /**
     * The timer for when the bosses should switch between flying and on ground
     * is built-in here.
     */
    private void tickPartnerSwitch() {
        int timer = Math.max(0, this.boss.flightTimer--);
        NightProwler partner;
        if (!this.boss.level().isClientSide && (partner = this.boss.getPartner((ServerLevel) this.boss.level())) != null) {
            if (timer == 0) {
                partner.setFlying(!partner.isFlying());
                this.boss.setFlying(!this.boss.isFlying());
                this.boss.flightTimer = (int) BossConfig.duo_fight_time_before_switch;
            } else if (partner.isFlying() == this.boss.isFlying()) {
                boolean bl = this.boss.getRandom().nextBoolean();
                this.boss.setFlying(bl);
                partner.setFlying(!bl);
                this.boss.flightTimer = (int) BossConfig.duo_fight_time_before_switch;
            }
        }
    }

    private Vec3 randomizeVecAdder() {
        return new Vec3(this.boss.getRandom().nextIntBetweenInclusive(3, 10) * (this.boss.getRandom().nextBoolean() ? -1 : 1), 0, this.boss.getRandom().nextIntBetweenInclusive(3, 10) * (this.boss.getRandom().nextBoolean() ? -1 : 1));
    }

    private void moveAboveTarget(LivingEntity target) {
        this.boss.getLookControl().setLookAt(target);
        this.boss.lookAt(target, this.boss.getHeadRotSpeed(), this.boss.getMaxHeadXRot());
        Vec3 vec3d = this.boss.getDeltaMovement().multiply(0.8f, 0.6f, 0.8f);
        double d = vec3d.y;
        if (this.boss.getY() < target.getY() || this.boss.getY() < target.getY() + this.flyY) {
            d = Math.max(0.0, d);
            d += 0.3 - d * (double)0.6f;
        }
        vec3d = new Vec3(vec3d.x, d, vec3d.z);
        if (this.flightPosAdder != null) {
            this.changeFlightTargetTimer++;
            if (this.changeFlightTargetTimer >= 40) {
                this.flightPosAdder = this.randomizeVecAdder();
                this.changeFlightTargetTimer = 0;
            }
        } else {
            this.flightPosAdder = this.randomizeVecAdder();
        }
        Vec3 vec3d2 = new Vec3(target.getX() - this.boss.getX() + this.flightPosAdder.x, 0.0, target.getZ() - this.boss.getZ() + this.flightPosAdder.z);
        if (vec3d2.horizontalDistanceSqr() > 9.0) {
            Vec3 vec3d3 = vec3d2.normalize();
            vec3d = vec3d.add(vec3d3.x * 0.3 - vec3d.x * 0.6, 0.0, vec3d3.z * 0.3 - vec3d.z * 0.6);
        }
        this.boss.setDeltaMovement(vec3d);
    }

    private void checkAndReset(int attackCooldown, int specialCooldown) {
        if (this.attackStatus > this.attackLength) {
            this.attackStatus = 0;
            this.attackCooldown = Mth.floor((double)attackCooldown
                    * (this.boss.isPhaseTwo() ? BossConfig.day_stalker_cooldown_modifier_phase_2 : BossConfig.day_stalker_cooldown_modifier_phase_1));
            if (specialCooldown != 0) this.specialCooldown = Mth.floor((double)specialCooldown
                    * (this.boss.isPhaseTwo() ? BossConfig.day_stalker_special_cooldown_modifier_phase_2 : BossConfig.day_stalker_special_cooldown_modifier_phase_1));
            this.attackLength = 0;
            this.boss.setAttackAnimation(DayStalker.Attacks.IDLE);
            this.boss.setChaseTarget(true);
            this.hasExploded = false;
            this.flyY = 6f;
            this.fallDistance = 0;
        }
    }

    private float getModifiedDamage(float damage) {
        return damage * BossConfig.day_stalker_damage_modifier;
    }

    private boolean damageTarget(LivingEntity target, float damage) {
        if (this.boss.isPartner(target) || target instanceof WarmthEntity) {
            return false;
        }
        if (target.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(damage))) {
            if (this.boss.isEmpowered()) {
                target.igniteForSeconds(2);
            }
            return true;
        }
        return false;
    }

    private void airCombustion(LivingEntity target) {
        this.attackStatus++;
        if (this.attackStatus < 24 && target.blockPosition() != null) {
            this.boss.setTargetPos(new BlockPos(target.getBlockX(), target.getBlockY(), target.getBlockZ()));
        }
        this.boss.setChaseTarget(false);
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 255));
        this.boss.getLookControl().setLookAt(this.boss.getTargetPos().getCenter());
        if (this.attackStatus == 25) {
            Vec3 pos = Vec3.atCenterOf(this.boss.getTargetPos());
            AirCombustion airCombustion = new AirCombustion(this.boss.level(), this.boss, this.getModifiedDamage(35f), this.boss.isPhaseTwo() ? 5f : 3f, 12);
            airCombustion.setPosRaw(pos.x, pos.y, pos.z);
            airCombustion.setEmpowered(this.boss.isEmpowered());
            this.boss.level().addFreshEntity(airCombustion);
        }
        this.checkAndReset(15, 0);
    }

    private void decimate(LivingEntity target) {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 255));
        this.boss.getLookControl().setLookAt(target);
        if (this.attackStatus == 17) {
            this.playSound(this.boss.blockPosition(), SoundRegistry.DAY_STALKER_DECIMATE, 1f, 1f);
        }
        if (this.attackStatus == 29) {
            if (this.isInMeleeRange(target)) {
                if (this.damageTarget(target, 30f)) {
                    target.push(0, 1D, 0);
                }
            }
            if (this.boss.isPhaseTwo()) {
                float rotation = (float) Math.toDegrees(Mth.atan2(target.getZ() - this.boss.getZ(), target.getX() - this.boss.getX()));
                WeaponUtil.doConsumerOnLine(this.boss.level(), rotation, this.boss.position(), 4, 16, 1.25f, (Vec3 vec, Integer warmup, Float yaw) -> this.boss.level().setBlockAndUpdate(BlockPos.containing(vec), Blocks.FIRE.defaultBlockState()));
            }
        }
        if (this.attackStatus == 42) {
            boolean phase2 = this.boss.isPhaseTwo();
            this.shootSunlight(target, phase2 ? 1 : 0, phase2 ? 25f : 15f, 0);
        }
        this.checkAndReset(30, 0);
    }

    private void shootProjectile(LivingEntity target, Projectile projectile, SoundEvent sound) {
        double x = target.getX() - (this.boss.getX());
        double y = target.getEyeY() - this.boss.getY(1f);
        double z = target.getZ() - this.boss.getZ();
        this.boss.level().playSound(null, this.boss.blockPosition(), sound, SoundSource.HOSTILE, 1f, 1f);
        if (target.blockPosition() != null) this.boss.level().playSound(null, target.blockPosition(), sound, SoundSource.HOSTILE, 1f, 1f);
        projectile.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
        projectile.shoot(x, y, z, 1.5f, 1f);
        this.boss.level().addFreshEntity(projectile);
    }

    private void chaosStorm() {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 255));
        this.mob.getNavigation().stop();
        boolean phase2 = this.boss.isPhaseTwo();
        if (this.attackStatus == 18) {
            this.playSound(this.boss.blockPosition(), SoundEvents.GUARDIAN_ATTACK, 1f, 1f);
            int i = 0;
            List<BlockPos> list = new ArrayList<>();
            list.add(new BlockPos(0, 0, 0));
            float radius = phase2 ? 2.1f : 1.85f;
            while (i < (phase2 ? 32 : 16)) {
                int x = this.boss.getBlockX() + this.boss.getRandom().nextInt(16) - 8;
                int y = this.boss.getBlockY();
                int z = this.boss.getBlockZ() + this.boss.getRandom().nextInt(16) - 8;
                BlockPos pos = new BlockPos(x, y, z);
                for (BlockPos listPos : list) {
                    if (listPos != pos) {
                        FlamePillar pillar = new FlamePillar(this.boss.level(), this.boss, radius, i * 2, this.boss.isPhaseTwo() ? DamagingWarmupEntityEvents.SPAWN_MOLTEN_METAL : DamagingWarmupEntityEvents.SPAWN_FIRE);
                        pillar.setOtherAttributes(new DamagingWarmupEntityEvents.OtherAttributes(this.getModifiedDamage(6f), 3f));
                        pillar.setBaseDamage(this.getModifiedDamage(48f));
                        pillar.setPosRaw(x, y, z);
                        this.boss.level().addFreshEntity(pillar);
                        i++;
                    }
                }
            }
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 10 : 40, this.boss.isPhaseTwo() ? 0 : 60);
    }

    private void dawnbreaker(LivingEntity target) {
        this.attackStatus++;
        this.mob.getNavigation().stop();
        if (this.attackStatus == 11 || this.attackStatus == 21) {
            this.playSound(null, SoundEvents.PLAYER_ATTACK_SWEEP, 1f, 1f);
            if (this.isInMeleeRange(target)) {
                this.damageTarget(target, 10f + (float)this.attackStatus/2f);
                if (!this.boss.level().isClientSide) {
                    ParticleHandler.singleParticle(this.boss.level(), ParticleTypes.SWEEP_ATTACK, target.getX(), target.getEyeY(), target.getZ(), 0, 0, 0);
                }
            }
            if (this.boss.isPhaseTwo()) {
                this.shootSunlight(target, 0, 20f, 0);
            }
        }
        if (this.attackStatus == 32) {
            this.playSound(null, SoundEvents.PLAYER_ATTACK_SWEEP, 1f, 0.75f);
            if (this.isInMeleeRange(target)) {
                this.damageTarget(target, 25f);
                if (!this.boss.level().isClientSide) {
                    ParticleHandler.singleParticle(this.boss.level(), ParticleTypes.SWEEP_ATTACK, target.getX(), target.getEyeY(), target.getZ(), 0, 0, 0);
                }
            }
            if (this.boss.isPhaseTwo()) {
                this.shootSunlight(target, 2, 30f, 0);
            }
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 10 : 20, 0);
    }

    private void shootSunlight(LivingEntity target, int typeIndex, float damage, int rotationDegrees) {
        if (typeIndex == 0) {
            MoonlightProjectile projectile = this.getMoonlightProjectile(EntityRegistry.SUNLIGHT_PROJECTILE_SMALL, damage, rotationDegrees, 15, 30, 2, 20);
            this.shootProjectile(target, projectile, SoundEvents.BLAZE_SHOOT);
        } else if (typeIndex == 1) {
            MoonlightProjectile projectile = this.getMoonlightProjectile(EntityRegistry.SUNLIGHT_PROJECTILE_BIG, damage, rotationDegrees, 30, 75, 2, 40);
            this.shootProjectile(target, projectile, SoundEvents.BLAZE_SHOOT);
        } else {
            MoonlightProjectile projectile = this.getMoonlightProjectile(EntityRegistry.VERTICAL_SUNLIGHT_PROJECTILE, damage, rotationDegrees, 30, 150, 5, 60);
            projectile.setDespawnParticleExpansion(0.5f);
            this.shootProjectile(target, projectile, SoundEvents.BLAZE_SHOOT);
        }
    }

    private MoonlightProjectile getMoonlightProjectile(EntityType<? extends MoonlightProjectile> type, float damage, int rotationDegrees, int maxAge, int explosionParticleCount, int trailParticleCount, int fireTicksApplied) {
        MoonlightProjectile projectile = new MoonlightProjectile(type, this.boss.level(), this.boss);
        if (this.boss.isEmpowered()) projectile.setAppliedEffectDuration(fireTicksApplied);
        projectile.setAgeAndPoints(maxAge, explosionParticleCount, (byte) trailParticleCount);
        projectile.setBaseDamage(this.getModifiedDamage(damage));
        projectile.setModelRotation(rotationDegrees);
        projectile.setDespawnParticle(ParticleTypes.FLAME);
        projectile.setTrailParticle(ParticleTypes.WAX_ON);
        return projectile;
    }

    private void flamethrower(LivingEntity target, double distance) {
        this.attackStatus++;
        if (this.attackStatus >= 20 && this.attackStatus < 65 && target.blockPosition() != null) {
            BlockPos targetPos;
            double length = 260D;
            if (distance < length) {
                this.boss.setFlamethrowerTarget(target.blockPosition());
                targetPos = new BlockPos(target.getBlockX(), (int) target.getY(0.5D), target.getBlockZ());
            } else {
                double x = target.getBlockX() - this.boss.getBlockX();
                double y = target.getY(0.5D) - this.boss.getBlockY();
                double z = target.getBlockZ() - this.boss.getBlockZ();
                int newX = Mth.floor(this.getPointBetweenTwoPos(length, distance, x, this.boss.getBlockX()));
                int newY = Mth.ceil(this.getPointBetweenTwoPos(length, distance, y, this.boss.getBlockY()));
                int newZ = Mth.floor(this.getPointBetweenTwoPos(length, distance, z, this.boss.getBlockZ()));
                targetPos = new BlockPos(newX, newY, newZ);
                this.boss.setFlamethrowerTarget(targetPos);
            }
            this.boss.setParticleState(1);
            if (this.attackStatus % 4 == 0) {
                AABB box = new AABB(targetPos.getCenter(), this.boss.position()).inflate(1D);
                for (Entity entity : this.boss.level().getEntities(this.boss, box)) {
                    if (entity instanceof LivingEntity living && !this.boss.isPartner(living)) {
                        living.hurt(this.boss.damageSources().magic(), this.getModifiedDamage(this.boss.isPhaseTwo() ? 2f : 1f));
                        living.igniteForSeconds(3);
                    }
                }
                this.playSound(targetPos, SoundEvents.BLAZE_SHOOT, 0.9f, 1f);
            }
            if (this.boss.isPhaseTwo()) {
                for (int frame : this.flamethrowerMeleeFrames) {
                    if (this.attackStatus == frame) {
                        this.aoeMelee(target, distance, 2D, 15f);
                        this.playSound(null, SoundEvents.PLAYER_ATTACK_SWEEP, 1f, 1f);
                    }
                }
            }
        }
        if (this.attackStatus >= 65) {
            this.boss.setParticleState(0);
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 10 : 50, 0);
    }

    /**
     * Returns one of the necessary values to calculate a new point between two points.
     * Used when calculating a new target position between the boss and the other target
     * if the target is too far away.
     *
     * @param maxDistance Max distance outwards the new point will be calculated at
     * @param currentDistance Current distance between the target and the boss
     * @param vecValToTarget Vector value calculated beforehand between the target and the boss.
     * Example: double x = target.getBlockX() - this.boss.getBlockX();
     * @return One of the new position values, example x.
     */
    private double getPointBetweenTwoPos(double maxDistance, double currentDistance, double vecValToTarget, int origin) {
        return origin + (maxDistance/currentDistance) * vecValToTarget;
    }

    /**
     * Returns a new rounded block position between the target and the boss based on the max distance input.
     *
     * @param maxDistance Max distance outwards the new point will be calculated at
     * @param currentDistance Current distance between the target and the boss
     * @param vecToTarget Vector between the boss and target
     * @return A rounded Block Position
     */
    private BlockPos getPosBetweenTwoPos(double maxDistance, double currentDistance, Vec3 vecToTarget) {
        int newX = Mth.floor(this.getPointBetweenTwoPos(maxDistance, currentDistance, vecToTarget.x(), this.boss.getBlockX()));
        int newY = Mth.floor(this.getPointBetweenTwoPos(maxDistance, currentDistance, vecToTarget.y(), this.boss.getBlockY()));
        int newZ = Mth.floor(this.getPointBetweenTwoPos(maxDistance, currentDistance, vecToTarget.z(), this.boss.getBlockZ()));
        return new BlockPos(newX, newY, newZ);
    }

    /**
     * Damages all living entities within a position determined by whether the original target was within melee attack
     * distance or not. If it was within attack range, the box would expand at the target's position. If not, a position
     * would be calculated between the original target and the boss.
     * @param target Original target
     * @param distanceToTarget Distance to original target
     * @param expansion Box that looks for entities expansion range
     * @param damage Damage to be done to all entities in the box
     */
    private void aoeMelee(LivingEntity target, double distanceToTarget, double expansion, float damage) {
        double maxDistance = this.boss.distanceToSqr(target);
        BlockPos pos;
        if (this.isInMeleeRange(target)) {
            pos = target.blockPosition();
        } else {
            double x = target.getBlockX() - this.boss.getBlockX();
            double y = target.getEyeY() - this.boss.getBlockY();
            double z = target.getBlockZ() - this.boss.getBlockZ();
            pos = this.getPosBetweenTwoPos(maxDistance, distanceToTarget, new Vec3(x, y, z));
        }
        for (Entity entity : this.boss.level().getEntities(this.boss, new AABB(pos).inflate(expansion))) {
            if (entity instanceof LivingEntity living) {
                this.damageTarget(living, damage);
            }
        }
    }

    private void sunfireRush(LivingEntity target) {
        this.attackStatus++;
        if (this.attackStatus == 45 || this.attackStatus == 60) {
            this.shootSunlight(target, 0, 15f, 0);
        } else if (this.attackStatus == 71) {
            this.shootSunlight(target, 1, 20f, -45);
        } else if (this.attackStatus == 83) {
            this.shootSunlight(target, 1, 20f, 45);
        } else if (this.attackStatus == 96) {
            this.shootSunlight(target, 2, 25f, 0);
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 10 : 70, 0);
    }

    private void conflagration(LivingEntity target) {
        this.attackStatus++;
        boolean phase2 = this.boss.isPhaseTwo();
        if (!phase2) {
            if (this.attackStatus >= 20 && this.attackStatus <= 40 && this.attackStatus % 4 == 0) {
                double f = target.getX() - this.boss.getX();
                double g = target.getY(0.5) - (this.boss.getEyeY() + 1.5D);
                double h = target.getZ() - this.boss.getZ();
                UntargetableFireball fireballEntity = new UntargetableFireball(this.boss.level(), this.boss, new Vec3(f, g, h), 2);
                fireballEntity.setPos(this.boss.getX(), this.boss.getEyeY() + 1D, fireballEntity.getZ());
                this.boss.level().addFreshEntity(fireballEntity);
            }
        } else {
            this.boss.getNavigation().stop();
            if (this.attackStatus == 15) {
                GrowingFireball fireballEntity = new GrowingFireball(this.boss.level(), this.boss);
                fireballEntity.setPos(this.boss.getX(), this.boss.getEyeY() + 4D, this.boss.getZ());
                fireballEntity.setTargetUuid(target.getUUID());
                fireballEntity.setRadiusGrowth(5f / (float) fireballEntity.getMaxAge());
                this.boss.level().addFreshEntity(fireballEntity);
            }
        }
        this.checkAndReset(phase2 ? 20 : 80, phase2 ? 160 : 0);
    }

    private void blazeBarrage(LivingEntity target) {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        for (int i = 0; i < (this.boss.isPhaseTwo() ? 2 : 1); i++) {
            double x = target.getX() - (this.boss.getX());
            double y = target.getEyeY() - this.boss.getY(1f);
            double z = target.getZ() - this.boss.getZ();
            Vec3 vec3d = this.boss.getViewVector(1.0f);
            SmallFireball fireball = new SmallFireball(this.boss.level(), this.boss.getX(), this.boss.getY(), this.boss.getZ(), new Vec3(x, y, z));
            fireball.setPos(this.boss.getX() + vec3d.x * this.boss.getRandom().nextInt(6) * (this.boss.getRandom().nextBoolean() ? -1 : 1),
                    this.boss.getY(0.5) + this.boss.getRandom().nextInt(4) - 1,
                    this.boss.getZ() + vec3d.z * this.boss.getRandom().nextInt(6) * (this.boss.getRandom().nextBoolean() ? -1 : 1));
            this.boss.level().addFreshEntity(fireball);
            if (this.attackStatus % 4 == 0) this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1f, 1f);
        }
        this.checkAndReset(40, 0);
    }

    private void flamesEdge() {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        if (!this.boss.isPhaseTwo()) {
            this.boss.setFlamesEdgeRadius(6f);
            if (this.attackStatus >= 5 && this.attackStatus < 22) {
                this.boss.setParticleState(2);
            } else if (this.attackStatus >= 22 && this.attackStatus <= 24) {
                this.boss.setParticleState(3);
            } else if (this.attackStatus >= 25) {
                this.boss.setParticleState(0);
            }
            if (this.attackStatus == 22) {
                this.playSound(null, SoundRegistry.DAY_STALKER_FLAMES_EDGE_NORMAL, 1f, 1f);
                this.aoe(4.3D, 35f, 1f);
            }
        } else {
            this.boss.setFlamesEdgeRadius(8f);
            if (this.attackStatus >= 20 && this.attackStatus < 41) {
                this.boss.setParticleState(2);
            } else if (this.attackStatus >= 41 && this.attackStatus <= 43) {
                this.boss.setParticleState(3);
            } else if (this.attackStatus >= 44) {
                this.boss.setParticleState(0);
            }
            if (this.attackStatus == 41) {
                this.playSound(null, SoundRegistry.DAY_STALKER_FLAMES_EDGE_EMPOWERED, 1f, 1f);
                this.aoe(6.2D, 40f, 1.5f);
            }
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 10 : 30, 0);
    }

    public void aoe(double expansion, float damage, float knockback) {
        for (Entity entity : this.boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(expansion))) {
            if (entity instanceof LivingEntity target) {
                if (this.damageTarget(target, damage) && knockback > 0) {
                    double x = target.getX() - this.boss.getX();
                    double z = target.getZ() - this.boss.getZ();
                    target.knockback(knockback, -x, -z);
                }
            }
        }
    }

    private void radiance() {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        if (this.attackStatus == 75) {
            this.playSound(null, SoundRegistry.DAY_STALKER_RADIANCE, 1f, 1f);
        }
        if (this.attackStatus == 80) {
            CustomDeathHandler.deathExplosionEvent(this.boss.level(), this.boss.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleTypes.LARGE_SMOKE, ParticleTypes.FLAME);
            this.aoe(4D, 60f, 4f);
        }
        this.checkAndReset(40, 140);
    }

    private void warmth() {
        this.attackStatus++;
        if (this.attackStatus == 84) {
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1f, 1f);
            for (int i = 0; i < 4; i++) {
                WarmthEntity entity = new WarmthEntity(EntityRegistry.WARMTH_ENTITY, this.boss.level());
                Vec3 pos = new Vec3(this.boss.getX() + this.boss.getRandom().nextIntBetweenInclusive(2, 5) * (this.boss.getRandom().nextBoolean() ? -1 : 1),
                        this.boss.getY() + this.boss.getRandom().nextInt(4) + 2,
                        this.boss.getZ() + this.boss.getRandom().nextIntBetweenInclusive(2, 5) * (this.boss.getRandom().nextBoolean() ? -1 : 1));
                entity.setPos(this.getAirBlockPos(pos, 0));
                this.boss.level().addFreshEntity(entity);
            }
        }
        this.checkAndReset(20, 160);
    }

    private void overheat(LivingEntity target) {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        if (this.attackStatus == 1) {
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.OVERHEAT_CHARGE_EVENT, SoundSource.HOSTILE, 1f, 1f);
            this.boss.level().playSound(null, target.blockPosition(), SoundRegistry.OVERHEAT_CHARGE_EVENT, SoundSource.HOSTILE, 1f, 1f);
        }
        if (this.attackStatus <= 57) {
            this.targetMaxY = Math.min(target.getY(), this.boss.getY());
            this.attackRotation = (float) Math.toDegrees(Mth.atan2(target.getZ() - this.boss.getZ(), target.getX() - this.boss.getX()));
        }
        if (this.attackStatus == 67 && this.attackRotation != 0 && this.targetMaxY != 0) {
            float yaw = this.attackRotation;
            Vec3 origin = this.boss.position();
            Level world = this.boss.level();
            double maxYOffset = 10;
            int amount = 20;
            float spacing = 2f;
            int spreadCount = 4; // lines to each side

            // right direction from yaw
            float rad = (float) Math.toRadians(yaw);
            Vec3 forward = new Vec3(Math.cos(rad), 0, Math.sin(rad));
            Vec3 rightDir = forward.cross(new Vec3(0, 1, 0)).normalize();

            // loop offsets
            for (int i = -spreadCount; i <= spreadCount; i++) {
                Vec3 start = origin.add(rightDir.scale(i * spacing)); // flip with -i
                int finalI = i;
                WeaponUtil.doConsumerOnLine(world, yaw, start, maxYOffset, amount, spacing, ((vec3d, warmup, y) -> this.spawnFlamePillar(vec3d, -6 + Math.abs(finalI * 6), y)));
            }
        }
        this.checkAndReset(40, 0);
    }

    private void inferno() {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        if (this.attackStatus == 23) {
            this.playSound(null, SoundEvents.BLAZE_SHOOT, 1f, 1f);
            this.boss.setFlying(true);
            this.boss.push(0, 0.75f, 0);
        }
        if (this.attackStatus == 69) {
            this.boss.setFlying(false);
            this.boss.setDeltaMovement(0, -2f, 0);
        }
        if (this.attackStatus >= 70 && this.attackStatus <= 100) {
            if (this.boss.onGround() && !this.hasExploded) {
                this.boss.level().explode(this.boss, this.boss.getX(), this.boss.getY(), this.boss.getZ(), 6f, Level.ExplosionInteraction.TRIGGER);
                this.hasExploded = true;
            }
        }
        if (this.attackStatus == 125) {
            this.boss.level().explode(this.boss, this.boss.getX(), this.boss.getY(), this.boss.getZ(), 8f, Level.ExplosionInteraction.TRIGGER);
        }
        this.checkAndReset(30, 0);
    }

    private void skyHigh() {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        if (this.attackStatus == 23) {
            this.playSound(null, SoundEvents.BLAZE_SHOOT, 1f, 1f);
            this.playSound(null, SoundRegistry.NIGHT_PROWLER_SCREAM, 1f, 1f);
            this.boss.setFlying(true);
            this.flyY = 30f;
            this.boss.push(0, 1.5f, 0);
        }
        if (this.attackStatus == 142) {
            this.boss.setFlying(false);
            this.boss.setDeltaMovement(0, -3f, 0);
        }
        if (this.boss.fallDistance > this.fallDistance) {
            this.fallDistance = this.boss.fallDistance;
        }
        if (this.attackStatus >= 146 && this.attackStatus <= 190) {
            if (this.boss.onGround() && !this.hasExploded) {
                float power = 20 + this.fallDistance;
                float expansion = this.fallDistance/2.5f;
                AABB box = this.boss.getBoundingBox().inflate(expansion);
                for (Entity targets : this.boss.level().getEntities(this.boss, box)) {
                    if (targets instanceof LivingEntity livingEntity) {
                        this.damageTarget(livingEntity, power);
                    }
                }
                WeaponUtil.doConsumerOnCircle(this.boss.level(), this.boss.getYRot(), this.boss.position(), 10, 10, new Vec2(1.5f, 1.75f), ((vec3d, warmup, yaw) -> this.spawnFlamePillar(vec3d, warmup - 6, yaw)));
                this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f, 1f);
                float pDistance = this.fallDistance >= 10 ? this.fallDistance/10 : 1;
                if (!this.boss.level().isClientSide) {
                    ParticleHandler.particleOutburstMap(this.boss.level(), Mth.floor(200 * pDistance), this.boss.getX(), this.boss.getY(), this.boss.getZ(), ParticleEvents.DEFAULT_GRAND_SKYFALL_MAP, pDistance);
                }
                this.hasExploded = true;
            }
        }
        this.checkAndReset(5, 80);
    }

    private void flamesReach(LivingEntity target, double distance) {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        double maxDistance = this.boss.isPhaseTwo() ? 140D : 120D;
        if (this.attackStatus == 5) {
            this.playSound(null, SoundRegistry.DAY_STALKER_WINDUP, 1f, 1f);
        }
        if (this.attackStatus == 29) {
            BlockPos targetPos;
            if (distance < maxDistance) {
                targetPos = target.blockPosition();
            } else {
                double x = target.getBlockX() - this.boss.getBlockX();
                double y = target.getEyeY() - this.boss.getBlockY();
                double z = target.getBlockZ() - this.boss.getBlockZ();
                int newX = Mth.floor(this.getPointBetweenTwoPos(maxDistance, distance, x, this.boss.getBlockX()));
                int newY = Mth.floor(this.getPointBetweenTwoPos(maxDistance, distance, y, this.boss.getBlockY()));
                int newZ = Mth.floor(this.getPointBetweenTwoPos(maxDistance, distance, z, this.boss.getBlockZ()));
                targetPos = new BlockPos(newX, newY, newZ);
            }
            AABB box = new AABB(targetPos.getCenter(), this.boss.position()).inflate(1D);
            for (Entity entity : this.boss.level().getEntities(this.boss, box)) {
                if (entity instanceof LivingEntity living) {
                    this.damageTarget(living, 20f);
                    double x = target.getX() - (this.boss.getX());
                    double z = target.getZ() - this.boss.getZ();
                    target.knockback(3F, x, z);
                }
            }
            this.playSound(targetPos, SoundRegistry.DAY_STALKER_PULL, 1f, 1f);
        }
        if (this.attackStatus == 43) {
            Vec3 vec3d = this.boss.getViewVector(1.0f);
            Vec3 pos = new Vec3(this.boss.getBlockX() + vec3d.x * 3, this.boss.getBlockY(), this.boss.getBlockZ() + vec3d.z * 3);
            BlockPos blockPos = BlockPos.containing(pos);
            if (!this.boss.level().isClientSide) {
                ParticleHandler.particleOutburstMap(this.boss.level(), 150, pos.x(), pos.y(), pos.z(), ParticleEvents.DARKIN_BLADE_SLAM_MAP, 1f);
            }
            this.playSound(blockPos, SoundEvents.GENERIC_EXPLODE.value(), 1f, 1f);
            if (this.boss.isPhaseTwo()) {
                this.spawnFlamePillar(pos, -6, this.boss.getYRot());
            }
            for (Entity entity : this.boss.level().getEntities(this.boss, new AABB(blockPos).inflate(3D))) {
                if (entity instanceof LivingEntity living) {
                    this.damageTarget(living, 25f);
                }
            }
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 10 : 40, 0);
    }

    /**
     * Easily accessible playSound function.
     * @param pos Position to play sound on, if set to null, will play on the boss' position
     * @param sound Sound to be played
     * @param volume Volume
     * @param pitch Pitch
     */
    private void playSound(@Nullable  BlockPos pos, SoundEvent sound, float volume, float pitch) {
        if (pos == null) pos = this.boss.blockPosition();
        this.boss.level().playSound(null, pos, sound, SoundSource.HOSTILE, volume, pitch);
    }

    private Vec3 getAirBlockPos(Vec3 start, int counter) {
        if (this.boss.level().getBlockState(BlockPos.containing(start)).isAir() || counter >= 5) {
            return start;
        } else {
            return getAirBlockPos(start.add(0, 1, 0), counter + 1);
        }
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {}

    protected boolean isInMeleeRange(LivingEntity target) {
        double distanceToEntity = this.boss.distanceToSqr(target);
        return distanceToEntity <= this.getSquaredMaxAttackDistance(target);
    }

    private void spawnFlamePillar(Vec3 vec, Integer warmup, Float yaw) {
        FlamePillar pillar = new FlamePillar(this.boss.level(), this.boss, 2.5f, warmup, DamagingWarmupEntityEvents.SPAWN_FIRE);
        pillar.setYRot(yaw);
        pillar.setBaseDamage(this.getModifiedDamage(40f));
        pillar.setPosRaw(vec.x(), vec.y(), vec.z());
        pillar.setParticleAmountMod(1.5f);
        this.boss.level().addFreshEntity(pillar);
        this.boss.level().playSound(null, BlockPos.containing(vec), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1f, 1f);
    }

    //TODO move this into parent class when it is made
    protected double getSquaredMaxAttackDistance(LivingEntity target) {
        float reach = this.boss.getBbWidth() * 2.0F;
        return reach * reach + target.getBbWidth();
    }
}
