package net.soulsweaponry.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.BigChungus;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.WeaponUtil;

import java.util.HashMap;
import java.util.List;

public class ChaosSkull extends WitherSkull {

    public ChaosSkull(EntityType<ChaosSkull> chaosSkullEntityType, Level world) {
        super(chaosSkullEntityType, world);
    }

    public ChaosSkull(double x, double y, double z, Vec3 velocity, Level world) {
        super(EntityRegistry.CHAOS_SKULL, world);
        this.moveTo(x, y, z, this.getYRot(), this.getXRot());
        this.reapplyPosition();
        this.assignDirectionalMovement(velocity, this.accelerationPower);
    }

    private void assignDirectionalMovement(Vec3 velocity, double accelerationPower) {
        this.setDeltaMovement(velocity.normalize().scale(accelerationPower));
        this.hasImpulse = true;
    }

    @Override
    protected float getInertia() {
        return 1f;
    }

    private float getModifiedDamage(float damage) {
        return damage* BossConfig.chaos_monarch_damage_modifier;
    }
    
    /**
     * On specifically entities hit, and will react only to instances of {@linkplain LivingEntity}.
     * Will do random effects that include random damage and random potion effects.
     * Via {@link #onHit(HitResult)}, it will call {@link #finisher()} to spawn particles and {@link #discard()} the projectile.
     * <p> The Default in the switch statement will always be triggered and will include the damaging effects while having only a small chance
     * for applying potion effects.
     * Potion effects will not be applied to the caster, although it would be funny seeing the boss suddenly turn invisible or
     * even invincible.
     * <p> The duration and amplifier of the effect won't be large as a minute levitation effect or weakness 50 will
     * be just unplayable.
     */
    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (entityHitResult.getEntity() != null && entityHitResult.getEntity() instanceof LivingEntity entity && this.getOwner() instanceof LivingEntity) {
            int rng = this.random.nextInt(3);
            if (rng == 0) {
                int duration = this.random.nextInt(160) + 40;
                int amplifier = this.random.nextInt(3);
                entity.addEffect(new MobEffectInstance(this.getPotionEffect(), duration, amplifier));
            }
            float damage = this.getModifiedDamage(this.random.nextInt(30) + 1);
            if (damage > this.getModifiedDamage(20)) {
                this.level().playSound(null, this.blockPosition(), SoundRegistry.CRIT_HIT_EVENT, SoundSource.HOSTILE, .5f, 1f);
            }
            entity.hurt(this.level().damageSources().mobAttack((LivingEntity)this.getOwner()), damage);
        }
    }

    /**
     * On any collision, could be both entities or blocks. It will always trigger when hitting entites.
     * Will do random effects that include spawning random hostile entites (since the user is a boss),
     * random amounts of lightning, randomly powerfull explosions, and other times just harmless spawning of bats or something
     * similar. In the end it will call {@link #finisher()} to spawn particles and {@link #discard()} the projectile.
     * <p> It will trigger an event random amount of times based on the rng in a switch statement.
     * <p> 1 = Wither Skeleton ambush
     * <p> 2 = Lightning storm
     * <p> 3 = Random hostile mobs
     * <p> 4 = Random passive mobs
     * <p> 5 = Randomly large explosion
     * <p> > Over 5 and under 0 will simply break the function and call {@link #finisher()}.
     */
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

        if (this.getOwner() instanceof LivingEntity && !this.level().isClientSide) {
            int amount = this.random.nextInt(5) + 1;
            int rng = this.random.nextInt(6);
            for (int i = 0; i < amount; i++) {
                switch (rng) {
                    case 1 -> {
                        WitherSkeleton skeleton = new WitherSkeleton(EntityType.WITHER_SKELETON, this.level());
                        skeleton.setPosRaw(this.getX(), this.getY(), this.getZ());
                        this.initEquip(skeleton);
                        this.level().addFreshEntity(skeleton);
                    }
                    case 2 -> {
                        LightningBolt lightningEntity = new LightningBolt(EntityType.LIGHTNING_BOLT, level());
                        lightningEntity.setPosRaw(this.getX(), this.getY(), this.getZ());
                        this.level().addFreshEntity(lightningEntity);
                    }
                    case 3 -> this.randomHostile().spawn((ServerLevel) this.level(), this.blockPosition(), EntitySpawnReason.EVENT);
                    case 4 -> this.randomPassive().spawn((ServerLevel) this.level(), this.blockPosition(), EntitySpawnReason.EVENT);
                    case 5 -> {
                        float power = this.random.nextFloat() * 3;
                        this.level().explode(this, this.level().damageSources().mobAttack((LivingEntity) this.getOwner()), new ExplosionDamageCalculator(), this.getX(), this.getY(), this.getZ(), power, false, Level.ExplosionInteraction.TNT);
                    }
                    default -> {
                        for (int j = 0; j < 2; j++) {
                            BigChungus chungus = new BigChungus(EntityRegistry.BIG_CHUNGUS, this.level());
                            chungus.setPosRaw(this.getX(), this.getY(), this.getZ());
                            this.level().addFreshEntity(chungus);
                        }
                    }
                }
            }
        }
        this.finisher();
    }

    private void initEquip(LivingEntity entity) {
        HashMap<ItemStack, EquipmentSlot> equip = new HashMap<>();
        equip.put(new ItemStack(Items.NETHERITE_HELMET), EquipmentSlot.HEAD);
        equip.put(new ItemStack(Items.NETHERITE_CHESTPLATE), EquipmentSlot.CHEST);
        equip.put(new ItemStack(Items.NETHERITE_LEGGINGS), EquipmentSlot.LEGS);
        equip.put(new ItemStack(Items.NETHERITE_BOOTS), EquipmentSlot.FEET);
        equip.put(new ItemStack(Items.STONE_SWORD), EquipmentSlot.MAINHAND);
        for (ItemStack stack : equip.keySet()) {
            if (entity.getRandom().nextDouble() < 0.5D) {
                if (!(stack.getItem() instanceof SwordItem)) {
                    WeaponUtil.applyEnchantment(entity.level(), stack, Enchantments.PROTECTION, 2);
                    WeaponUtil.applyEnchantment(entity.level(), stack, Enchantments.VANISHING_CURSE, 1);
                }
                entity.setItemSlot(equip.get(stack), stack);
            }
        }
    }

    private void finisher() {
        this.level().playSound(null, this.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1f, 1f);
        if (!this.level().isClientSide) {
            ParticleHandler.particleSphereList(this.level(), 100, this.getX(), this.getY(), this.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
        }
        this.discard();
    }

    /**
     * There are mainly bad/irritating effects with a few good ones sprinkled in, this is for a boss fight after all.
     */
    private Holder<MobEffect> getPotionEffect() {
        List<Holder<MobEffect>> effects = List.of(
            MobEffects.ABSORPTION,
            MobEffects.BAD_OMEN,
            MobEffects.BLINDNESS,
            MobEffects.DARKNESS,
            MobEffects.FIRE_RESISTANCE,
            MobEffects.GLOWING,
            MobEffects.DIG_SPEED,
            MobEffects.HUNGER,
            MobEffects.INVISIBILITY,
            MobEffects.JUMP,
            MobEffects.LEVITATION,
            MobEffects.DIG_SLOWDOWN,
            MobEffects.CONFUSION,
            MobEffects.NIGHT_VISION,
            MobEffects.POISON,
            MobEffects.REGENERATION,
            MobEffects.MOVEMENT_SLOWDOWN,
            MobEffects.SLOW_FALLING,
            MobEffects.MOVEMENT_SPEED,
            MobEffects.DAMAGE_BOOST,
            MobEffects.WEAKNESS,
            MobEffects.WITHER
        );
        return effects.get(this.random.nextInt(effects.size()));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 100) {
            this.finisher();
        }
    }

    private EntityType<?> randomHostile() {
        EntityType<?>[] hostileEntities = {
                EntityType.BLAZE, EntityType.CREEPER, EntityType.DROWNED, EntityType.ENDERMAN, EntityType.SILVERFISH,
                EntityType.SKELETON, EntityType.SLIME, EntityType.SPIDER, EntityType.WITCH, EntityType.WITHER_SKELETON,
                EntityType.ZOMBIE
        };
        return hostileEntities[this.random.nextInt(hostileEntities.length)];
    }

    private EntityType<?> randomPassive() {
        EntityType<?>[] passiveEntities = {
            EntityType.BAT, EntityType.BEE, EntityType.CHICKEN, EntityType.COD, EntityType.COW, EntityType.GLOW_SQUID,
                EntityType.HORSE, EntityType.LLAMA, EntityType.WANDERING_TRADER, EntityType.MOOSHROOM, EntityType.PIG,
                EntityType.POLAR_BEAR, EntityType.PUFFERFISH, EntityType.RABBIT, EntityType.SALMON
        };
        return passiveEntities[this.random.nextInt(passiveEntities.length)];
    }
}
