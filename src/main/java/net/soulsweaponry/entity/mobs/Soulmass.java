package net.soulsweaponry.entity.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ParticleRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.*;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.*;
import com.geckolib.animation.state.*;
import com.geckolib.animatable.manager.*;
import com.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class Soulmass extends Remnant implements GeoEntity, IAnimatedDeath {

    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    public int deathTicks;
    private List<Integer> summonIds = new ArrayList<>();

    private static final EntityDataAccessor<Boolean> CLAP = SynchedEntityData.defineId(Soulmass.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SMASH = SynchedEntityData.defineId(Soulmass.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> START_BEAM = SynchedEntityData.defineId(Soulmass.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STOP_BEAM = SynchedEntityData.defineId(Soulmass.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BEAMING = SynchedEntityData.defineId(Soulmass.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SACRIFICE = SynchedEntityData.defineId(Soulmass.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<BlockPos> BEAM_CORDS = SynchedEntityData.defineId(Soulmass.class, EntityDataSerializers.BLOCK_POS);

    public Soulmass(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        this.xpReward = 30;
    }

    private PlayState predicate(AnimationState<?> state) {
        if (this.getSacrifice()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("sacrifice"));
        } else if (this.getStartBeam()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("start_beam"));
        } else if (this.isShiftKeyDown()) {
            state.getController().setAnimation(RawAnimation.begin().then("start_beam", Animation.LoopType.HOLD_ON_LAST_FRAME));
        } else if (this.getStopBeam()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("stop_beam"));
        } else if (this.getBeaming()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("beaming"));
        } else if (this.getClap()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("clap"));
        } else if (this.getSmash()) {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("smash_ground"));
        } else {
            state.getController().setAnimation(RawAnimation.begin().thenPlay("idle"));
        }
        
        return PlayState.CONTINUE;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new SoulmassGoal(this));
        super.registerGoals();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public int getSoulAmount() {
        return 30;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CLAP, false);
        builder.define(SMASH, false);
        builder.define(START_BEAM, false);
        builder.define(STOP_BEAM, false);
        builder.define(BEAMING, false);
        builder.define(SACRIFICE, false);
        builder.define(BEAM_CORDS, BlockPos.ZERO);
    }

    public static AttributeSupplier.Builder createSoulmassAttributes() {
        return Mob.createMobAttributes()
        .add(Attributes.FOLLOW_RANGE, 20D)
        .add(Attributes.MAX_HEALTH, BossConfig.soulmass_health)
        .add(Attributes.MOVEMENT_SPEED, 0.28D)
        .add(Attributes.ATTACK_DAMAGE, 8.0D)
        .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
        .add(Attributes.ARMOR, BossConfig.soulmass_armor);
    }

    public void setClap(boolean bl) {
        this.entityData.set(CLAP, bl);
    }

    public boolean getClap() {
        return this.entityData.get(CLAP);
    }

    public void setSmash(boolean bl) {
        this.entityData.set(SMASH, bl);
    }

    public boolean getSmash() {
        return this.entityData.get(SMASH);
    }

    public void setStartBeam(boolean bl) {
        this.entityData.set(START_BEAM, bl);
    }

    public boolean getStartBeam() {
        return this.entityData.get(START_BEAM);
    }

    public void setStopBeam(boolean bl) {
        this.entityData.set(STOP_BEAM, bl);
    }

    public boolean getStopBeam() {
        return this.entityData.get(STOP_BEAM);
    }

    public void setBeaming(boolean bl) {
        this.entityData.set(BEAMING, bl);
    }

    public boolean getBeaming() {
        return this.entityData.get(BEAMING);
    }

    public void setSacrifice(boolean bl) {
        this.entityData.set(SACRIFICE, bl);
    }

    public boolean getSacrifice() {
        return this.entityData.get(SACRIFICE);
    }

    public void setBeamCords(double x, double y, double z) {
        this.entityData.set(BEAM_CORDS, BlockPos.containing(x, y, z));
    }

    public BlockPos getBeamCords() {
        return this.entityData.get(BEAM_CORDS);
    }

    public void resetAnimations() {
        this.setClap(false);
        this.setSmash(false);
        this.setBeaming(false);
        this.setStartBeam(false);
        this.setStopBeam(false);
    }

    @Override
    public int getTicksUntilDeath() {
        return 60;
    }

    @Override
    public void setDeath() {
        this.setSacrifice(true);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        this.setDeath();
    }

    @Override
    public int getDeathTicks() {
        return this.deathTicks;
    }

    @Override
    public void tickDeath() {
        this.deathTicks++;
        if (this.deathTicks >= this.getTicksUntilDeath() && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.POOF);
            CustomDeathHandler.deathExplosionEvent(this.level(), this.position(), SoundRegistry.DAWNBREAKER_EVENT, ParticleRegistry.PURPLE_FLAME, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.LARGE_SMOKE);
            this.sacrificeEvent();
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ModTags.Items.LOST_SOUL) && this.getHealth() < this.getMaxHealth()) {
            this.heal(10f);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            this.playAmbientSound();
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public void sacrificeEvent() {
        AABB chunkBox = new AABB(this.blockPosition()).inflate(16);
        List<Entity> nearbyEntities = this.level().getEntities(this, chunkBox);
        var atk = this.getAttribute(Attributes.ATTACK_DAMAGE);
        double damage = 16f;
        if (atk != null) {
            damage = atk.getValue() * 2f;
        }
        for (Entity nearbyEntity : nearbyEntities) {
            if (nearbyEntity instanceof Monster closestTarget) {
                closestTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                closestTarget.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
                closestTarget.hurt(this.level().damageSources().magic(), (float) damage);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putIntArray("summon_ids", this.summonIds);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("summon_ids")) {
            this.summonIds = WeaponUtil.arrayToList(nbt.getIntArray("summon_ids"));
        }
    }

    public void addSummonIds(int id) {
        this.summonIds.add(id);
    }

    public boolean hasSummonsAlive() {
        if (!this.level().isClientSide) {
            for (int id : summonIds) {
                if (level().getEntity(id) != null) {
                    return true;
                }
            }
        }
        this.summonIds.clear();
        return false;
    }

    static class SoulmassGoal extends Goal {
        private final Soulmass entity;
        private int attackCooldown;
        private int attackStatus;
        private int uniqueCooldown;
        private int nextAttack = 0;

        public SoulmassGoal(Soulmass entity) {
            this.entity = entity;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.entity.getTarget();
            return target != null && target.isAlive() && this.entity.canAttack(target);
        }

        @Override
        public void stop() {
            super.stop();
            this.entity.resetAnimations();
            this.entity.setAggressive(false);
            this.resetCooldowns(10, 10);
        }

        public void newAttack() {
            this.nextAttack = this.entity.random.nextInt(5);
        }

        private void resetCooldowns(int uniqueCooldown, int attackCooldown) {
            this.attackCooldown = attackCooldown;
            this.uniqueCooldown = uniqueCooldown;
            this.attackStatus = 0;
            this.newAttack();
        }

        public void tick() {
            if (attackCooldown > -1) {attackCooldown--;}
            if (uniqueCooldown > -1) {uniqueCooldown--;}
            LivingEntity target = this.entity.getTarget();
            
            if (target != null) {
                double distanceToEntity = this.entity.distanceToSqr(target);
                this.entity.setAggressive(true);
                this.entity.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());

                if (this.attackCooldown < 0) {
                    if (this.nextAttack > 1) {
                        this.entity.setClap(true);
                    } else if (this.uniqueCooldown > 10) {
                        this.newAttack();
                    }
                    if (this.uniqueCooldown < 0) {
                        if (this.nextAttack == 0) {
                            this.entity.setStartBeam(true);
                            this.resetCooldowns(80, 50);
                        } else if (this.nextAttack == 1) {
                            if (!this.entity.hasSummonsAlive()) {
                                this.entity.setSmash(true);
                            } else {
                                this.entity.setSmash(false);
                                this.newAttack();
                            }
                        }
                    }
                }

                if (this.entity.getClap()) {
                    attackStatus++;
                    if (this.attackStatus == 5) {
                        this.castSpell(target);
                    } else if (this.attackStatus >= 20) {
                        this.entity.setClap(false);
                        this.resetCooldowns(0, 10);
                    }
                }
                if (this.entity.getSmash()) {
                    attackStatus++;
                    if (this.attackStatus == 10) {
                        int[][] cords = {{4,4}, {-4,4}, {4,-4}, {-4,-4}};
                        for (int[] cord : cords) {
                            Vec3 pos = new Vec3(this.entity.getX() + cord[0], this.entity.getY(), this.entity.getZ() + cord[1]);
                            if (!this.entity.level().isClientSide) {
                                ParticleHandler.particleOutburstMap(this.entity.level(), 50, pos.x(), pos.y(), pos.z(), ParticleEvents.CONJURE_ENTITY_MAP, 1f);
                            }

                            this.entity.level().playSound(null, target.blockPosition(), SoundRegistry.NIGHTFALL_SPAWN_EVENT, SoundSource.PLAYERS, 0.6f, 1f);
                            SoulReaperGhost mob = new SoulReaperGhost(EntityRegistry.SOUL_REAPER_GHOST, this.entity.level());
                            mob.setSoulAmount(0);
                            this.entity.addSummonIds(mob.getId());
                            mob.setPosRaw(this.entity.getX() + cord[0], this.entity.getY() + .1f, this.entity.getZ() + cord[1]);
                            if (this.entity.getOwner() instanceof Player) {
                                mob.tame((Player) this.entity.getOwner());
                            }
                            this.entity.level().addFreshEntity(mob);
                        }
                    } else if (this.attackStatus >= 20) {
                        this.entity.setSmash(false);
                        this.resetCooldowns(100, 10);
                    }
                }
                if (this.entity.getStartBeam()) {
                    attackStatus++;
                    if (this.attackStatus == 12) {
                        this.entity.setBeaming(true);
                        this.attackStatus = 0;
                        this.entity.setStartBeam(false);
                    }
                }
                if (this.entity.getBeaming()) {
                    attackStatus++;
                    if (attackStatus > 30 || target.isDeadOrDying() || distanceToEntity > 140f) {
                        this.entity.setBeaming(false);
                        this.entity.setStopBeam(true);
                        this.attackStatus = 0;
                    }
                    this.entity.setBeamCords(target.getBlockX(), target.getEyeY(), target.getBlockZ());
                    var atk = this.entity.getAttribute(Attributes.ATTACK_DAMAGE);
                    double damage = 6f;
                    if (atk != null) {
                        damage = atk.getValue() * 0.8f;
                    }
                    if (attackStatus % 5 == 0 && distanceToEntity < 130f) {
                        target.hurt(this.entity.level().damageSources().mobAttack(this.entity), (float) damage);
                        this.entity.heal(2f);
                        this.entity.level().playSound(null, target.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1f, 1f);
                    }
                }
                if (this.entity.getStopBeam()) {
                    attackStatus++;
                    if (attackStatus == 12) {
                        this.entity.setStopBeam(false);
                        this.resetCooldowns(150, 10);
                    }
                }
                
                super.tick();
            }
        }

        protected void castSpell(LivingEntity livingEntity) {
            double d = Math.min(livingEntity.getY(), this.entity.getY());
            double e = Math.max(livingEntity.getY(), this.entity.getY()) + 1.0;
            float f = (float)Mth.atan2(livingEntity.getZ() - this.entity.getZ(), livingEntity.getX() - this.entity.getX());
            if (this.entity.distanceToSqr(livingEntity) < 9.0) {
                float g;
                int i;
                for (i = 0; i < 5; ++i) {
                    g = f + (float)i * (float)Math.PI * 0.4f;
                    this.conjureFangs(this.entity.getX() + (double)Mth.cos(g) * 1.5, this.entity.getZ() + (double)Mth.sin(g) * 1.5, d, e, g, 0);
                }
                for (i = 0; i < 8; ++i) {
                    g = f + (float)i * (float)Math.PI * 2.0f / 8.0f + 1.2566371f;
                    this.conjureFangs(this.entity.getX() + (double)Mth.cos(g) * 2.5, this.entity.getZ() + (double)Mth.sin(g) * 2.5, d, e, g, 3);
                }
            } else {
                for (int i = 0; i < 16; ++i) {
                    double h = 1.25 * (double)(i + 1);
                    this.conjureFangs(this.entity.getX() + (double)Mth.cos(f) * h, this.entity.getZ() + (double)Mth.sin(f) * h, d, e, f, i);
                }
            }
        }

        @SuppressWarnings("all")
        private void conjureFangs(double x, double z, double maxY, double y, float yaw, int warmup) {
            BlockPos blockPos = new BlockPos((int) x, (int) y, (int) z);
            boolean bl = false;
            double d = 0.0;
            do {
                BlockState blockState2;
                VoxelShape voxelShape;
                BlockPos blockPos2;
                BlockState blockState;
                if (!(blockState = this.entity.level().getBlockState(blockPos2 = blockPos.below())).isFaceSturdy(this.entity.level(), blockPos2, Direction.UP)) continue;
                if (!this.entity.level().isEmptyBlock(blockPos) && !(voxelShape = (blockState2 = this.entity.level().getBlockState(blockPos)).getCollisionShape(this.entity.level(), blockPos)).isEmpty()) {
                    d = voxelShape.max(Direction.Axis.Y);
                }
                bl = true;
                break;
            } while ((blockPos = blockPos.below()).getY() >= Mth.floor(maxY) - 1);
            if (bl) {
                this.entity.level().addFreshEntity(new EvokerFangs(this.entity.level(), x, (double)blockPos.getY() + d, z, yaw, warmup, this.entity));
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.0D, 0.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isShiftKeyDown() && !this.isDeadOrDying()) {
            this.soulCircle(this.level(), this.getX(), this.getEyeY() + 1.0F, this.getZ());
            if (this.getHealth() < this.getMaxHealth()) {
                this.heal((float) (0.002 * this.getMaxHealth()));
            }
        } else if (this.getBeaming()) {
            double e = this.getBeamCords().getX() - this.getX();
            double f = this.getBeamCords().getY() - this.getEyeY();
            double g = this.getBeamCords().getZ() - this.getZ();
            double h = Math.sqrt(e * e + f * f + g * g);
            e /= h;
            f /= h;
            g /= h;
            double j = this.random.nextDouble();
            for (int i = 0; i < 10; i++) {
                j += .5f + this.random.nextDouble();
                this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + e * j, this.getEyeY() + 1 + f * j, this.getZ() + g * j, 0.0D, 0.0D, 0.0D);
                this.level().addParticle(ParticleTypes.SOUL, this.getX() + e * j, this.getEyeY() + 1 + f * j, this.getZ() + g * j, 0.0D, 0.0D, 0.0D);
            }
            this.soulCircle(this.level(), this.getX(), this.getEyeY() + 1.0F, this.getZ());
        }
    }

    public void soulCircle(Level world, double x, double y, double z) {
        double points = 30;
        double phi = Math.PI * (3. - Math.sqrt(5.));
        for (int i = 0; i < points; i++) {
            double velocityY = 1 - (i/(points - 1)) * 2;
            double radius = Math.sqrt(1 - velocityY*velocityY);
            double theta = phi * i;
            double velocityX = Math.cos(theta) * radius;
            double velocityZ = Math.sin(theta) * radius;
            world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, true, x + velocityX/2, y + velocityY/2, z + velocityZ/2, 0, 0, 0);
        } 
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundRegistry.SOULMASS_IDLE_EVENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TOTEM_USE;
    }

    @Override
    public void initEquip() {}

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }
    
}
