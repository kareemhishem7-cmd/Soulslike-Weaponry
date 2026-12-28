package net.soulsweaponry.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.ChaosMonarch;
import net.soulsweaponry.entity.mobs.ChaosMonarch.Attack;
import net.soulsweaponry.entity.projectile.*;
import net.soulsweaponry.entity.projectile.arrow.ChargedArrow;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;

import java.util.EnumSet;
import java.util.List;

public class ChaosMonarchGoal extends Goal {

    private final ChaosMonarch boss;
    private int attackCooldown;
    private int attackStatus;
    private boolean randomOrNot;
    private int controlledProjectile = 0;
    private BlockPos blockPos;
    
    public ChaosMonarchGoal(ChaosMonarch boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public float getModifiedDamage(float damage) {
        return damage * BossConfig.chaos_monarch_damage_modifier;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.boss.getTarget();
        return target != null && target.isAlive() && this.boss.canAttack(target);
    }

    @Override
    public void stop() {
        super.stop();
        this.boss.setAttack(0);
        this.boss.setAggressive(false);
    }

    public void resetAttack(float cooldownModifier) {
        this.attackStatus = 0;
        this.attackCooldown = this.adjustCooldown(cooldownModifier);
        this.boss.setAttack(0);
        this.randomOrNot = this.boss.getRandom().nextBoolean();
        this.controlledProjectile = this.boss.getRandom().nextInt(5);
        this.blockPos = null;
    }

    private int adjustCooldown(float cooldownModifier) {
        int reducedCooldown = Mth.floor(this.boss.getMaxHealth()/this.boss.getHealth())*4;
        return Mth.floor(BossConfig.chaos_monarch_attack_cooldown_ticks * cooldownModifier - reducedCooldown);
    }

    public void randomAttack() {
        int attack = this.boss.getRandom().nextInt(6 - 2 + 1) + 2;
        if (attack == 3 && this.boss.getTarget() != null && this.boss.distanceToSqr(this.boss.getTarget()) > 40) {
            this.boss.setAttack(0);
        } else {
            this.boss.setAttack(attack);
        }
    }

    @Override
    public void tick() {
        this.attackCooldown--;
        LivingEntity target = this.boss.getTarget();
        if (target != null) {
            this.boss.setAggressive(true);
            this.boss.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());

            if (this.attackCooldown < 0) {
                if (this.boss.getAttack() == Attack.IDLE) this.randomAttack();
                switch (this.boss.getAttack()) {
                    case TELEPORT -> {
                        this.attackStatus++;
                        if (this.attackStatus % 2 == 0 && this.attackStatus < 10) {
                            if (!this.boss.level().isClientSide()){
                                ParticleHandler.particleSphere(this.boss.level(), 1000, this.boss.getX(), this.boss.getY(), this.boss.getZ(), ParticleTypes.PORTAL, 6f);
                            }
                        }
                        if (this.attackStatus == 23) {
                            this.boss.level().playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0f, 1.0f);
                            boolean bl = this.teleportAway();
                            if (!bl) {
                                this.explode();
                            } else {
                                if (!this.boss.level().isClientSide()) {
                                    ParticleHandler.particleSphereList(this.boss.level(), 1000, this.boss.getX(), this.boss.getY(), this.boss.getZ(), 1f, ParticleTypes.DRAGON_BREATH, ParticleTypes.DRAGON_BREATH);
                                }
                            }
                        }
                        if (this.attackStatus >= 30) {
                            this.resetAttack(.5f);
                        }
                    }
                    case MELEE -> {
                        this.attackStatus++;
                        if (this.attackStatus < 5) this.blockPos = target.blockPosition();
                        if (this.blockPos != null) {
                            this.boss.getLookControl().setLookAt(this.blockPos.getX(), this.blockPos.getY(), this.blockPos.getZ());
                            if (this.attackStatus == 8) this.hitBox(blockPos, HitboxType.SWIPE);
                            if (this.attackStatus == 16) this.hitBox(blockPos, HitboxType.SWIPE);
                            if (this.attackStatus == 27) this.hitBox(blockPos, HitboxType.THRUST);
                            if (this.attackStatus == 39) this.hitBox(blockPos, HitboxType.BONK);
                        }
                        if (this.attackStatus >= 45) this.resetAttack(1);
                    }
                    case LIGHTNING -> {
                        this.attackStatus++;
                        int[] triggers = {15, 20, 25};
                        if (this.attackStatus == 5)
                            this.boss.level().playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 1.0f, 1.5f);
                        for (int i = 1; i < triggers.length + 1; i++) {
                            if (attackStatus == triggers[i - 1]) this.spawnLightning(i);
                        }
                        if (this.attackStatus >= 30) this.resetAttack(1);
                    }
                    case SHOOT -> {
                        this.attackStatus++;
                        if (this.attackStatus % 6 == 0) this.chaosSkull(target);
                        if (this.attackStatus >= 40) this.resetAttack(1);
                    }
                    case BARRAGE -> {
                        this.attackStatus++;
                        if (this.attackStatus >= 9 && this.attackStatus < 25) {
                            this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2f, 1f);
                            if (this.randomOrNot) {
                                this.randomProjectiles();
                            } else {
                                this.controlledProjectiles(target);
                            }
                        }
                        if (this.attackStatus >= 30) this.resetAttack(1);
                    }
                    default -> {
                    }
                }
            }
        }
    }

    /**
     * Just realized how hard it is to create an actual rotatable bounding box without any
     * previous expirience. Sooooo here's what I like to call a "Hate Solution", not quite
     * what I wanted but good enough, maybe something I can fix later when I actaully learn
     * how to create proper hitboxes.
     */
    private void hitBox(BlockPos blockPos, HitboxType type) {
        switch (type) {
            case SWIPE -> {
                this.boss.level().playSound(null, blockPos, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1f, 1f);
                this.generateHitbox(blockPos, 3, 15f);
            }
            case THRUST -> {
                this.boss.level().playSound(null, blockPos, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1f, 1f);
                this.generateHitbox(blockPos, 2, 20);
            }
            case BONK -> {
                this.generateHitbox(blockPos, 2, 30f);
                this.boss.level().playSound(null, blockPos, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1f, 1f);
                if (!this.boss.level().isClientSide()) {
                    ParticleHandler.particleSphereList(this.boss.level(), 100, blockPos.getX(), blockPos.getY(), blockPos.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
                }
            }
        }
    }

    private void generateHitbox(BlockPos blockPos, double expand, float damage) {
        AABB box = new AABB(blockPos).inflate(expand);
        List<Entity> intersectingEntities = this.boss.level().getEntities(this.boss, box);
        for (Entity entity : intersectingEntities) {
            if (entity instanceof LivingEntity livingEntity) {
                livingEntity.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(damage));
                livingEntity.knockback(this.boss.getRandom().nextDouble(), this.boss.getX() - livingEntity.getX(), this.boss.getZ() - livingEntity.getZ());
            }
        }
    }

    private void chaosSkull(LivingEntity target) {
        double e = target.getX() - (this.boss.getX());
        double f = target.getY(0.5D) - this.boss.getY(1.0D);
        double g = target.getZ() - this.boss.getZ();
        ChaosSkull skull = new ChaosSkull(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ(), new Vec3(e, f + 1, g), this.boss.level());
        skull.setOwner(this.boss);
        this.boss.level().addFreshEntity(skull);
        this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1f, 1f);
    }

    private void controlledProjectiles(LivingEntity target) {
        double e = target.getX() - (this.boss.getX());
        double f = target.getY(0.5D) - this.boss.getY(1.0D);
        double g = target.getZ() - this.boss.getZ();
        Vec3 vel = new Vec3(e, f, g).scale(0.15D);
        switch (controlledProjectile) {
            case 1 -> {
                ShulkerBullet bullet = new ShulkerBullet(this.boss.level(), this.boss, target, this.boss.getMotionDirection().getAxis());
                bullet.setPos(this.getBossPos());
                this.boss.level().addFreshEntity(bullet);
            }
            case 2 -> {
                ThrownExperienceBottle bottle = new ThrownExperienceBottle(EntityType.EXPERIENCE_BOTTLE, this.boss.level());
                bottle.setPos(this.getBossPos());
                bottle.setDeltaMovement(vel);
                this.boss.level().addFreshEntity(bottle);
            }
            case 3 -> {
                if (this.attackStatus % 2 == 0 && this.attackStatus > 18) {
                    LargeFireball fireball = new LargeFireball(this.boss.level(), this.boss, new Vec3(e, f, g), this.boss.getRandom().nextInt(3) + 1);
                    fireball.setPos(this.getBossPos());
                    this.boss.level().addFreshEntity(fireball);
                } else if (this.attackStatus < 16) {
                    SmallFireball fireball = new SmallFireball(this.boss.level(), this.boss.getX(), this.boss.getEyeY(), this.boss.getZ(), new Vec3(e, f, g));
                    this.boss.level().addFreshEntity(fireball);
                }
            }
            case 4 -> {
                Snowball snow = new Snowball(EntityType.SNOWBALL, this.boss.level());
                snow.setPos(this.getBossPos());
                snow.setDeltaMovement(vel);
                this.boss.level().addFreshEntity(snow);
            }
            default -> {
                SpectralArrow arrow = new SpectralArrow(EntityType.SPECTRAL_ARROW, this.boss.level());
                arrow.setPos(this.getBossPos());
                arrow.setBaseDamage(8f);
                arrow.setDeltaMovement(vel.x(), vel.y() + .2f, vel.z());
                this.boss.level().addFreshEntity(arrow);
            }
        }
    }

    private Vec3 getBossPos() {
        return new Vec3(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
    }

    private void randomProjectiles() {
        Projectile[] projectiles = {
            new Arrow(this.boss.level(), this.boss, Items.ARROW.getDefaultInstance(), null),
            new DragonFireball(EntityType.DRAGON_FIREBALL, this.boss.level()),
            new LargeFireball(EntityType.FIREBALL, this.boss.level()),
            new LlamaSpit(EntityType.LLAMA_SPIT, this.boss.level()),
            new SmallFireball(EntityType.SMALL_FIREBALL, this.boss.level()),
            new SpectralArrow(this.boss.level(), this.boss, Items.SPECTRAL_ARROW.getDefaultInstance(), null),
            new WitherSkull(EntityType.WITHER_SKULL, this.boss.level()),
            new ThrownEgg(EntityType.EGG, this.boss.level()),
            new ThrownExperienceBottle(EntityType.EXPERIENCE_BOTTLE, this.boss.level()),
            new Snowball(EntityType.SNOWBALL, this.boss.level()),
            new ThrownTrident(EntityType.TRIDENT, this.boss.level()),
            //Mod projectiles
            new Cannonball(this.boss.level(), this.boss),
            new ChargedArrow(EntityRegistry.CHARGED_ARROW_ENTITY_TYPE, this.boss.level()),
            new CometSpearEntity(EntityRegistry.COMET_SPEAR_ENTITY_TYPE, this.boss.level()),
            new DragonslayerSwordspearEntity(EntityRegistry.SWORDSPEAR_ENTITY_TYPE, this.boss.level()),
            new MoonlightProjectile(EntityRegistry.MOONLIGHT_BIG_ENTITY_TYPE, this.boss.level(), this.boss),
            new SilverBulletEntity(EntityRegistry.SILVER_BULLET_ENTITY_TYPE, this.boss.level())
        };
        if (this.boss.getTarget() != null) {
            LivingEntity target = this.boss.getTarget();
            double e = target.getX() - (this.boss.getX());
            double f = target.getY(0.5D) - this.boss.getY(1.0D);
            double g = target.getZ() - this.boss.getZ();
            int random = this.boss.getRandom().nextInt(projectiles.length);
            Projectile entity = projectiles[random];
            if (entity instanceof LargeFireball) {
                entity = new LargeFireball(this.boss.level(), this.boss, new Vec3(e, f, g), this.boss.getRandom().nextInt(3) + 1);
            }
            entity.setPosRaw(this.boss.getX(), this.boss.getEyeY(), this.boss.getZ());
            if (entity instanceof AbstractArrow) {
                ((AbstractArrow)entity).setBaseDamage(6f);
            }
            entity.setDeltaMovement(new Vec3(e, f + 1, g).scale(0.15D));
            this.boss.level().addFreshEntity(entity);
        }
    }

    private void spawnLightning(int multiplier) {
        int r = 5*multiplier;
        for (int theta = 0; theta < 360; theta+=30) {
            double x0 = this.boss.getX();
            double z0 = this.boss.getZ();
            double x = x0 + r * Math.cos(theta * Math.PI / 180);
            double z = z0 + r * Math.sin(theta * Math.PI / 180);
            BlockPos pos = BlockPos.containing(x, this.boss.getY(), z);
            LightningBolt entity = new LightningBolt(EntityType.LIGHTNING_BOLT, this.boss.level());
            entity.setPosRaw(pos.getX(), pos.getY(), pos.getZ());
            this.boss.level().addFreshEntity(entity);
        }
    }

    protected boolean teleportAway() {
        if (this.boss.level().isClientSide() || !this.boss.isAlive()) {
            return false;
        }
        double d = this.boss.getX() + (this.boss.getRandom().nextDouble() - 0.5) * 64.0;
        double e = this.boss.getY() + (double)(this.boss.getRandom().nextInt(64) - 16);
        double f = this.boss.getZ() + (this.boss.getRandom().nextDouble() - 0.5) * 64.0;
        return this.teleportTo(d, e, f);
    }

    private boolean teleportTo(double x, double y, double z) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos(x, y, z);
        while (mutable.getY() > this.boss.level().getMinBuildHeight() && !this.boss.level().getBlockState(mutable).blocksMotion()) {
            mutable.move(Direction.DOWN);
        }
        BlockState blockState = this.boss.level().getBlockState(mutable);
        boolean bl = blockState.blocksMotion();
        boolean bl2 = blockState.getFluidState().is(FluidTags.WATER);
        if (!bl || bl2) {
            return false;
        }
        Vec3 vec3d = this.boss.position();
        boolean bl3 = this.boss.randomTeleport(x, y, z, true);
        if (bl3) {
            this.boss.level().gameEvent(GameEvent.TELEPORT, vec3d, GameEvent.Context.of(this.boss));
            if (!this.boss.isSilent()) {
                this.boss.level().playSound(null, this.boss.xo, this.boss.yo, this.boss.zo, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0f, 1.0f);
                this.boss.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0f, 1.0f);
            }
        }
        return bl3;
    }

    private void explode() {
        this.boss.level().playSound(null, this.boss.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 5f, 1f);
        AABB chunkBox = new AABB(this.boss.blockPosition()).inflate(5);
        List<Entity> nearbyEntities = this.boss.level().getEntities(this.boss, chunkBox);
        for (Entity nearbyEntity : nearbyEntities) {
            if (nearbyEntity instanceof LivingEntity closestTarget) {
                double x = closestTarget.getX() - (this.boss.getX());
                double z = closestTarget.getZ() - this.boss.getZ();
                closestTarget.knockback(10F, -x, -z);
                closestTarget.hurt(this.boss.level().damageSources().mobAttack(this.boss), this.getModifiedDamage(30f));
            }
        }

        if (!this.boss.level().isClientSide()) {
            ParticleHandler.particleSphereList(this.boss.level(), 1000, this.boss.getX(), this.boss.getY(), this.boss.getZ(), 1f, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.LARGE_SMOKE);
        }
    }

    enum HitboxType {
        SWIPE,
        THRUST,
        BONK
    }
}
