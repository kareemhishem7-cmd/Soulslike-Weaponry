package net.soulsweaponry.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.math.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.projectile.NightSkull;
import net.soulsweaponry.entity.projectile.noclip.*;
import net.soulsweaponry.entity.util.BlackflameSnakeUtil;
import net.soulsweaponry.entity.util.DeathSpiralLogic;
import net.soulsweaponry.entity.mobs.*;
import net.soulsweaponry.entity.projectile.MoonlightProjectile;
import net.soulsweaponry.entity.projectile.NoDragWitherSkull;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;

public class NightProwlerGoal extends MeleeAttackGoal {
    private final NightProwler boss;
    private int attackCooldown;
    private int specialCooldown;
    private int attackStatus;
    private int attackLength;
    private boolean hasExploded;
    //private int flightTimer; // Testing only.
    private int changeFlightTargetTimer;
    private Vec3 flightPosAdder;
    private int bonusDmg;
    private int flipCounter;
    public static final float PORTAL_RADIUS = 16f;

    public NightProwlerGoal(NightProwler boss, double speed, boolean pauseWhenMobIdle) {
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
        this.hasExploded = false;
        this.boss.setFlying(false);
        this.changeFlightTargetTimer = 0;
        this.boss.setParticleState(0);
        this.bonusDmg = 0;
        this.flipCounter = 0;
    }

