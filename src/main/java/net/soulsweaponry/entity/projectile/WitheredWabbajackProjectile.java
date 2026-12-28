package net.soulsweaponry.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.LuckChosenObject;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Only extends WitherSkullEntity to use the renderer of it without other mods crashing due to miss-assigning classes
public class WitheredWabbajackProjectile extends WitherSkull {

    private static final List<LuckChosenObject<EntityType<?>>> ENTITIES = new ArrayList<>();
    private static final List<LuckChosenObject<CollisionEffect>> COLLISIONS = new ArrayList<>();
    private static final List<LuckChosenObject<EntityHitEffect>> ENTITY_EFFECTS = new ArrayList<>();

    // Default values
    public EntityHitAttributes entityHitAttributes = new EntityHitAttributes(
            75, 5, 5,
            3, 1, 0.5f,
            300, 50, 50
    );
    public CollisionAttributes collisionAttributes = new CollisionAttributes(
            10, 1, 1
    );

    public WitheredWabbajackProjectile(EntityType<? extends WitheredWabbajackProjectile> entityType, Level world) {
        super(entityType, world);
    }
    
    public WitheredWabbajackProjectile(Level world, LivingEntity owner, Vec3 velocity) {
        this(owner.getX(), owner.getY(), owner.getZ(), velocity, world);
        this.setOwner(owner);
        this.setRot(owner.getYRot(), owner.getXRot());
    }

    public WitheredWabbajackProjectile(double x, double y, double z, Vec3 velocity, Level world) {
        super(EntityRegistry.WITHERED_WABBAJACK_PROJECTILE, world);
        this.moveTo(x, y, z, this.getYRot(), this.getXRot());
        this.reapplyPosition();
        this.assignDirectionalMovement(velocity, this.accelerationPower);
    }

    public void assignDirectionalMovement(Vec3 velocity, double accelerationPower) {
        this.setDeltaMovement(velocity.normalize().scale(accelerationPower));
        this.hasImpulse = true;
    }

