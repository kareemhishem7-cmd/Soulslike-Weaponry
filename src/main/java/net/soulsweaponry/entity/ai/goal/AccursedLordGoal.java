package net.soulsweaponry.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.AccursedLordBoss;
import net.soulsweaponry.entity.mobs.AccursedLordBoss.AccursedLordAnimations;
import net.soulsweaponry.entity.projectile.ShadowOrb;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class AccursedLordGoal extends Goal {
    private final AccursedLordBoss boss;
    private int attackCooldown;
    private int attackStatus;
    private BlockPos attackPos;
    private boolean cordsRegistered;
    private int targetNotVisibleTicks;
    private int specialCooldown;
    private int lavaRadius = 4;
    private int lavaTimer;

    public AccursedLordGoal(AccursedLordBoss boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.boss.getTarget();
        return target != null && target.isAlive() && this.boss.canAttack(target);
    }

    public void resetAttackCooldown(float cooldownModifier) {
        this.attackStatus = 0;
        this.cordsRegistered = false;
        this.attackCooldown = (int) Math.floor(BossConfig.decaying_king_attack_cooldown_ticks * cooldownModifier) - this.boss.getReducedCooldownAttackers();
    }

    public void resetSpecialCooldown(float cooldownModifier) {
        this.specialCooldown = (int) (Math.floor(BossConfig.decaying_king_special_cooldown_ticks * cooldownModifier) - this.boss.getReducedCooldownAttackers());
    }

    public float getModifiedDamage(float damage) {
        return damage * BossConfig.decaying_king_damage_modifier;
    }

    private void damageTarget(LivingEntity target, DamageSource source, float amount) {
        if (target.hurt(source, this.getModifiedDamage(amount))) {
            this.boss.heal(this.getModifiedDamage(amount)/5 + this.boss.getAttackers().size()*2);
        }
    }

    @Override
    public void stop() {
        super.stop();
        this.boss.setAttackAnimation(AccursedLordAnimations.IDLE);
        this.attackCooldown = 10;
        this.attackStatus = 0;
        this.cordsRegistered = false;
        this.boss.removePlacedLava();
        this.lavaRadius = 4;
        this.lavaTimer = 0;
    }

    /**
     * Checks if the specified attack animation is idle or the target is null, it will then launch IDLE animation.
     * <p>
     * Gets a random attack and stores it in a variable, if {@code specificAttack} is not null, the random attack
     * will be replaced with it. If the attack equals {@code DEATH, SPAWN or IDLE} it will also replace it with
     * a {@code SWORD_SLAM} attack.
     * <p>
     * After that, a switch statement checks other details for the attack to pass through; Is the target close enough?
     * Is the blockPos null? Has it taken too much time for anything to happen?
     * Each check varies based on chosen attack. If it fails the check, it will pass the {@code IDLE}
     * animation until a proper attack is chosen. Some checks have a time limit, and will set a new random attack
     * if the timer runs out, namely {@code attackCooldown} being under a threshold.
     */
    public void checkAndSetAttack(@Nullable AccursedLordAnimations specificAttack, LivingEntity target) {
        if (target == null || (specificAttack != null && specificAttack.equals(AccursedLordAnimations.IDLE))) {
            this.boss.setAttackAnimation(specificAttack);
            return;
        }
        int rand = this.boss.getRandom().nextInt(AccursedLordAnimations.values().length);
        AccursedLordAnimations attack = AccursedLordAnimations.values()[rand];
        if (specificAttack != null) {
            attack = specificAttack;
        } else if (attack.equals(AccursedLordAnimations.DEATH) || attack.equals(AccursedLordAnimations.SPAWN) || attack.equals(AccursedLordAnimations.IDLE)) {
            attack = AccursedLordAnimations.SWORDSLAM;
        }
        double distanceToEntity = this.boss.distanceToSqr(target);
        switch (attack) {
            case FIREBALLS, WITHERBALLS -> {
                if (distanceToEntity < this.getFollowRange() * this.getFollowRange()) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case HAND_SLAM, HEATWAVE, SPIN -> {
                if (distanceToEntity < 30f && this.specialCooldown < 0) {
                    this.boss.setAttackAnimation(attack);
                } else if (this.attackCooldown < -30 || this.specialCooldown > 10) {
                    this.boss.setAttackAnimation(AccursedLordAnimations.IDLE);
                }
            }
            case PULL -> {
                if (distanceToEntity < this.getFollowRange() * this.getFollowRange() * 2 && distanceToEntity > 60f) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case SWORDSLAM -> {
                if (distanceToEntity < 40f && !this.cordsRegistered && target.blockPosition() != null) {
                    this.attackPos = target.blockPosition();
                    this.cordsRegistered = true;
                    this.boss.setAttackAnimation(attack);
                } else if (this.attackCooldown < -30) {
                    this.boss.setAttackAnimation(AccursedLordAnimations.IDLE);
                }
            }
            default -> this.boss.setAttackAnimation(AccursedLordAnimations.IDLE);
        }
    }

    private double getFollowRange() {
        return this.boss.getAttributeValue(Attributes.FOLLOW_RANGE);
    }

    public void tick() {
        this.attackCooldown--;
        this.specialCooldown--;

        if (this.lavaTimer > 0) {
            this.lavaTimer--;
            if (this.lavaTimer <= 0) {
                this.boss.removePlacedLava();
            }
        }

        LivingEntity target = this.boss.getTarget();
        if (target != null && !this.boss.getAttackAnimation().equals(AccursedLordAnimations.SPAWN) && !this.boss.getAttackAnimation().equals(AccursedLordAnimations.DEATH)) {
            this.boss.setAggressive(true);
            this.boss.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());
            boolean entityInSight = this.boss.getSensing().hasLineOfSight(target);
            if (entityInSight) {
                this.targetNotVisibleTicks = 0;
            } else {
                ++this.targetNotVisibleTicks;
            }
            double distanceToEntity = this.boss.distanceToSqr(target);

            if (this.attackCooldown > 0) this.boss.setAttackAnimation(AccursedLordAnimations.IDLE);

            if (this.attackCooldown < 0 && this.boss.getAttackAnimation().equals(AccursedLordAnimations.IDLE)) {
                this.checkAndSetAttack(null, target);
            }
            switch (this.boss.getAttackAnimation()) {
                case FIREBALLS -> this.projectileBarrage(target, distanceToEntity, BarrageProjectiles.FIREBALLS);
                case WITHERBALLS -> this.projectileBarrage(target, distanceToEntity, BarrageProjectiles.WITHERBALLS);
                case HEATWAVE -> this.heatWaveAttack();
                case PULL -> this.pullAttack(target);
                case SPIN -> this.spinAttack();
                case SWORDSLAM -> this.swordSlam();
                case HAND_SLAM -> this.handSlamLava();
                default -> this.boss.setAttackAnimation(AccursedLordAnimations.IDLE);
            }

            if (this.targetNotVisibleTicks < 5) {
                this.boss.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0D);
            }
            super.tick();
        }
    }

    private void handSlamLava() {
        this.attackStatus++;
        if (this.attackStatus == 13 || this.attackStatus == 18 || this.attackStatus == 24) {
            this.summonLava(lavaRadius);
            if (!this.boss.level().isClientSide) {
                ParticleHandler.particleOutburstMap(this.boss.level(), 200, this.boss.getX(), this.boss.getY(), this.boss.getZ(), ParticleEvents.DARKIN_BLADE_SLAM_MAP, 1f);
            }
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1f, 1f);
            this.lavaRadius++;
        }
        if (this.attackStatus >= 25) {
            this.resetAttackCooldown(.5f);
            this.resetSpecialCooldown(1.2f);
            this.checkAndSetAttack(null, this.boss.getTarget());
            this.lavaRadius = 4;
        }
    }

    private void summonLava(int r) {
        for (int theta = 0; theta < 360; theta += 15) {
            double x0 = this.boss.getX();
            double z0 = this.boss.getZ();
            double x = x0 + r * Math.cos(theta * Math.PI / 180);
            double z = z0 + r * Math.sin(theta * Math.PI / 180);
            BlockPos pos = BlockPos.containing(x, this.boss.getY(), z);
            if (this.boss.level().getBlockState(pos).isAir()) {
                this.boss.level().setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
                this.boss.lavaPos.add(pos);
            }
        }
        this.lavaTimer = 30;
    }

    private void spinAttack() {
        this.attackStatus++;
        if (this.attackStatus >= 7 && this.attackStatus <= 40) {
            AABB chunkBox = new AABB(this.boss.blockPosition()).inflate(6);
            List<Entity> nearbyEntities = this.boss.level().getEntities(this.boss, chunkBox);
            for (Entity nearbyEntity : nearbyEntities) {
                if (nearbyEntity instanceof LivingEntity closestTarget) {
                    double x = closestTarget.getX() - (this.boss.getX());
                    double z = closestTarget.getZ() - this.boss.getZ();
                    this.damageTarget(closestTarget, this.boss.level().damageSources().mobAttack(this.boss), 10f);
                    closestTarget.knockback(4F, -x, -z);
                }
            }
        }
        if (this.attackStatus >= 45) {
            this.resetAttackCooldown(.5f);
            this.resetSpecialCooldown(1.2f);
            this.checkAndSetAttack(null, this.boss.getTarget());
        }
    }

    private void heatWaveAttack() {
        this.attackStatus++;
        if (this.attackStatus >= 16 && this.attackStatus <= 18) {
            if (this.attackStatus == 17) {
                this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 5f, 1f);
            }
            AABB chunkBox = new AABB(this.boss.blockPosition()).inflate(5);
            List<Entity> nearbyEntities = this.boss.level().getEntities(this.boss, chunkBox);
            for (Entity nearbyEntity : nearbyEntities) {
                if (nearbyEntity instanceof LivingEntity closestTarget) {
                    double x = closestTarget.getX() - (this.boss.getX());
                    double z = closestTarget.getZ() - this.boss.getZ();
                    closestTarget.knockback(10F, -x, -z);
                    this.damageTarget(closestTarget, this.boss.level().damageSources().mobAttack(this.boss), 50f);
                }
            }
            if (!this.boss.level().isClientSide) {
                ParticleHandler.particleSphere(this.boss.level(), 1000, this.boss.getX(), this.boss.getY() + .4f, this.boss.getZ(), ParticleTypes.FLAME, 1f);
                ParticleHandler.particleOutburstMap(this.boss.level(), 200, this.boss.getX(), this.boss.getY() + .1f, this.boss.getZ(), ParticleEvents.DAWNBREAKER_MAP, 1f);
            }
        }
        if (this.attackStatus >= 30) {
            this.resetAttackCooldown(1.5f);
            this.checkAndSetAttack(null, this.boss.getTarget());
            this.resetSpecialCooldown(1f);
        }
    }

    private void pullAttack(LivingEntity target) {
        this.attackStatus++;
        if (this.attackStatus == 20) {
            double x = target.getX() - (this.boss.getX());
            double z = target.getZ() - this.boss.getZ();
            this.damageTarget(target, this.boss.level().damageSources().mobAttack(this.boss), 5f);
            target.knockback(5F, x, z);
        }
        if (this.attackStatus >= 25) {
            this.attackStatus = 0;
            this.resetAttackCooldown(0.25f);
            this.checkAndSetAttack(null, this.boss.getTarget());
        }
    }

    private void swordSlam() {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(this.attackPos.getX(), this.attackPos.getY(), this.attackPos.getZ());
        this.boss.getNavigation().moveTo(this.attackPos.getX(), this.attackPos.getY(), this.attackPos.getZ(), 0.0D);
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
        
        AABB aoe = new AABB(this.attackPos).inflate(3);
        List<Entity> entities = this.boss.level().getEntities(this.boss, aoe);
        if (this.attackStatus == 17) {
            if (!this.boss.level().isClientSide) {
                ParticleHandler.particleOutburstMap(this.boss.level(), 200, this.attackPos.getX(), this.attackPos.getY(), this.attackPos.getZ(), ParticleEvents.DARKIN_BLADE_SLAM_MAP, 1f);
            }
            for (Entity entity : entities) {
                if (entity instanceof LivingEntity) {
                    this.damageTarget((LivingEntity) entity, DamageSourceRegistry.create(this.boss.level(), DamageSourceRegistry.OBLITERATED, this.boss), 30f);
                    entity.setDeltaMovement(entity.getDeltaMovement().x, .3f, entity.getDeltaMovement().z);
                }
            }
            this.boss.level().playSound(null, this.attackPos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1f, 1f);
        }
        if (this.attackStatus >= 20) {
            this.resetAttackCooldown(.5f);
            this.cordsRegistered = false;
            this.boss.getNavigation().stop();
            this.checkAndSetAttack(null, this.boss.getTarget());
        }
    }

    private void projectileBarrage(LivingEntity target, double distanceToEntity, BarrageProjectiles entity) {
        int fireSprayCount = 8;
        this.attackStatus++;
        double e = target.getX() - (this.boss.getX());
        double f = target.getY(0.5D) - this.boss.getY(1.0D);
        double g = target.getZ() - this.boss.getZ();
        if (this.attackStatus % 2 == 0 && this.attackStatus > 8) {
            double h = Math.sqrt(Math.sqrt(distanceToEntity)) * 0.5D;
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2f, 1f);
            for(int i = 0; i < fireSprayCount; ++i) {
                new SmallFireball(this.boss.level(), this.boss, new Vec3(e + this.boss.getRandom().nextGaussian() * h, f, g + this.boss.getRandom().nextGaussian() * h));
                Projectile projectile = switch (entity) {
                    case FIREBALLS ->
                            new SmallFireball(this.boss.level(), this.boss, new Vec3(e + this.boss.getRandom().nextGaussian() * h, f, g + this.boss.getRandom().nextGaussian() * h));
                    case WITHERBALLS ->
                            new ShadowOrb(this.boss.level(), this.boss, new Vec3(e + this.boss.getRandom().nextGaussian() * h, f, g + this.boss.getRandom().nextGaussian() * h),
                                    List.of(MobEffects.WITHER, EffectRegistry.DECAY));
                };
                projectile.setPos(projectile.getX(), this.boss.getY(1.0D) - 1.5D, projectile.getZ());
                this.boss.level().addFreshEntity(projectile);
            }
        }
        if (this.attackStatus >= 30) {
            this.resetAttackCooldown(1);
            this.checkAndSetAttack(null, this.boss.getTarget());
        }
    }

    enum BarrageProjectiles {
        FIREBALLS,
        WITHERBALLS
    }
}
