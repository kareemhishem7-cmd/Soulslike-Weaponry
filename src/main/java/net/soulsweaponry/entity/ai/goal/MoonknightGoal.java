package net.soulsweaponry.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.math.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.Moonknight;
import net.soulsweaponry.entity.mobs.Moonknight.MoonknightPhaseOne;
import net.soulsweaponry.entity.mobs.Moonknight.MoonknightPhaseTwo;
import net.soulsweaponry.entity.mobs.Remnant;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;
import net.soulsweaponry.entity.projectile.noclip.AbsorbedProjectilesOrb;
import net.soulsweaponry.entity.projectile.noclip.HolyMoonlightPillar;
import net.soulsweaponry.entity.projectile.noclip.MoonveilWave;
import net.soulsweaponry.entity.util.RandomSummonPos;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.EntityLookUtil;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Objects;

public class MoonknightGoal extends Goal {
    
    private final Moonknight boss;
    private int attackStatus;
    private int attackCooldown;
    private int specialCooldown;
    private int targetNotVisibleTicks;
    private Vec3 targetPos;
    private float yaw;
    private int projectileRotation = -45;
    private float bonusBeamHeight = 0f;
    private double height = 0D;

    public MoonknightGoal(Moonknight boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.boss.getTarget();
        return target != null && target.isAlive() && this.boss.canAttack(target);
    }

    public float getModifiedDamage(float damage) {
        return damage * BossConfig.fallen_icon_damage_modifier;
    }

    private void resetAttack(float attackCDModifier, boolean wasSpecial, float specialCDModifier) {
        if (!this.boss.isPhaseTwo()) {
            this.checkAttackPhaseOne(MoonknightPhaseOne.IDLE, this.boss.getTarget());
        } else {
            this.checkAttackPhaseTwo(MoonknightPhaseTwo.IDLE, this.boss.getTarget());
        }
        this.attackStatus = 0;
        this.attackCooldown = ((int) Math.floor((this.boss.isPhaseTwo() ? BossConfig.fallen_icon_attack_cooldown_ticks_phase_2 : BossConfig.fallen_icon_attack_cooldown_ticks_phase_1) * attackCDModifier) - this.boss.getReducedCooldownAttackers()*2);
        if (wasSpecial) this.specialCooldown = (int) Math.floor(BossConfig.fallen_icon_special_cooldown_ticks * specialCDModifier) - this.boss.getReducedCooldownAttackers()*2;
    }

    private void reset() {
        this.attackCooldown = 0;
        this.attackStatus = 0;
        this.specialCooldown = 0;
        this.bonusBeamHeight = 0f;
        this.projectileRotation = -45;
        this.boss.setCanBeam(false);
        this.boss.setBeamHeight(0f);
    }

    @Override
    public void stop() {
        super.stop();
        this.reset();
        this.boss.setAggressive(false);
        if (this.boss.isPhaseTwo()) {
            this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
        } else {
            this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
        }
    }

    private MoonknightPhaseOne randomAttackPhaseOne() {
        int rand = this.boss.getRandom().nextInt(MoonknightPhaseOne.values().length);
        MoonknightPhaseOne attack = MoonknightPhaseOne.values()[rand];
        if (attack.equals(MoonknightPhaseOne.IDLE)) {
            return this.randomAttackPhaseOne();
        } else {
            return attack;
        }
    }

    private MoonknightPhaseTwo randomAttackPhaseTwo() {
        int rand = this.boss.getRandom().nextInt(MoonknightPhaseTwo.values().length);
        MoonknightPhaseTwo attack = MoonknightPhaseTwo.values()[rand];
        if (attack.equals(MoonknightPhaseTwo.IDLE)) {
            return this.randomAttackPhaseTwo();
        } else {
            return attack;
        }
    }

    private void checkAttackPhaseOne(@Nullable MoonknightPhaseOne specificPhaseOne, LivingEntity target) {
        if (target == null || (specificPhaseOne != null && specificPhaseOne.equals(MoonknightPhaseOne.IDLE))) {
            this.boss.setPhaseOneAttack(specificPhaseOne);
            return;
        }
        MoonknightPhaseOne attack;
        attack = Objects.requireNonNullElseGet(specificPhaseOne, this::randomAttackPhaseOne);
        double distance = this.boss.distanceToSqr(target);
        switch (attack) {
            case BLINDING_LIGHT -> {
                if (distance < 30D) {
                    this.boss.setPhaseOneAttack(attack);
                } else if (this.attackCooldown < -10) {
                    this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
                }
            }
            case MACE_OF_SPADES -> {
                if (distance < 50D && target.blockPosition() != null) {
                    this.boss.setPhaseOneAttack(attack);
                } else if (this.attackCooldown < -10) {
                    this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
                }
            }
            case OBLITERATE -> {
                if (distance < 75D && target.blockPosition() != null) {
                    this.boss.setPhaseOneAttack(attack);
                } else if (this.attackCooldown < -10) {
                    this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
                }
            }
            case RUPTURE, SUMMON -> {
                if (this.specialCooldown < 0) {
                    this.boss.setPhaseOneAttack(attack);
                } else if (this.specialCooldown > 20) {
                    this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
                }
            }
            case UNBREAKABLE -> {
                if (this.boss.getRandom().nextDouble() < 0.1) {
                    this.boss.setPhaseOneAttack(attack);
                } else {
                    this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
                }
            }
            default -> this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
        }
    }