    @Override
    protected float getInertia() {
        return 1f;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (!this.level().isClientSide()) {
            Entity entity = entityHitResult.getEntity();
            Entity owner = this.getOwner();
            if (entity instanceof LivingEntity target && owner instanceof LivingEntity user) {
                int power = (int) (this.getBound(this.entityHitAttributes.powerBound , this.entityHitAttributes.powerLuckMod, user)
                        + WeaponUtil.getLuckFactor(user) * this.entityHitAttributes.powerLuckFactorMod);
                int amplifier = (int) (this.getBound(this.entityHitAttributes.ampBound , this.entityHitAttributes.ampLuckMod, user)
                        + WeaponUtil.getLuckFactor(user) * this.entityHitAttributes.ampLuckFactorMod);
                int duration = (int) (this.getBound(this.entityHitAttributes.durationBound , this.entityHitAttributes.durationLuckMod, user)
                        + WeaponUtil.getLuckFactor(user) * this.entityHitAttributes.durationLuckFactorMod);
                switch (this.getRandomEntityHitEffect(user)) {
                    case RANDOM_EFFECT_TARGET ->
                            target.addEffect(new MobEffectInstance(this.getRandomEffect(true), duration, amplifier));
                    case RANDOM_EFFECT_USER ->
                            user.addEffect(new MobEffectInstance(this.getRandomEffect(false), duration, amplifier));
                    case DROP_ARMOR -> {
                        boolean luck = this.getBound(20, 1, user) + WeaponUtil.getLuckFactor(user) > 10;
                        LivingEntity living = luck ? target : user;
                        living.getArmorSlots().iterator().forEachRemaining(itemStack -> {
                            boolean bl = this.random.nextBoolean();
                            if (bl) {
                                ItemStack separate = itemStack.copy();
                                living.spawnAtLocation(separate);
                                itemStack.shrink(1);
                                level().playSound(null, living.blockPosition(), SoundEvents.ARMOR_STAND_BREAK, SoundSource.PLAYERS, 1f, 1f);
                            }
                        });
                    }
                    case LAUNCH -> target.push(0, power * 0.05f, 0);
                    case CHUNGUS_TONIC -> target.addEffect(new MobEffectInstance(EffectRegistry.CHUNGUS_TONIC_EFFECT, 200, 0));
                    default -> { // RANDOM_DAMAGE
                        if (power > 50) {
                            level().playSound(null, this.blockPosition(), SoundRegistry.CRIT_HIT_EVENT, SoundSource.PLAYERS, .5f, 1f);
                        }
                        target.hurt(this.level().damageSources().magic(), power);
                    }
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 100) {
            this.resetListLuckFactors();
            this.discard();
        }
    }

    private void resetListLuckFactors() {
        for (LuckChosenObject<?> luckChosenEntity : ENTITIES) {
            luckChosenEntity.setLuckFactor(10);
        }
        for (LuckChosenObject<?> luckChosenEntity : COLLISIONS) {
            luckChosenEntity.setLuckFactor(10);
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        HitResult.Type type = hitResult.getType();
        if (type == HitResult.Type.ENTITY) {
            this.onHitEntity((EntityHitResult)hitResult);
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, hitResult.getLocation(), GameEvent.Context.of(this, null));
        } else if (type == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            this.onHitBlock(blockHitResult);
            BlockPos blockPos = blockHitResult.getBlockPos();
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, blockPos, GameEvent.Context.of(this, this.level().getBlockState(blockPos)));
        }
        if (this.getOwner() != null && this.getOwner() instanceof LivingEntity) {
            this.randomCollisionEffect((LivingEntity)this.getOwner());
        }
        this.resetListLuckFactors();
        this.discard();
    }

    private void randomCollisionEffect(LivingEntity user) {
        int power = (int) (this.getBound(this.collisionAttributes.powerBound , this.collisionAttributes.powerLuckMod, user)
                        + WeaponUtil.getLuckFactor(user) * this.collisionAttributes.powerLuckFactorMod);
        boolean unluckyAf = this.getBound(100 , 10, user) == 1;
        if (unluckyAf) {
            boolean isWarden = this.random.nextBoolean();
            for (int i = 0; i < 3; i++) {
                if (isWarden && !this.level().isClientSide()) {
                    Warden warden = new Warden(EntityType.WARDEN, level());
                    warden.finalizeSpawn((ServerLevelAccessor) level(), level().getCurrentDifficultyAt(user.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
                    warden.setPosRaw(this.getX(), this.getY(), this.getZ());
                    warden.increaseAngerAt(user, 80, true);
                    level().addFreshEntity(warden);
                } else {
                    WitherBoss boss = new WitherBoss(EntityType.WITHER, level());
                    boss.setPosRaw(this.getX(), this.getY(), this.getZ());
                    level().addFreshEntity(boss);
                }
            }
            return;
        }
        switch (this.getCollisionEffectType(user)) {
            case BATS -> {
                for (int i = 0; i < power * 2; i++) {
                    Bat bat = new Bat(EntityType.BAT, level());
                    bat.setPosRaw(this.getX(), this.getY(), this.getZ());
                    this.level().addFreshEntity(bat);
                }
            }
            case DARKNESS -> {
                level().playSound(null, this.blockPosition(), SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 1f, 1f);
                level().playSound(null, this.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1f, 1f);
                user.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
            }
            case LIGHTNING -> {
                for (int i = 0; i < power; i++) {
                    LightningBolt entity = new LightningBolt(EntityType.LIGHTNING_BOLT, level());
                    entity.setPosRaw(this.getX(), this.getY(), this.getZ());
                    this.level().addFreshEntity(entity);
                }
            }
            case PARTICLES -> {
                if (!this.level().isClientSide()) {
                    ParticleOptions particle = this.getRandomParticle();
                    int amount = 1000;
                    if (particle == ParticleTypes.ELDER_GUARDIAN) {
                        amount = 1;
                    }
                    ParticleHandler.particleSphereList(this.level(), amount, this.getX(), this.getY(), this.getZ(), 1f, particle);
                }
            }
            case RANDOM_ENTITY -> this.summonRandomEntity(user, power);
            case SPECIFIC_ENTITY -> this.summonSpecificEntity(user, power);
            case CURSE -> {
                this.level().addParticle(ParticleTypes.ELDER_GUARDIAN, this.getX(), this.getY(), this.getZ(), 0f, 0f, 0f);
                this.level().playSound(null, user.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1f, 1f);
                user.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 5));
            }
            default -> {
                boolean bl = level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
                this.level().explode(this.getOwner(), this.getX(), this.getY(), this.getZ(), power, bl, bl ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.TRIGGER);
            }
        }
    }

    private ParticleOptions getRandomParticle() {
        Random number = new Random();
        ArrayList<ParticleOptions> arr = new ArrayList<>();
        BuiltInRegistries.PARTICLE_TYPE.stream().forEach(p -> {
            if (p instanceof ParticleOptions d) {
                arr.add(d);
            }
        });
        int rng = number.nextInt(arr.size());
        return arr.get(rng);
    }

    private void summonSpecificEntity(LivingEntity user, int power) {
        if (!this.level().isClientSide()) {
            EntityType<?> type = this.getEntityType(user);
            for (int i = 0; i < power; i++) {
                type.spawn((ServerLevel) this.level(), this.blockPosition(), EntitySpawnReason.EVENT);
            }
        }
    }

    private void summonRandomEntity(LivingEntity user, int power) {
        if (!this.level().isClientSide()) {
            for (int i = 0; i < power; i++) {
                EntityType<?> type = this.getEntityType(user);
                type.spawn((ServerLevel) this.level(), this.blockPosition(), EntitySpawnReason.EVENT);
            }
        }
    }

    private int getBound(int bound, int luckModifier, LivingEntity user) {
        int b = bound + WeaponUtil.getLuckFactor(user) * luckModifier;
        return b > 0 ? this.random.nextInt(b) : 1;
    }

    private CollisionEffect getCollisionEffectType(LivingEntity user) {
        return WeaponUtil.getRandomlyChosenObject(user, COLLISIONS, false);
    }

    private EntityType<?> getEntityType(LivingEntity user) {
        return WeaponUtil.getRandomlyChosenObject(user, ENTITIES, false);
    }

    private Holder<MobEffect> getRandomEffect(boolean flipLuckTypes) {
        if (this.getOwner() instanceof LivingEntity) {
            return WeaponUtil.getRandomlyChosenObject((LivingEntity)this.getOwner(), this.getEffectList(), flipLuckTypes);
        } else {
            //Glowing as default incase nothing works
            return MobEffects.GLOWING;
        }
    }

    private EntityHitEffect getRandomEntityHitEffect(LivingEntity user) {
        return WeaponUtil.getRandomlyChosenObject(user, ENTITY_EFFECTS, false);
    }

    private List<LuckChosenObject<Holder<MobEffect>>> getEffectList() {
        List<LuckChosenObject<Holder<MobEffect>>> list = new ArrayList<>();
        for (Holder<MobEffect> entry : BuiltInRegistries.MOB_EFFECT.asHolderIdMap()) {
            MobEffect effect = entry.value();
            WeaponUtil.LuckType type;
            switch (effect.getCategory()) {
                case HARMFUL -> type = WeaponUtil.LuckType.BAD;
                case BENEFICIAL -> type = WeaponUtil.LuckType.GOOD;
                default -> type = WeaponUtil.LuckType.NEUTRAL;
            }
            list.add(new LuckChosenObject<>(entry, type));
        }
        return list;
    }

    public void setEntityHitAttributes(EntityHitAttributes entityHitAttributes) {
        this.entityHitAttributes = entityHitAttributes;
    }

    public void setCollisionAttributes(CollisionAttributes collisionAttributes) {
        this.collisionAttributes = collisionAttributes;
    }

    static {
        ENTITIES.add(new LuckChosenObject<>(EntityType.CREEPER, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.ZOMBIE, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.ENDERMITE, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.BEE, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.PUFFERFISH, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.VEX, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.SKELETON, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.DROWNED, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.GUARDIAN, WeaponUtil.LuckType.BAD));
        ENTITIES.add(new LuckChosenObject<>(EntityType.SALMON, WeaponUtil.LuckType.NEUTRAL));
        ENTITIES.add(new LuckChosenObject<>(EntityType.COW, WeaponUtil.LuckType.NEUTRAL));
        ENTITIES.add(new LuckChosenObject<>(EntityType.COD, WeaponUtil.LuckType.NEUTRAL));
        ENTITIES.add(new LuckChosenObject<>(EntityType.TROPICAL_FISH, WeaponUtil.LuckType.NEUTRAL));
        ENTITIES.add(new LuckChosenObject<>(EntityType.WANDERING_TRADER, WeaponUtil.LuckType.NEUTRAL));
        ENTITIES.add(new LuckChosenObject<>(EntityType.CHICKEN, WeaponUtil.LuckType.NEUTRAL));
        ENTITIES.add(new LuckChosenObject<>(EntityType.SHEEP, WeaponUtil.LuckType.NEUTRAL));
        ENTITIES.add(new LuckChosenObject<>(EntityType.EXPERIENCE_ORB, WeaponUtil.LuckType.GOOD));
    }

    static {
        COLLISIONS.add(new LuckChosenObject<>(CollisionEffect.RANDOM_ENTITY, WeaponUtil.LuckType.BAD));
        COLLISIONS.add(new LuckChosenObject<>(CollisionEffect.SPECIFIC_ENTITY, WeaponUtil.LuckType.BAD));
        COLLISIONS.add(new LuckChosenObject<>(CollisionEffect.BATS, WeaponUtil.LuckType.BAD));
        COLLISIONS.add(new LuckChosenObject<>(CollisionEffect.PARTICLES, WeaponUtil.LuckType.BAD));
        COLLISIONS.add(new LuckChosenObject<>(CollisionEffect.DARKNESS, WeaponUtil.LuckType.BAD));
        COLLISIONS.add(new LuckChosenObject<>(CollisionEffect.CURSE, WeaponUtil.LuckType.BAD));
        COLLISIONS.add(new LuckChosenObject<>(CollisionEffect.LIGHTNING, WeaponUtil.LuckType.GOOD));
        COLLISIONS.add(new LuckChosenObject<>(CollisionEffect.EXPLOSION, WeaponUtil.LuckType.GOOD));
    }

    static {
        ENTITY_EFFECTS.add(new LuckChosenObject<>(EntityHitEffect.RANDOM_EFFECT_TARGET, WeaponUtil.LuckType.NEUTRAL, 40));
        ENTITY_EFFECTS.add(new LuckChosenObject<>(EntityHitEffect.RANDOM_EFFECT_USER, WeaponUtil.LuckType.NEUTRAL, 30));
        ENTITY_EFFECTS.add(new LuckChosenObject<>(EntityHitEffect.DROP_ARMOR, WeaponUtil.LuckType.NEUTRAL, 5));
        ENTITY_EFFECTS.add(new LuckChosenObject<>(EntityHitEffect.RANDOM_DAMAGE, WeaponUtil.LuckType.NEUTRAL, 40));
        ENTITY_EFFECTS.add(new LuckChosenObject<>(EntityHitEffect.LAUNCH, WeaponUtil.LuckType.NEUTRAL, 10));
        ENTITY_EFFECTS.add(new LuckChosenObject<>(EntityHitEffect.CHUNGUS_TONIC, WeaponUtil.LuckType.NEUTRAL, 10));
    }

    enum CollisionEffect {
        LIGHTNING, RANDOM_ENTITY, SPECIFIC_ENTITY, BATS, PARTICLES, DARKNESS, EXPLOSION, CURSE
    }

    enum EntityHitEffect {
        RANDOM_EFFECT_TARGET, RANDOM_EFFECT_USER, DROP_ARMOR, RANDOM_DAMAGE, LAUNCH, CHUNGUS_TONIC
    }

    public record EntityHitAttributes(
            int powerBound, int powerLuckMod, float powerLuckFactorMod,
            int ampBound, int ampLuckMod, float ampLuckFactorMod,
            int durationBound, int durationLuckMod, float durationLuckFactorMod
    ) {}

    public record CollisionAttributes(
            int powerBound, int powerLuckMod, float powerLuckFactorMod
    ) {}
}