    private void checkAndSetAttack(LivingEntity target) {
        double distanceToEntity = this.boss.distanceToSqr(target);
        int rand = this.boss.getRandom().nextInt(NightProwler.ATTACKS_LENGTH);
        NightProwler.Attacks attack = NightProwler.Attacks.values()[rand];
        switch (attack) {
            case TRINITY -> {
                if (this.isInMeleeRange(target) || this.boss.isFlying()) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case REAPING_SLASH -> {
                if (!this.boss.isPhaseTwo() && distanceToEntity < 300D) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case NIGHTS_EMBRACE -> {
                if (this.boss.isPhaseTwo() ? !this.isSummonsAlive() : this.specialCooldown <= 0) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case RIPPLE_FANG, SOUL_REAPER -> {
                if (this.isInMeleeRange(target)) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case DARKNESS_RISE -> {
                if (this.isInMeleeRange(target) && !this.boss.isFlying()) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case BLADES_REACH -> {
                if (distanceToEntity < 200D) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case DIMINISHING_LIGHT, ENGULF, BLACKFLAME_SNAKE -> this.boss.setAttackAnimation(attack);
            case ECLIPSE -> {
                if (this.boss.isPhaseTwo() && this.specialCooldown <= 0) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case LUNAR_DISPLACEMENT -> {
                if (this.boss.isPhaseTwo()) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            case DEATHBRINGERS_GRASP -> {
                if (distanceToEntity < 81D) {
                    this.boss.setAttackAnimation(attack);
                }
            }
            default -> this.boss.setAttackAnimation(NightProwler.Attacks.IDLE);
        }
    }

    @Override
    public void tick() {
        if (this.boss.getRemainingAniTicks() > 0 || this.boss.getAttackAnimation().equals(NightProwler.Attacks.SPAWN)) {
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
            if (this.boss.isFlying() && !this.boss.getAttackAnimation().equals(NightProwler.Attacks.ECLIPSE)) {
                this.moveAboveTarget(target);
            }
            //double distanceToEntity = this.boss.squaredDistanceTo(target);
            if (this.attackCooldown <= 0 && this.boss.getAttackAnimation().equals(NightProwler.Attacks.IDLE)) {
                this.checkAndSetAttack(target);
            }
            boolean phase2 = this.boss.isPhaseTwo();
            switch (this.boss.getAttackAnimation()) {
                case TRINITY -> {
                    this.attackLength = phase2 ? 90 : 110;
                    this.trinity();
                }
                case REAPING_SLASH -> {
                    this.attackLength = 70;
                    this.reapingSlash(target);
                }
                case NIGHTS_EMBRACE -> {
                    this.attackLength = phase2 ? 90 : 80;
                    this.nightsEmbrace();
                }
                case RIPPLE_FANG -> {
                    this.attackLength = phase2 ? 45 : 30;
                    this.rippleFang(target);
                }
                case BLADES_REACH -> {
                    this.attackLength = phase2 ? 60 : 40;
                    this.bladesReach(target);
                }
                case SOUL_REAPER -> {
                    this.attackLength = phase2 ? 150 : 95;
                    this.soulReaper(target);
                }
                case DIMINISHING_LIGHT -> {
                    this.attackLength = phase2 ? 60 : 40;
                    this.diminishingLight(target);
                }
                case DARKNESS_RISE -> {
                    this.attackLength = phase2 ? 70 : 40;
                    this.darknessRise(target);
                }
                case ECLIPSE -> {
                    this.attackLength = 270;
                    this.eclipse();
                }
                case ENGULF -> {
                    this.attackLength = phase2 ? 90 : 42;
                    this.engulf(target);
                }
                case BLACKFLAME_SNAKE -> {
                    this.attackLength = phase2 ? 140 : 60;
                    this.blackflameSnake(target);
                }
                case LUNAR_DISPLACEMENT -> {
                    this.attackLength = 70;
                    this.lunarDisplacement(target);
                }
                case DEATHBRINGERS_GRASP -> {
                    this.attackLength = phase2 ? 60 : 35;
                    this.deathsGrasp(target);
                }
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
        boolean bl = this.boss.getAttackAnimation().equals(NightProwler.Attacks.TRINITY);
        if (this.boss.getY() < target.getY() || this.boss.getY() < target.getY() + (bl ? 9f : 6f)) {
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
        Vec3 vec3d2 = new Vec3(target.getX() - this.boss.getX() + (bl ? 0 : this.flightPosAdder.x), 0.0, target.getZ() - this.boss.getZ() + (bl ? 0 : this.flightPosAdder.z));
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
                    * (this.boss.isPhaseTwo() ? BossConfig.night_prowler_cooldown_modifier_phase_2 : BossConfig.night_prowler_cooldown_modifier_phase_1));
            if (specialCooldown != 0) this.specialCooldown = Mth.floor((double)specialCooldown
                    * (this.boss.isPhaseTwo() ? BossConfig.night_prowler_special_cooldown_modifier_phase_2 : BossConfig.night_prowler_special_cooldown_modifier_phase_1));
            this.attackLength = 0;
            this.boss.setAttackAnimation(NightProwler.Attacks.IDLE);
            this.boss.setChaseTarget(true);
            this.hasExploded = false;
            this.boss.setParticleState(0);
            this.bonusDmg = 0;
            this.flipCounter = 0;
            if (this.boss.isPhaseTwo()) {
                this.boss.setFlying(false);
            }
        }
    }

    private float getModifiedDamage(float damage) {
        return (damage + this.bonusDmg) * BossConfig.night_prowler_damage_modifier * (this.boss.isEmpowered() ? 1.25f : 1) * (this.boss.hasEffect(MobEffects.DAMAGE_BOOST) ? 1.25f : 1);
    }

    private boolean damageTarget(LivingEntity target, float damage) {
        if (this.boss.isPartner(target)) {
            return false;
        }
        if (target.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(damage))) {
            if (this.boss.isEmpowered()) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
                if (target.isDeadOrDying()) {
                    this.boss.heal(target.getMaxHealth());
                }
            }
            return true;
        }
        return false;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {}

    protected boolean isInMeleeRange(LivingEntity target) {
        double distanceToEntity = this.boss.distanceToSqr(target);
        return distanceToEntity <= this.getSquaredMaxAttackDistance(target);
    }

    //TODO move this into parent class when it is made
    protected double getSquaredMaxAttackDistance(LivingEntity target) {
        float reach = this.boss.getBbWidth() * 2.0F;
        return reach * reach + target.getBbWidth();
    }

    /**
     * Easily accessible playSound function.
     * @param pos Position to play sound on, if set to null, will play on the boss' position
     * @param sound Sound to be played
     * @param volume Volume
     * @param pitch Pitch
     */
    private void playSound(@Nullable BlockPos pos, SoundEvent sound, float volume, float pitch) {
        if (pos == null) pos = this.boss.blockPosition();
        this.boss.level().playSound(null, pos, sound, SoundSource.HOSTILE, volume, pitch);
    }

    private void trinity() {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        boolean phase2 = this.boss.isPhaseTwo();
        int stopFlying = phase2 ? 61 : 75;
        int min = phase2 ? 65 : 77;
        int max = phase2 ? 76 : 95;
        boolean bl1 = this.attackStatus >= (phase2 ? 16 : 26) && this.attackStatus <= (phase2 ? 60 : 68);
        boolean bl2 = this.attackStatus >= (phase2 ? 38 : 45) && this.attackStatus <= (phase2 ? 43 : 51);
        if (bl1 && this.attackStatus % 3 == 0 && !bl2) {
            this.boss.playSound(SoundRegistry.SCYTHE_SWIPE, 1f, (float)this.boss.getRandom().nextIntBetweenInclusive(6, 10)/10f);
        }
        if (phase2) {
            if (this.attackStatus == 5) {
                this.boss.playSound(SoundEvents.WITHER_SHOOT, 1f, 1f);
                this.boss.setFlying(true);
                this.boss.push(0, 0.75f, 0);
            }
        }
        DayStalker partner;
        if (this.boss.isFlying() && this.attackStatus == stopFlying && !this.boss.level().isClientSide && (partner = this.boss.getPartner((ServerLevel) this.boss.level())) != null) {
            this.boss.setFlying(false);
            partner.setFlying(true);
            partner.flightTimer = (int) BossConfig.duo_fight_time_before_switch;
            this.boss.setDeltaMovement(0, -2f, 0);
        }
        if (!this.hasExploded && this.attackStatus >= min && this.attackStatus <= max && this.boss.onGround()) {
            Vec3 vec = this.boss.getLookAngle().scale(4D).add(this.boss.position());
            BlockPos pos = new BlockPos((int) vec.x(), this.boss.getBlockY(), (int) vec.z());
            AABB box = new AABB(pos).inflate(3D);
            this.aoe(box, 40f, 3f, true);
            this.hasExploded = true;
            this.boss.setTargetPos(pos);
            this.boss.setParticleState(1);
            Vec3 target = Vec3.atCenterOf(pos);
            ParticleHandler.flashParticle(this.boss.level(), target.x(), target.y(), target.z(), 0x33ffc5, 10f);
            ParticleHandler.flashParticle(this.boss.level(), target.x(), target.y(), target.z(), 0x48008c, 2f);
            ParticleHandler.particleOutburstMap(this.boss.level(), 300, pos.getX(), pos.getY(), pos.getZ(), ParticleEvents.OBLITERATE_MAP, 1f);
            this.boss.playSound(SoundRegistry.TRINITY, 1f, 1f);
            if (this.boss.isPhaseTwo()) {
                this.trinityShockwave();
            }
        } else {
            this.boss.setParticleState(0);
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 40 : 60, 0);
    }

    private void trinityShockwave() {
        float r = 1f;
        for (int theta = 0; theta < 360; theta += 15) {
            double x0 = this.boss.getX();
            double z0 = this.boss.getZ();
            double x = x0 + r * Math.cos(theta * Math.PI / 180);
            double z = z0 + r * Math.sin(theta * Math.PI / 180);
            NightWaveEntity wave = new NightWaveEntity(EntityRegistry.NIGHT_WAVE, this.boss.level());
            wave.setPosRaw(x, this.boss.getY(), z);
            wave.shootFromRotation(this.boss, 0, theta - 90, 0.0f, 1.5f, 0f);
            wave.setBaseDamage(this.getModifiedDamage(20f));
            wave.setOwner(this.boss);
            this.boss.level().addFreshEntity(wave);
        }
    }

    public void aoe(AABB box, float damage, float knockback, boolean knockbackAway, List<Holder<MobEffect>> effects) {
        for (Entity entity : this.boss.level().getEntities(this.boss, box)) {
            if (entity instanceof LivingEntity target) {
                if (this.damageTarget(target, damage) && knockback > 0) {
                    double x = target.getX() - this.boss.getX();
                    double z = target.getZ() - this.boss.getZ();
                    int mod = knockbackAway ? 1 : -1;
                    target.knockback(knockback, -x * mod, -z * mod);
                    for (Holder<MobEffect> effect : effects) {
                        target.addEffect(new MobEffectInstance(effect, 60, 0));
                    }
                }
            }
        }
    }

    public void aoe(AABB box, float damage, float knockback, boolean knockbackAway) {
        this.aoe(box, damage, knockback, knockbackAway, List.of());
    }

    private void reapingSlash(LivingEntity target) {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        double x = (target.getX() - this.boss.getX()) / 10;
        double y = (target.getY() - this.boss.getY()) / 10;
        double z = (target.getZ() - this.boss.getZ()) / 10;
        if (this.attackStatus >= 26 && this.attackStatus <= 40) {
            this.boss.setDeltaMovement(x, y, z);
            if (this.attackStatus % 2 == 0) {
                this.aoe(this.boss.getBoundingBox().inflate(2D), 25f, 0, true);
            }
        }
        this.checkAndReset(5, 0);
    }

    private void nightsEmbrace() {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        boolean phase2 = this.boss.isPhaseTwo();
        int trigger = phase2 ? 75 : 61;
        boolean bl1 = this.attackStatus >= (phase2 ? 18 : 13) && this.attackStatus <= (phase2 ? 46 : 56);
        if (bl1 && this.attackStatus % 3 == 0) {
            this.boss.playSound(SoundRegistry.SCYTHE_SWIPE, 1f, (float)this.boss.getRandom().nextIntBetweenInclusive(6, 10)/10f);
        }
        if (!this.boss.level().isClientSide && this.attackStatus == trigger) {
            DayStalker partner = phase2 ? null : this.boss.getPartner((ServerLevel) this.boss.level());
            BlockPos start = partner == null || partner.isFlying() ? this.boss.blockPosition() : partner.blockPosition();
            int amount = phase2 ? 4 : 8;
            int[] list = new int[amount];
            int i = 0;
            for (int theta = 0; theta < 360; theta += 360/amount) {
                int r = 5;
                double x0 = start.getX();
                double z0 = start.getZ();
                double x = x0 + r * Math.cos(theta * Math.PI / 180);
                double z = z0 + r * Math.sin(theta * Math.PI / 180);
                BlockPos pos = BlockPos.containing(x, start.getY() - 3, z);
                Remnant entity;
                if (phase2) {
                    entity = new Forlorn(EntityRegistry.FORLORN, this.boss.level());
                    HashMap<ResourceKey<Enchantment>, Integer> map = new HashMap<>();
                    map.put(Enchantments.PROTECTION, 2);
                    map.put(Enchantments.VANISHING_CURSE, 1);
                    Forlorn.initEquip(entity, map);
                } else {
                    entity = new SoulReaperGhost(EntityRegistry.SOUL_REAPER_GHOST, this.boss.level());
                }
                pos = this.getNonAirPos(pos, this.boss.level());
                entity.setPosRaw(pos.getX(), pos.getY() + .1f, pos.getZ());
                ParticleHandler.particleOutburstMap(this.boss.level(), 100, pos.getX(), pos.getY(), pos.getZ(), ParticleEvents.CONJURE_ENTITY_MAP, 1f);
                DeathSpiralEntity spiral = new DeathSpiralEntity(this.boss.level(), entity.position(), 1f);
                spiral.setPos(entity.position());
                this.boss.level().addFreshEntity(spiral);
                this.playSound(pos, SoundRegistry.NIGHTFALL_SPAWN_EVENT, 0.7f, 1f);
                this.boss.level().addFreshEntity(entity);
                list[i] = entity.getId();
                i++;
            }
            this.boss.setAliveSummons(list);
            this.boss.playSound(SoundRegistry.SCYTHE_SWIPE, 1f, 0.75f);
        }
        this.checkAndReset(phase2 ? 10 : 60, phase2 ? 120 : 200);
    }

    @SuppressWarnings("deprecation")
    private BlockPos getNonAirPos(BlockPos start, Level world) {
        if (!world.getBlockState(start).blocksMotion() && !world.getBlockState(start.above()).blocksMotion()) {
            return start;
        } else {
            return getNonAirPos(start.offset(0, 1, 0), world);
        }
    }

    /**
     * Returns whether previous summons are still alive. Used mainly in NIGHTS_EMBRACE to check if
     * the boss can spawn more entities.
     * <p>NOTE: It only tracks id, not Uuid, so the list will be refreshed over new game runs.</p>
     * @return If summons still live
     */
    private boolean isSummonsAlive() {
        int[] list = this.boss.getAliveSummonsList();
        int[] arr = new int[list.length];
        for (int i = 0; i < list.length; i++) {
            if (this.boss.level().getEntity(list[i]) != null) {
                arr[i] = list[i];
            }
        }
        this.boss.setAliveSummons(arr);
        int i = 0;
        for (int d : arr) {
            i += d;
        }
        return i != 0;
    }

    private void rippleFang(LivingEntity target) {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        boolean phase2 = this.boss.isPhaseTwo();
        if (this.attackStatus == 1) {
            this.boss.playSound(SoundRegistry.NIGHT_SKULL_DIE, 1f, 0.75f);
        }
        if (this.attackStatus == (phase2 ? 29 : 18)) {
            float yawRad = (float) Mth.atan2(
                    target.getZ() - this.boss.getZ(),
                    target.getX() - this.boss.getX()
            );
            float yawDeg = (float) Math.toDegrees(yawRad);
            double heightDiff = Math.abs(target.getY() - this.boss.getY());
            double maxYOffset = heightDiff + 2.0;
            WeaponUtil.doConsumerOnCircle(this.boss.level(), yawDeg, this.boss.position(), maxYOffset, 5, new Vec2(1.5f, 1.75f), this::spawnNightsEdge);
        }
        this.checkAndReset(5, 0);
    }

    private void spawnNightsEdge(Vec3 position, Integer warmup, Float yaw) {
        if (this.boss.isPhaseTwo()) {
            NightsEdge edge = new NightsEdge(EntityRegistry.NIGHTS_EDGE, this.boss.level());
            edge.setOwner(this.boss);
            edge.setWarmup(warmup);
            edge.setDamage(this.getModifiedDamage(15.69f));
            edge.setYRot(yaw);
            edge.setPosRaw(position.x, position.y, position.z);
            this.boss.level().addFreshEntity(edge);
        } else {
            this.boss.level().addFreshEntity(new EvokerFangs(this.boss.level(), position.x, position.y, position.z, yaw, warmup, this.boss));
        }
    }

    private void bladesReach(LivingEntity target) {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        boolean phase2 = this.boss.isPhaseTwo();
        if (this.attackStatus == (phase2 ? 16 : 23)) {
            WeaponUtil.doConsumerOnLine(this.boss.level(), (float) Math.toDegrees((float)Mth.atan2(target.getZ() - this.boss.getZ(), target.getX() - this.boss.getX())),
                    this.boss.position(), 10, 20, 1.25f, this::spawnNightsEdge);
            this.boss.playSound(SoundRegistry.SCYTHE_SWIPE, 1f, 0.7f);
        }
        if (phase2 && this.attackStatus == 43) {
            Vec3 vec = new Vec3(target.getX() - (this.boss.getX()), target.getEyeY() - this.boss.getY(1f), target.getZ() - this.boss.getZ());
            this.shootSplitSkulls(vec, 5, 1.75f);
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 1 : 40, 0);
    }

    private void shootSplitSkulls(Vec3 target, int amount, float velocity) {
        this.shootSplitProjectile(target, amount, velocity, EntityRegistry.NO_DRAG_WITHER_SKULL);
    }

    private void shootSplitProjectile(Vec3 target, int amount, float velocity, EntityType<? extends Projectile> type) {
        int m = Mth.floor(amount/2f);
        this.playSound(null, SoundEvents.WITHER_SHOOT, 1f, 1f);
        for (int i = -m; i <= m; i++) {
            Vec3 vec = target.yRot((float) Math.toRadians(5 * i));
            Projectile entity = type.create(this.boss.level());
            if (entity != null) {
                entity.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
                entity.shoot(vec.x(), vec.y(), vec.z(), velocity, 1f);
                entity.setOwner(this.boss);
                this.boss.level().addFreshEntity(entity);
            }
        }
    }

    private void shootSplitMoonlight(Vec3 target, int amount) {
        int m = Mth.floor(amount/2f);
        this.playSound(null, SoundRegistry.MOONLIGHT_BIG_EVENT, 1f, 1f);
        for (int i = -m; i <= m; i++) {
            Vec3 vec = target.yRot((float) Math.toRadians(8 * i));
            MoonlightProjectile entity = new MoonlightProjectile(EntityRegistry.MOONLIGHT_BIG_ENTITY_TYPE, this.boss.level(), this.boss);
            entity.setAgeAndPoints(30, 150, (byte) 4);
            entity.setBaseDamage(this.getModifiedDamage(20f));
            entity.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
            entity.shoot(vec.x(), vec.y(), vec.z(), 1.75f, 1f);
            entity.setOwner(this.boss);
            this.boss.level().addFreshEntity(entity);
        }
    }

    private void shootSplitBoth(Vec3 target, int amount) {
        int m = Mth.floor(amount/2f);
        this.playSound(null, SoundRegistry.MOONLIGHT_BIG_EVENT, 1f, 1f);
        this.playSound(null, SoundEvents.WITHER_SHOOT, 1f, 1f);
        for (int i = -m; i <= m; i++) {
            Vec3 vec = target.yRot((float) Math.toRadians(8 * i));
            Projectile entity;
            boolean bl = (this.flipCounter % 2 == 0) == (i % 2 == 0);
            if (bl) {
                entity = new NoDragWitherSkull(EntityType.WITHER_SKULL, this.boss.level());
            } else {
                entity = new MoonlightProjectile(EntityRegistry.MOONLIGHT_BIG_ENTITY_TYPE, this.boss.level(), this.boss);
                ((MoonlightProjectile) entity).setAgeAndPoints(30, 150, (byte) 4);
                ((MoonlightProjectile) entity).setBaseDamage(this.getModifiedDamage(20f));
            }
            entity.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
            entity.shoot(vec.x(), vec.y(), vec.z(), 1.75f, 1f);
            entity.setOwner(this.boss);
            this.boss.level().addFreshEntity(entity);
        }
        this.flipCounter++;
    }

    private void soulReaper(LivingEntity target) {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(target);
        this.boss.lookAt(target, this.boss.getHeadRotSpeed(), this.boss.getMaxHeadXRot());
        this.boss.getNavigation().stop();
        Vec3 vel = new Vec3(target.getX() - (this.boss.getX()), target.getEyeY() - this.boss.getY(1f), target.getZ() - this.boss.getZ());
        boolean phase2 = this.boss.isPhaseTwo();
        Vec3 vec = this.boss.getLookAngle().scale(4D).add(this.boss.position());
        vec = new Vec3(vec.x(), target.getY(), vec.z());
        this.boss.setTargetPos(BlockPos.containing(vec).atY(this.boss.getBlockY()));
        HashMap<Integer, AABB> map = new HashMap<>();
        if (!phase2) {
            map.put(14, new AABB(BlockPos.containing(vec)).inflate(2D));
            map.put(29, new AABB(BlockPos.containing(vec)).inflate(2D));
            map.put(49, this.boss.getBoundingBox().inflate(2D));
            map.put(72, this.boss.getBoundingBox().inflate(2D));
        } else {
            map.put(17, new AABB(BlockPos.containing(vec)).inflate(2D));
            map.put(28, new AABB(BlockPos.containing(vec)).inflate(2D));
            map.put(50, this.boss.getBoundingBox().inflate(2D));
            map.put(61, new AABB(BlockPos.containing(vec)).inflate(2D));
            map.put(74, new AABB(BlockPos.containing(vec)).inflate(2D));
            map.put(96, this.boss.getBoundingBox().inflate(2D));
            map.put(109, new AABB(BlockPos.containing(vec)).inflate(2D));
            map.put(128, new AABB(BlockPos.containing(vec)).inflate(3D));
        }
        for (int frame : map.keySet()) {
            if (this.attackStatus == frame) {
                this.playSound(null, SoundRegistry.SCYTHE_SWIPE, 1f, (float) this.boss.getRandom().nextIntBetweenInclusive(6, 10) / 10f);
                this.aoe(map.get(frame), 20f, 0.4f, true);
                this.bonusDmg += phase2 ? 3 : 5;
                this.boss.setDeltaMovement(vel.scale(0.1D));
                if (this.attackStatus == 61) {
                    this.shootSplitSkulls(vel, 3, 1.5f);
                }
                if (this.attackStatus == 74) {
                    this.boss.setParticleState(2);
                    this.boss.playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1f, 1f);
                }
                if (this.attackStatus == 109) {
                    this.shootSplitMoonlight(vel, 3);
                }
                if (this.attackStatus == 128) {
                    this.boss.setParticleState(3);
                }
            }
        }
        if (this.attackStatus != 74 && this.attackStatus != 128) {
            this.boss.setParticleState(0);
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 5 : 40, 0);
    }

    private void diminishingLight(LivingEntity target) {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(target);
        this.boss.lookAt(target, this.boss.getHeadRotSpeed(), this.boss.getMaxHeadXRot());
        this.boss.getNavigation().stop();
        boolean phase2 = this.boss.isPhaseTwo();
        int[] frames = {20, 30, 40};
        Vec3 vec = new Vec3(target.getX() - (this.boss.getX()), target.getEyeY() - this.boss.getY(1f), target.getZ() - this.boss.getZ());
        if (!phase2) {
            if (this.attackStatus == 25) {
                this.shootSplitMoonlight(vec, 5);
            }
        } else {
            for (int f : frames) {
                if (f == this.attackStatus) {
                    this.shootSplitBoth(vec, 5);
                }
            }
        }
        this.checkAndReset(this.boss.isFlying() ? 40 : 5, 0);
    }

    private void darknessRise(LivingEntity target) {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        if (this.attackStatus == 24) {
            this.boss.playSound(SoundRegistry.DARKNESS_RISE, 1f, 1f);// TODO this sounds sucks
            this.boss.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 0));
            this.boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
            float yawRad = (float) Mth.atan2(
                    target.getZ() - this.boss.getZ(),
                    target.getX() - this.boss.getX()
            );
            float yawDeg = (float) Math.toDegrees(yawRad);
            double heightDiff = Math.abs(target.getY() - this.boss.getY());
            double maxYOffset = heightDiff + 2.0;
            WeaponUtil.doConsumerOnCircle(this.boss.level(), yawDeg, this.boss.position(), maxYOffset, this.boss.isPhaseTwo() ? 10 : 4, new Vec2(1.5f, 1.75f), (pos, delay, yaw) -> {
                BlackflameExplosionEntity entity = new BlackflameExplosionEntity(this.boss.level());
                entity.setOwner(this.boss);
                entity.setRadius(2f);
                entity.setBaseDamage(this.getModifiedDamage(30f));
                entity.setWarmup(delay + 15);
                entity.setPos(pos);
                this.boss.level().addFreshEntity(entity);
                if (this.boss.level() instanceof ServerLevel serverWorld) {
                    float spread = 0.01f;
                    serverWorld.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x(), pos.y(), pos.z(), 4,
                            this.boss.getRandom().nextFloat() * spread - spread / 2f, this.boss.getRandom().nextFloat() * spread - spread / 2f, this.boss.getRandom().nextFloat() * spread - spread / 2f, 0);
                }
            });
        }
        this.checkAndReset(10, 0);
    }

    private void eclipse() {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        if (this.attackStatus <= 1) {
            this.boss.playSound(SoundRegistry.PARTNER_DIES, 0.8f, 0.8f);
            this.playSound(this.boss.getTarget() != null ? this.boss.getTarget().blockPosition() : this.boss.blockPosition(), SoundRegistry.PARTNER_DIES, 0.8f, 0.8f);
            this.boss.setFlying(true);
            this.boss.push(0, 0.5f, 0);
        }
        if (this.attackStatus == 40) {
            this.boss.setParticleState(4);
        }
        if (this.attackStatus >= 50 && this.attackStatus <= 220) {
            for (Entity entity : this.boss.level().getEntities(this.boss, this.boss.getBoundingBox().inflate(35))) {
                if (this.attackStatus % 6 == 0 && entity instanceof LivingEntity target) {
                    int radius = (int) PORTAL_RADIUS - 6;
                    Vec3 spawn = new Vec3(this.boss.getX() + this.boss.getRandom().nextIntBetweenInclusive(-radius, radius),
                            this.boss.getY() + 8f, this.boss.getZ() + this.boss.getRandom().nextIntBetweenInclusive(-radius, radius));
                    Vec3 vec = new Vec3(target.getX() - spawn.x(), target.getEyeY() - spawn.y(), target.getZ() - spawn.z());
                    NightSkull skull = new NightSkull(EntityRegistry.NIGHT_SKULL, this.boss.level());
                    skull.setPos(spawn);
                    skull.shoot(vec.x(), vec.y(), vec.z(), 1.75f, 1f);
                    skull.setOwner(this.boss);
                    this.boss.level().addFreshEntity(skull);
                    if (target.isDeadOrDying() && target.deathTime < 2) {
                        this.boss.heal(BossConfig.night_prowler_eclipse_healing);
                        DeathSpiralEntity spiral = new DeathSpiralEntity(this.boss.level(), target.position(), 1f);
                        spiral.setPos(target.position());
                        this.boss.level().addFreshEntity(spiral);
                    }
                }
            }
        }
        if (this.attackStatus >= 240) {
            this.boss.setParticleState(0);
            this.boss.setFlying(false);
        }
        this.checkAndReset(20, 300);
    }

    private void engulf(LivingEntity target) {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(target);
        this.boss.lookAt(target, this.boss.getHeadRotSpeed(), this.boss.getMaxHeadXRot());
        this.boss.getNavigation().stop();
        boolean phase2 = this.boss.isPhaseTwo();
        if (this.attackStatus == (phase2 ? 19 : 21)) {
            Vec3 vec = new Vec3(target.getX() - (this.boss.getX()), target.getY() - this.boss.getY(), target.getZ() - this.boss.getZ());
            FogEntity entity = new FogEntity(EntityRegistry.FOG_ENTITY, this.boss.level());
            entity.setPosRaw(this.boss.getX(), this.boss.getY(), this.boss.getZ());
            entity.shoot(vec.x(), vec.y(), vec.z(), 1f, 1f);
            entity.setOwner(this.boss);
            this.boss.level().addFreshEntity(entity);
            this.boss.playSound(SoundEvents.WITHER_SHOOT, 1f, 1f);
        }
        if (phase2 && this.attackStatus == 45) {
            Vec3 vec = target.getLookAngle().scale(-3).add(target.position());
            this.boss.teleportTo(vec.x(), target.getY(), vec.z());
            this.boss.lookAt(target, 180, 180);
        }
        if (this.attackStatus == 54) {
            Vec3 vec = this.boss.getLookAngle().scale(4D).add(this.boss.position());
            vec = new Vec3(vec.x(), this.boss.getY(), vec.z());
            this.boss.setTargetPos(BlockPos.containing(vec));
            this.aoe(new AABB(BlockPos.containing(vec)).inflate(2D), 30f, 1.5f, true);
            this.boss.setParticleState(2);
            this.boss.playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1f, 1f);
        } else {
            this.boss.setParticleState(0);
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 10 : 50, 0);
    }

    private void blackflameSnake(LivingEntity target) {
        this.attackStatus++;
        this.boss.getNavigation().stop();
        this.boss.getLookControl().setLookAt(target);
        this.boss.lookAt(target, this.boss.getHeadRotSpeed()*2, this.boss.getMaxHeadXRot()*2);
        boolean phase2 = this.boss.isPhaseTwo();
        if (!phase2 && this.attackStatus == 31) {
            this.boss.playSound(SoundRegistry.NIGHT_SKULL_DIE, 1f, 0.75f);
            BlackflameSnakeEntity entity = new BlackflameSnakeEntity(EntityRegistry.BLACKFLAME_SNAKE_ENTITY, this.boss.level());
            entity.setBaseDamage(this.getModifiedDamage(30f));
            Vec3 vel;
            Vec3 pos;
            DayStalker partner;
            if (this.boss.isFlying() && (partner = this.boss.getPartner((ServerLevel) this.boss.level())) != null) {
                vel = new Vec3(target.getX() - (partner.getX()), target.getY() - partner.getY(), target.getZ() - partner.getZ()).scale(0.2f);
                pos = partner.position();
                entity.setOwner(partner);
            } else {
                vel = new Vec3(target.getX() - (this.boss.getX()), target.getY() - this.boss.getY(), target.getZ() - this.boss.getZ()).scale(0.2f);
                pos = this.boss.position();
                entity.setOwner(this.boss);
            }
            entity.setPos(pos);
            entity.setDeltaMovement(vel);
            entity.setTargetUuid(target.getUUID());
            this.boss.level().addFreshEntity(entity);
        }
        if (phase2) {
            if (this.attackStatus <= 1) {
                this.boss.playSound(SoundRegistry.NIGHT_SKULL_DIE, 1f, 0.75f);
                this.boss.setFlying(true);
                this.boss.push(0, 0.5f, 0);
            }
            if (this.attackStatus == 84 || this.attackStatus == 85) {
                this.boss.setFlying(false);
                this.boss.setDeltaMovement(0, -2f, 0);
            }
            if (!this.hasExploded && this.boss.onGround() && this.attackStatus >= 88 && this.attackStatus <= 110) {
                this.hasExploded = true;
                this.boss.setTargetPos(this.boss.blockPosition());
                this.boss.setParticleState(2);
                this.aoe(this.boss.getBoundingBox().inflate(2D), 35f, 2f, true);
                // Pincer explosions
                List<List<Vec3>> positions = BlackflameSnakeUtil.getCurvedPositions(this.boss.getYRot(), 10f, this.boss.position(), target.position());
                for (List<Vec3> position : positions) {
                    for (int i = 0; i < position.size(); i++) {
                        BlackflameExplosionEntity entity = new BlackflameExplosionEntity(this.boss.level());
                        entity.setOwner(this.boss);
                        entity.setRadius(2f);
                        entity.setBaseDamage(this.getModifiedDamage(35f));
                        entity.setWarmup(i);
                        entity.setPos(position.get(i));
                        this.boss.level().addFreshEntity(entity);
                    }
                }
                // Center snake tracking the target
                BlackflameSnakeEntity entity = new BlackflameSnakeEntity(this.boss.level());
                entity.setPos(this.boss.position());
                entity.setBaseDamage(this.getModifiedDamage(30f));
                entity.setDeltaMovement(new Vec3(target.getX() - (this.boss.getX()), target.getY() - this.boss.getY(), target.getZ() - this.boss.getZ()).scale(0.2f));
                entity.setTargetUuid(target.getUUID());
                this.boss.level().addFreshEntity(entity);
            } else {
                this.boss.setParticleState(0);
            }
        }
        this.checkAndReset(this.boss.isFlying() ? 60 : (this.boss.isPhaseTwo() ? 5 : 30), 0);
    }

    private void lunarDisplacement(LivingEntity target) {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(target);
        this.boss.lookAt(target, this.boss.getHeadRotSpeed(), this.boss.getMaxHeadXRot());
        this.boss.getNavigation().stop();
        if (this.attackStatus == 1) {
            this.playSound(target.blockPosition(), SoundRegistry.NIGHT_PROWLER_SCREAM, 1f, 1f);
        }
        if (this.attackStatus == 35) {
            Vec3 vec = target.getLookAngle().scale(-2).add(target.position());
            this.boss.teleportTo(vec.x(), target.getY(), vec.z());
            this.boss.lookAt(target, 180, 180);
        }
        if (this.attackStatus == 42) {
            this.aoe(this.boss.getBoundingBox().inflate(3D), 35f, 2f, true);
            ParticleHandler.particleSphereList(this.boss.level(), 1000, this.boss.getX(), this.boss.getY(), this.boss.getZ(), 1f, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.LARGE_SMOKE);
            this.boss.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1f, 1f);
            this.boss.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1f, 0.7f);
        }
        this.checkAndReset(10, 0);
    }

    private void deathsGrasp(LivingEntity target) {
        this.attackStatus++;
        this.boss.getLookControl().setLookAt(target);
        this.boss.lookAt(target, this.boss.getHeadRotSpeed(), this.boss.getMaxHeadXRot());
        this.boss.getNavigation().stop();
        boolean phase2 = this.boss.isPhaseTwo();
        if (this.attackStatus == (phase2 ? 18 : 23)) {
            Vec3 out = this.boss.getLookAngle().multiply(5.5D, 0, 5.5D).add(this.boss.position().x(), target.getY(), this.boss.position().z());
            AABB box = new AABB(BlockPos.containing(out)).inflate(3D);
            this.aoe(box, 10f, 1f, false, phase2 ? List.of(MobEffects.BLINDNESS) : List.of());
            this.boss.playSound(SoundRegistry.SCYTHE_SWIPE, 1f, 0.75f);
            if (phase2) {
                if (this.boss.teleportAway()) {
                    this.boss.playSound(SoundEvents.ENDERMAN_TELEPORT, 1f, 1f);
                }
            }
        }
        if (phase2 && this.attackStatus == 43) {
            Vec3 vec = new Vec3(target.getX() - (this.boss.getX()), target.getEyeY() - this.boss.getY(1f), target.getZ() - this.boss.getZ());
            this.shootSplitSkulls(vec, 3, 1.75f);
        }
        this.checkAndReset(this.boss.isPhaseTwo() ? 1 : 10, 0);
    }

    public static class DeathSpiralEntity extends NoClipEntity {
        private DeathSpiralLogic logic = new DeathSpiralLogic(this.position(), 1f);

        public DeathSpiralEntity(EntityType<? extends NoClipEntity> entityType, Level world) {
            super(entityType, world);
        }

        protected DeathSpiralEntity(Level world, Vec3 pos, float radius) {
            super(EntityRegistry.DEATH_SPIRAL_ENTITY, world);
            this.logic = new DeathSpiralLogic(pos, radius);
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            return false;
        }

        @Override
        public void tick() {
            super.tick();
            this.setPos(this.position());
            if (this.level().isClientSide) {
                for (int i = 0; i < 4; i++) {
                    logic.tick(this.level(), this.position());
                }
            }
            if (this.logic.isFinished() || this.tickCount > 200) {
                this.discard();
            }
        }

        @Override
        protected ItemStack getDefaultPickupItem() {
            return null;
        }
    }
}