    private void checkAttackPhaseTwo(@Nullable MoonknightPhaseTwo specificPhaseTwo, LivingEntity target) {
        if (target == null || (specificPhaseTwo != null && specificPhaseTwo.equals(MoonknightPhaseTwo.IDLE))) {
            this.boss.setPhaseTwoAttack(specificPhaseTwo);
            return;
        }
        MoonknightPhaseTwo attack;
        attack = Objects.requireNonNullElseGet(specificPhaseTwo, this::randomAttackPhaseTwo);
        double distance = this.boss.distanceToSqr(target);
        switch (attack) {
            case BLINDING_LIGHT -> {
                if (distance < 50) {
                    this.boss.setPhaseTwoAttack(attack);
                } else if (this.attackCooldown < -10) {
                    this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
                }
            }
            case CORE_BEAM, MOONVEIL -> {
                if (this.specialCooldown < 0 && distance < 750) {
                    this.boss.setPhaseTwoAttack(attack);
                } else if (this.specialCooldown > 10 || this.attackCooldown < -30) {
                    this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
                }
            }
            case MOONFALL, RUPTURE -> {
                if (distance < 120 && target.blockPosition() != null) {
                    this.boss.setPhaseTwoAttack(attack);
                } else if (this.attackCooldown < -10) {
                    this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
                }
            }
            case SWORD_OF_LIGHT, HEAVY_SWING -> {
                if (distance < 300D) {
                    this.boss.setPhaseTwoAttack(attack);
                } else if (this.attackCooldown < -10) {
                    this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.SWORD_OF_LIGHT);
                }
            }
            case THRUST -> {
                if (distance < 128D) {
                    this.boss.setPhaseTwoAttack(attack);
                } else if (this.attackCooldown < -10) {
                    this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
                }
            }
            case UNBREAKABLE -> {
                if (!this.boss.getAbsorbedProjectileTypes().isEmpty()) {
                    this.boss.setPhaseTwoAttack(attack);
                } else {
                    this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
                }
            }
            default -> this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
        }
    }

    @Override
    public void tick() {
        this.attackCooldown--;
        this.specialCooldown--;
        LivingEntity target = this.boss.getTarget();
        if (this.boss.isInitiatingPhaseTwo()) this.reset();
        if (target != null && !this.boss.isDeadOrDying() && !this.boss.isSpawning() && !this.boss.isInitiatingPhaseTwo()) {
            this.boss.setAggressive(true);
            this.boss.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());
            boolean entityInSight = this.boss.getSensing().hasLineOfSight(target);
            if (entityInSight) {
                this.targetNotVisibleTicks = 0;
            } else {
                ++this.targetNotVisibleTicks;
            }

            if (this.attackCooldown > 0) {
                if (!this.boss.isPhaseTwo()) {
                    this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
                } else {
                    this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
                }
            } else if (this.attackCooldown < 0 && this.attackCooldown % 5 == 0) {
                if (!this.boss.isPhaseTwo() && this.boss.getPhaseOneAttack().equals(MoonknightPhaseOne.IDLE)) {
                    this.checkAttackPhaseOne(null, target);
                } else if (this.boss.getPhaseTwoAttack().equals(MoonknightPhaseTwo.IDLE)) {
                    this.checkAttackPhaseTwo(null, target);
                }
            }

            if (!this.boss.isPhaseTwo()) {
                switch (this.boss.getPhaseOneAttack()) {
                    case BLINDING_LIGHT -> this.blindingLightLogic();
                    case MACE_OF_SPADES -> this.maceOfSpadesLogic(target);
                    case OBLITERATE ->
                            this.obliterateLogic(target, 13, 3, 28, 50f, SoundRegistry.NIGHTFALL_BONK_EVENT, false);
                    case RUPTURE -> this.ruptureLogic();
                    case SUMMON -> this.summonLogic(target);
                    case UNBREAKABLE -> this.unbreakable(target);
                    default -> this.boss.setPhaseOneAttack(MoonknightPhaseOne.IDLE);
                }
            } else {
                switch (this.boss.getPhaseTwoAttack()) {
                    case BLINDING_LIGHT -> this.blindingLightLogic();
                    case CORE_BEAM -> this.coreBeam(target);
                    case MOONFALL -> this.moonfallLogic(target);
                    case MOONVEIL -> this.moonveilLogic(target);
                    case SWORD_OF_LIGHT -> this.swordOfLight(target);
                    case THRUST -> this.thrustLogic(target);
                    case RUPTURE -> this.rupturePhase2();
                    case HEAVY_SWING -> this.heavySwing(target);
                    case UNBREAKABLE -> this.unbreakable(target);
                    default -> this.boss.setPhaseTwoAttack(MoonknightPhaseTwo.IDLE);
                }
            }

            if (this.targetNotVisibleTicks < 5) {
                this.boss.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0D);
            }
        }
        super.tick();
    }

    private void unbreakable(LivingEntity target) {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
        if (this.attackStatus == 19) {
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.NIGHTFALL_SHIELD_EVENT, SoundSource.HOSTILE, 1f, 1f);
            for (Entity entity : boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(20))) {
                if (entity instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 1));
                    living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 0));
                    living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 150, 0));
                }
            }
            if (this.boss.isPhaseTwo()) {
                AbsorbedProjectilesOrb orb = new AbsorbedProjectilesOrb(this.boss.level(), target);
                orb.setPosRaw(target.getX(), target.getEyeY() + 8f, target.getZ());
                orb.setOwner(this.boss);
                orb.setProjectiles(this.boss.getAbsorbedProjectileTypes(), this.boss.getAbsorbedProjectileDamage());
                this.boss.level().addFreshEntity(orb);
                this.boss.clearAbsorbedProjectiles();
                this.boss.level().playSound(null, orb.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.HOSTILE, 1f, 1f);
            }
        }
        if (this.attackStatus >= 37) {
            this.resetAttack(1f, false, 1f);
        }
    }

    private void heavySwing(LivingEntity target) {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(target.getX(), target.getY(), target.getZ());
        this.boss.getNavigation().moveTo(target.getX(), target.getY(), target.getZ(), 0.0D);
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
        if (this.attackStatus == 22) {
            double x = target.getX() - (this.boss.getX());
            double y = target.getEyeY() - this.boss.getY(1f);
            double z = target.getZ() - this.boss.getZ();
            this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.MOONVEIL_HORIZONTAL, SoundSource.HOSTILE, 1f, 0.75f);
            MoonveilWave projectile = new MoonveilWave(this.boss.level(), this.boss, 40);
            projectile.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
            projectile.shoot(x, y, z, 1.5f, 1f);
            projectile.setBaseDamage(this.getModifiedDamage(40f));
            projectile.setAreaParticleCount((byte) 20);
            projectile.setAreaParticle(ParticleRegistry.NIGHTFALL_PARTICLE);
            projectile.setDespawnParticle(ParticleTypes.SOUL_FIRE_FLAME);
            projectile.setDespawnParticleCount(50);
            projectile.setTextureId(MoonveilWave.MoonveilTextures.MOONLIGHT_PROJECTILE_BIG);
            projectile.setBoundingBoxWidth(8f);
            projectile.setAreaParticleCount((byte) 15);
            projectile.setDespawnParticleCount(40);
            this.boss.level().addFreshEntity(projectile);
        }
        if (this.attackStatus >= 35) {
            this.resetAttack(1f, false, 1f);
        }
    }

    private void coreBeam(LivingEntity target) {
        this.attackStatus++;
        if (attackStatus == 1) this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 1f, 1f);
        if (this.attackStatus < 20 && target.blockPosition() != null) {
            this.targetPos = target.position();
        }
        if (this.targetPos != null) {
            this.boss.getLookControl().setLookAt(this.targetPos.x(), this.targetPos.y() + this.bonusBeamHeight, this.targetPos.z());
            this.boss.getNavigation().moveTo(this.targetPos.x(), this.targetPos.y() + this.bonusBeamHeight, this.targetPos.z(), 0.0D);
            this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
            if (this.attackStatus >= 21 && this.attackStatus <= 47) {
                if (attackStatus == 21) this.boss.level().playSound(null, BlockPos.containing(targetPos), SoundRegistry.KNIGHT_CORE_BEAM_EVENT, SoundSource.HOSTILE, 1f, 1f);
                this.boss.setBeamLocation(BlockPos.containing(targetPos));
                this.boss.setCanBeam(true);
                if (this.attackStatus % 2 == 0) {
                    this.boss.level().explode(boss, DamageSourceRegistry.create(this.boss.level(), DamageSourceRegistry.BEAM, this.boss), null, targetPos.x(), targetPos.y() + this.bonusBeamHeight, targetPos.z(), 4f, false, Level.ExplosionInteraction.TRIGGER);
                    Vec3 vec = new Vec3(targetPos.x(), targetPos.y() + this.bonusBeamHeight, targetPos.z());
                    ParticleHandler.particleOutburstMap(this.boss.level(), 20, vec.x() + boss.getRandom().nextDouble() - 0.5, vec.y() + boss.getRandom().nextDouble() - 0.5, vec.z() + boss.getRandom().nextDouble() - 0.5, ParticleEvents.CORE_BEAM_EXPLOSION_MAP, 1.3f);
                    this.boss.level().playSound(null, BlockPos.containing(vec), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1f, 1f);
                    for (Entity entity : this.boss.level().getEntities(boss, new AABB(targetPos, this.boss.position().add(0, 4, 0)))) {
                        if (entity instanceof LivingEntity) {
                            entity.hurt(DamageSourceRegistry.create(this.boss.level(), DamageSourceRegistry.BEAM, this.boss), this.getModifiedDamage(20f));
                            entity.igniteForSeconds(4);
                        }
                    }
                }
                if (this.attackStatus >= 26) {
                    this.bonusBeamHeight += 0.35f;
                    this.boss.setBeamHeight(this.bonusBeamHeight);
                }
            }
            if (this.attackStatus > 47) {
                this.targetPos = this.targetPos.add(0, Mth.floor(-this.bonusBeamHeight), 0);
                this.boss.setCanBeam(false);
            }
        }
        if (this.attackStatus >= 85) {
            this.boss.getNavigation().stop();
            this.bonusBeamHeight = 0f;
            this.boss.setBeamHeight(0f);
            this.resetAttack(1f, true, 0.8f);
        }
    }

    private void swordOfLight(LivingEntity target) {
        this.attackStatus++;
        double distance = this.boss.distanceToSqr(target);
        if (target.blockPosition() != null) {
            if (distance < 65D) {
                this.targetPos = target.position();
            } else {
                Vec3 direction = new Vec3(target.getX() - this.boss.getBlockX(), 0, target.getZ() - this.boss.getBlockZ()).scale(.5f);
                Vec3 spot = new Vec3(this.boss.getX(), this.boss.getY(), this.boss.getZ()).add(direction);
                this.targetPos = spot;
            }
            this.yaw = this.boss.getYHeadRot();
        }
        if (this.targetPos != null && target.position() != null) {
            double x = target.getX() - (this.boss.getX());
            double y = target.getEyeY() - this.boss.getY(1f);
            double z = target.getZ() - this.boss.getZ();
            this.boss.getLookControl().setLookAt(this.targetPos.x(), this.targetPos.y(), this.targetPos.z());
            this.boss.getNavigation().moveTo(this.targetPos.x(), this.targetPos.y(), this.targetPos.z(), 0.0D);
            this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
            switch (attackStatus) {
                case 10, 16, 22, 27 -> {
                    this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1f, 0.75f);
                    for (Entity entity : this.boss.level().getEntities(boss, new AABB(BlockPos.containing(this.targetPos)).inflate(3))) {
                        if (entity instanceof LivingEntity) {
                            entity.hurt(this.boss.level().damageSources().mobAttack(boss), this.getModifiedDamage(25f));
                            ((LivingEntity) entity).knockback(2f, -(entity.getX() - this.boss.getX()), -(entity.getZ() - this.boss.getZ()));
                        }
                    }

                    this.boss.level().playSound(null, BlockPos.containing(this.targetPos), SoundRegistry.MOONLIGHT_BIG_EVENT, SoundSource.HOSTILE, 1f, 1f);
                    MoonveilWave projectile = new MoonveilWave(EntityRegistry.MOONVEIL_HORIZONTAL, this.boss.level(), this.boss, 40);
                    projectile.setAreaParticleCount((byte) 10);
                    projectile.setAreaParticle(ParticleRegistry.NIGHTFALL_PARTICLE);
                    projectile.setDespawnParticle(ParticleTypes.SOUL_FIRE_FLAME);
                    projectile.setDespawnParticleCount(40);
                    projectile.setBaseDamage(this.getModifiedDamage(25f));
                    projectile.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
                    projectile.shoot(x, y, z, 1.5f, 1f);
                    projectile.setModelRotationX(projectileRotation);
                    projectile.setTextureId(MoonveilWave.MoonveilTextures.MOONLIGHT_PROJECTILE_BIG);
                    if (projectileRotation == -45) {
                        projectileRotation = 45;
                    } else {
                        projectileRotation = 0;
                    }
                    this.boss.level().addFreshEntity(projectile);
                }
                case 30 -> this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.KNIGHT_CHARGE_SWORD_EVENT, SoundSource.HOSTILE, 1f, 1f);
                case 39 -> this.boss.level().playSound(null, BlockPos.containing(this.targetPos), SoundRegistry.KNIGHT_SWORD_SMASH_EVENT, SoundSource.HOSTILE, 1f, 1f);
                case 43 -> {
                    this.smashGround(30f, SoundRegistry.KNIGHT_SWORD_SMASH_EVENT, true);
                    float yaw = (this.yaw == 0f ? this.boss.getYHeadRot() : this.yaw) + 90;
                    this.summonMoonfallLine(yaw);
                }
            }
        }
        if (attackStatus >= 52) {
            this.boss.getNavigation().stop();
            this.projectileRotation = -45;
            this.resetAttack(1f, false, 1f);
        }
    }

    private void summonMoonfallLine(float yaw) {
        WeaponUtil.doConsumerOnLine(this.boss.level(), yaw, this.targetPos, 10, 14, 1.75f, (Vec3 position, Integer warmup, Float yawOutput) -> {
            HolyMoonlightPillar pillar = new HolyMoonlightPillar(EntityRegistry.HOLY_MOONLIGHT_PILLAR, this.boss.level());
            pillar.setOwner(this.boss);
            pillar.setParticleAmountMod(1.5f);
            pillar.setRadius(3.5f);
            pillar.setBaseDamage(this.getModifiedDamage(30f));
            pillar.setKnockUp(1f);
            pillar.setWarmup(warmup);
            pillar.setPosRaw(position.x(), position.y(), position.z());
            this.boss.level().addFreshEntity(pillar);
        });
    }

    private void thrustLogic(LivingEntity target) {
        attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
        if (attackStatus == 1) this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.KNIGHT_CHARGE_SWORD_EVENT, SoundSource.HOSTILE, 1f, 1f);
        if (this.attackStatus < 1) this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 1f, 1f);
        if (this.attackStatus < 13 && target.blockPosition() != null) {
            this.targetPos = target.position();
            this.height = target.getEyeY();
        } else if (this.targetPos != null) {
            this.boss.getLookControl().setLookAt(this.targetPos.x(), this.targetPos.y(), this.targetPos.z());
            this.boss.getNavigation().moveTo(this.targetPos.x(), this.targetPos.y(), this.targetPos.z(), 0.0D);
            switch (attackStatus) {
                case 15 -> this.boss.level().playSound(null, BlockPos.containing(targetPos), SoundRegistry.KNIGHT_THRUST_SWORD_EVENT, SoundSource.HOSTILE, 1f, 1f);
                case 17 -> {
                    if (this.boss.distanceToSqr(target) < 128D) {
                        for (Entity entity : boss.level().getEntities(this.boss, new AABB(BlockPos.containing(this.targetPos)).inflate(1))) {
                            if (entity instanceof LivingEntity living) {
                                entity.hurt(this.boss.level().damageSources().mobAttack(boss), this.getModifiedDamage(40f));
                                living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 200, 1));
                                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
                                living.addEffect(new MobEffectInstance(EffectRegistry.DISABLE_HEAL, 100, 0));
                            }
                        }
                        if (!boss.level().isClientSide) {
                            ParticleHandler.particleOutburstMap(this.boss.level(), 250, this.targetPos.x(), this.height == 0 ? targetPos.y() : this.height, this.targetPos.z(), ParticleEvents.SOUL_FLAME_SMALL_OUTBURST_MAP, 1f);
                        }
                    }
                }
                case 29 -> this.smashGround(40, SoundEvents.GENERIC_EXPLODE.value(), false);
                case 39 -> {
                    Vec3 lookVec = EntityLookUtil.getDirectionTo(boss, BlockPos.containing(this.targetPos));
                    BlockPos fiveAway = EntityLookUtil.getBlockPosAhead(this.boss, lookVec, 5.0);
                    BlockPos pos = new BlockPos(fiveAway.getX(), this.boss.getBlockY(), fiveAway.getZ());
                    AABB box = new AABB(pos).inflate(2, 4, 2);
                    for (Entity entity : boss.level().getEntities(this.boss, box)) {
                        if (entity instanceof LivingEntity living) {
                            living.hurt(this.boss.level().damageSources().mobAttack(boss), this.getModifiedDamage(35));
                        }
                    }
                    this.boss.level().playSound(null, BlockPos.containing(this.targetPos), SoundRegistry.SCYTHE_SWIPE, SoundSource.HOSTILE, 1f, 1f);
                }
            }
        }
        if (this.attackStatus == 48) {
            this.blindingLight(this.boss.level().getDifficulty().equals(Difficulty.HARD));
        }
        if (this.attackStatus >= 56) {
            this.boss.getNavigation().stop();
            this.resetAttack(0.75f, false, 1f);
        }
    }

    private void moonfallLogic(LivingEntity target) {
        this.obliterateLogic(target, 25, 15, 43, 65f, SoundRegistry.KNIGHT_SWORD_SMASH_EVENT, true);
        if (attackStatus == 18) this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.KNIGHT_SWORD_SMASH_EVENT, SoundSource.HOSTILE, 1f, 1f);
        if (attackStatus == 1) this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.KNIGHT_CHARGE_SWORD_EVENT, SoundSource.HOSTILE, 1f, 1f);
        if (this.attackStatus == 26) {
            float yaw = (this.yaw == 0f ? this.boss.getYHeadRot() : this.yaw) + 90;
            for (int i = 0; i < 360; i += 45) {
                if (i == 180) continue;
                this.summonMoonfallLine(yaw + i);
            }
        }
    }

    private void moonveilLogic(LivingEntity target) {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 5));
        switch (attackStatus) {
            case 24 -> {
                double e = target.getX() - (this.boss.getX());
                double g = target.getZ() - this.boss.getZ();
                this.boss.push(e/8, 1, g/8);
                this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1f, 1f);
            }
            case 38, 63 -> {
                this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1f, 1f);
                for (Entity entity : this.boss.level().getEntities(boss, this.boss.getBoundingBox().inflate(6))) {
                    if (entity instanceof LivingEntity livingEntity) {
                        double x = livingEntity.getX() - (this.boss.getX());
                        double z = livingEntity.getZ() - this.boss.getZ();
                        livingEntity.knockback(10F, -x, -z);
                        livingEntity.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(50f));
                    }
                }
                if (!boss.level().isClientSide) {
                    ParticleHandler.particleSphereList(this.boss.level(), 1000, this.boss.getX(), this.boss.getY(), this.boss.getZ(), 1f, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.LARGE_SMOKE);
                }
            }
        }
        if (this.attackStatus >= 76) {
            this.resetAttack(1.2f, true, 0.6f);
        }
    }

    private void smashGround(float damage, SoundEvent sound, boolean isSoundDelayed) {
        for (Entity entity : this.boss.level().getEntities(this.boss, new AABB(BlockPos.containing(this.targetPos)).inflate(3))) {
            if (entity instanceof LivingEntity living) {
                entity.hurt(DamageSourceRegistry.create(this.boss.level(), DamageSourceRegistry.OBLITERATED, this.boss), this.getModifiedDamage(damage));
                entity.push(0, 1, 0);
                if (living.isInvertedHealAndHarm() && living.isDeadOrDying() && this.isValidSpawn(living.blockPosition())) {
                    this.summonRemnant(living.position());
                }
            }
        }
        if (!isSoundDelayed) this.boss.level().playSound(null, BlockPos.containing(this.targetPos), sound, SoundSource.HOSTILE, 1f, 1f);
        if (!this.boss.level().isClientSide) {
            ParticleHandler.particleOutburstMap(this.boss.level(), 300, this.targetPos.x(), this.targetPos.y(), this.targetPos.z(), ParticleEvents.OBLITERATE_MAP, 1f);
        }
    }

    private boolean isValidSpawn(BlockPos pos) {
        return this.boss.level().getBlockState(pos).isAir() && !this.boss.level().getBlockState(pos.below()).isAir();
    }

    private void obliterateLogic(LivingEntity target, int hitFrame, int followTargetTicks, int attackFinishedTicks, float damage, SoundEvent sound, boolean isSoundDelayed) {
        this.attackStatus++;
        if (this.attackStatus < followTargetTicks && target.blockPosition() != null) {
            this.targetPos = target.position();
        } else if (this.targetPos != null) {
            this.boss.getLookControl().setLookAt(this.targetPos.x(), this.targetPos.y(), this.targetPos.z());
            this.boss.getNavigation().moveTo(this.targetPos.x(), this.targetPos.y(), this.targetPos.z(), 0.0D);
            this.yaw = this.boss.getYHeadRot();
            this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
            if (this.attackStatus == hitFrame) {
                this.smashGround(damage, sound, isSoundDelayed);
            }
            if (this.attackStatus >= attackFinishedTicks) {
                this.boss.getNavigation().stop();
                this.resetAttack(1f, false, 1f);
            }
        }
    }

    private void maceOfSpadesLogic(LivingEntity target) {
        this.attackStatus++;
        if (this.attackStatus < 3 && target.blockPosition() != null) {
            this.targetPos = target.position();
        } else if (this.targetPos != null) {
            this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
            this.boss.getLookControl().setLookAt(this.targetPos.x(), this.targetPos.y(), this.targetPos.z());
            this.boss.getNavigation().moveTo(this.targetPos.x(), this.targetPos.y(), this.targetPos.z(), 0.0D);
            if (this.attackStatus == 7) {
                for (Entity entity : this.boss.level().getEntities(this.boss, new AABB(targetPos.x() - 5, targetPos.y() - 2, targetPos.z() - 5, targetPos.x() + 5, targetPos.y() + 2, targetPos.z() + 5))) {
                    if (entity instanceof LivingEntity livingEntity) {
                        livingEntity.knockback(2f, -(livingEntity.getX() - this.boss.getX()), -(livingEntity.getZ() - this.boss.getZ()));
                        livingEntity.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(20f));
                    }
                }
                this.boss.level().playSound(null, BlockPos.containing(this.targetPos), SoundRegistry.KNIGHT_SWIPE_EVENT, SoundSource.HOSTILE, 1f, 1f);
            }
            if (this.attackStatus == 13 && target.blockPosition() != null) {
                this.targetPos = target.position();
            }
            if (this.attackStatus == 21 && this.targetPos != null) {
                for (Entity entity : this.boss.level().getEntities(this.boss, new AABB(BlockPos.containing(this.targetPos)).inflate(3D))) {
                    if (entity instanceof LivingEntity livingEntity) {
                        livingEntity.push(0, 1, 0);
                        livingEntity.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(25f));
                    }
                }
                this.boss.level().playSound(null, BlockPos.containing(this.targetPos), SoundRegistry.NIGHTFALL_BONK_EVENT, SoundSource.HOSTILE, 1f, 1f);
                if (!this.boss.level().isClientSide) {
                    ParticleHandler.particleOutburstMap(this.boss.level(), 300, this.targetPos.x(), this.targetPos.y(), this.targetPos.z(), ParticleEvents.OBLITERATE_MAP, 1f);
                }
            }
            if (this.attackStatus >= 36) {
                this.boss.getNavigation().stop();
                this.resetAttack(1f, false, 1f);
            }
        }
    }

    private void ruptureLogic() {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
        if (attackStatus == 21 || attackStatus == 33) {
            for (Entity entity : this.boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(12))) {
                this.boss.level().playSound(null, entity.blockPosition(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 1f, 1f);
            }
        }
        if (this.attackStatus == 52) {
            for (Entity entity : this.boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(12))) {
                if (entity instanceof LivingEntity && !(entity instanceof Remnant remnant && remnant.isOwnedBy(this.boss))) {
                    entity.hurt(this.boss.level().damageSources().mobAttack(boss), this.getModifiedDamage(35f));
                    this.boss.level().playSound(null, entity.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1f, 1f);
                    entity.push(0, 1.0, 0);
                    if (!this.boss.level().isClientSide) {
                        ParticleHandler.particleOutburstMap(this.boss.level(), 300, entity.getX(), entity.getY(), entity.getZ(), ParticleEvents.GROUND_RUPTURE_MAP, 1f);
                    }
                }
            }
        }
        if (this.attackStatus >= 70) {
            this.resetAttack(0.5f, true, 1f);
        }
    }

    private void rupturePhase2() {
        this.attackStatus++;
        if (this.attackStatus == 5) {
            for (Entity entity : this.boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(12))) {
                this.boss.level().playSound(null, entity.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1f, 0.6f);
            }
        }
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20, true, true));
        if (this.attackStatus == 26) {
            int per = 10;
            int delay = 0;
            for (int theta = 0; theta < 720; theta += per) {
                float r = theta * 0.03f;
                double x = r * Math.cos(theta);
                double z = r * Math.sin(theta);
                Vec3 pos = new Vec3(this.boss.getX() + x, this.boss.getY(), this.boss.getZ() + z);
                this.spawnPillar(pos, delay);
                if (theta % 20 == 0) delay++;
            }
        }
        if (this.attackStatus == 29) {
            this.targetPos = this.boss.position();
            this.smashGround(25f, SoundEvents.GENERIC_EXPLODE.value(), false);
        }
        if (this.attackStatus >= 58) {
            this.resetAttack(0.5f, true, 1f);
        }
    }

    private void spawnPillar(Vec3 pos, int warmup) {
        HolyMoonlightPillar pillar = new HolyMoonlightPillar(EntityRegistry.HOLY_MOONLIGHT_PILLAR, this.boss.level());
        pillar.setOwner(this.boss);
        pillar.setParticleAmountMod(1.5f);
        pillar.setRadius(3.5f);
        pillar.setBaseDamage(this.getModifiedDamage(30f));
        pillar.setKnockUp(1f);
        pillar.setWarmup(warmup);
        pillar.setPosRaw(pos.x(), pos.y(), pos.z());
        this.boss.level().addFreshEntity(pillar);
    }

    private void blindingLightLogic() {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
        if (this.attackStatus < 1) this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 1f, 1f);
        if (this.attackStatus == 9) {
            this.blindingLight(this.boss.isPhaseTwo());
        }
        if (this.attackStatus >= 24) {
            this.resetAttack(0.5f, false, 1f);
        }
    }

    private void blindingLight(boolean shootNightWaves) {
        if (!this.boss.level().isClientSide) {
            ParticleHandler.particleOutburstMap(this.boss.level(), 300, this.boss.getX(), this.boss.getY(), this.boss.getZ(), ParticleEvents.BLINDING_LIGHT_SMASH_MAP, 1f);
        }
        this.boss.level().playSound(null, this.boss.blockPosition(), SoundRegistry.BLINDING_LIGHT_EXPLOSION_EVENT, SoundSource.HOSTILE, 1f, 1f);
        for (Entity entity : this.boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(4.5, 2, 4.5))) {
            if (entity instanceof LivingEntity living) {
                living.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(20f));
                living.knockback(3f, -living.getX() - this.boss.getX(), -living.getZ() - this.boss.getZ());
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            }
        }
        if (shootNightWaves) {
            int r = 3;
            int y = this.boss.blockPosition().getY() + 1;
            for (int theta = 0; theta < 360; theta += 15) {
                double x0 = this.boss.getX();
                double z0 = this.boss.getZ();
                double x = x0 + r * Math.cos(theta * Math.PI / 180);
                double z = z0 + r * Math.sin(theta * Math.PI / 180);
                MoonlightProjectile projectile = new MoonlightProjectile(EntityRegistry.MOONLIGHT_BIG_ENTITY_TYPE, this.boss.level(), this.boss);
                projectile.setAgeAndPoints(15, 30, (byte) 1);
                projectile.setPosRaw(x, y, z);
                projectile.shootFromRotation(this.boss, 0, theta, 0.0f, 1.5f, 0f);
                projectile.setBaseDamage(this.getModifiedDamage(20f));
                this.boss.level().addFreshEntity(projectile);
            }
        }
    }

    private void summonLogic(LivingEntity target) {
        this.attackStatus++;
        this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 20));
        if (this.attackStatus == 30) {
            int enemyNumber = this.boss.getRandom().nextInt(6 - 3) + 3;
            RandomSummonPos pos = new RandomSummonPos(this.boss.level(), this.boss.getRandom(), enemyNumber, 10, this.boss.blockPosition(), 10, 8, 5, this::summonRemnant);
            pos.applySummonSpawns();
            if (!this.boss.level().isClientSide) {
                ParticleHandler.particleOutburstMap(this.boss.level(), 300, target.getX(), target.getY(), target.getZ(), ParticleEvents.GROUND_RUPTURE_MAP, 1f);
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 1));
            this.boss.level().playSound(null, target.blockPosition(), SoundRegistry.NIGHTFALL_SPAWN_EVENT, SoundSource.HOSTILE, 1f, 1f);
        }
        if (this.attackStatus >= 48) {
            this.resetAttack(1f, true, 2f);
        }
    }

    private void summonRemnant(Vec3 pos) {
        Remnant entity = new Remnant(EntityRegistry.REMNANT, this.boss.level());
        entity.setPos(pos);
        this.initEquip(entity);
        this.boss.level().playSound(null, entity.blockPosition(), SoundRegistry.NIGHTFALL_SPAWN_EVENT, SoundSource.HOSTILE, 1f, 1f);
        this.boss.level().addFreshEntity(entity);
        if (!this.boss.level().isClientSide) {
            ParticleHandler.particleOutburstMap(this.boss.level(), 100, pos.x(), pos.y(), pos.z(), ParticleEvents.SOUL_RUPTURE_MAP, 1f);
        }
    }

    private void initEquip(LivingEntity entity) {
        HashMap<ItemStack, EquipmentSlot> equip = new HashMap<>();
        equip.put(new ItemStack(Items.NETHERITE_HELMET), EquipmentSlot.HEAD);
        equip.put(new ItemStack(Items.NETHERITE_CHESTPLATE), EquipmentSlot.CHEST);
        equip.put(new ItemStack(Items.NETHERITE_LEGGINGS), EquipmentSlot.LEGS);
        equip.put(new ItemStack(Items.NETHERITE_BOOTS), EquipmentSlot.FEET);
        for (ItemStack stack : equip.keySet()) {
            WeaponUtil.applyEnchantment(this.boss.level(), stack, Enchantments.PROTECTION, 2);
            WeaponUtil.applyEnchantment(this.boss.level(), stack, Enchantments.VANISHING_CURSE, 1);
            entity.setItemSlot(equip.get(stack), stack);
        }
        entity.setHealth(entity.getMaxHealth() * 1.5f);
    }
}
