package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.projectile.SilverBulletEntity;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.registry.DamageSourceRegistry;
import net.soulsweaponry.registry.EnchantRegistry;
import net.soulsweaponry.registry.ItemRegistry;
import net.soulsweaponry.util.ModTags;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public class ShootSilverBullet implements IAbility {

    public final float damage;
    public final float velocity;
    public final float divergence;
    public final int postureLoss;
    public final float postureLossPerVisceral;
    public final int projectileCount;
    public final float projectileCountPerLvl;
    public final int bulletsNeededWithInfinity;
    public final int bulletsNeeded;
    public final int levelToUnlockInfinity;
    public final int stackDamage;
    public final int maxProjectileAge;
    public final int maxProjectileAgeEthereal;
    public final int minCooldown;
    public final int cooldown;
    public final int reducedCooldownPerFastHands;
    public final int particleAmount;
    public final float particleSpread;
    public final boolean bypassIFrames;

    public ShootSilverBullet(
            float damage, float velocity, float divergence, int postureLoss, float postureLossPerVisceral,
            int projectileCount, float projectileCountPerLvl, int bulletsNeededWithInfinity, int bulletsNeeded,
            int levelToUnlockInfinity, int stackDamage, int maxProjectileAge, int maxProjectileAgeEthereal,
            int minCooldown, int cooldown, int reducedCooldownPerFastHands, int particleAmount, float particleSpread,
            boolean bypassIFrames
    ) {
        this.damage = damage;
        this.velocity = velocity;
        this.divergence = divergence;
        this.postureLoss = postureLoss;
        this.postureLossPerVisceral = postureLossPerVisceral;
        this.projectileCount = projectileCount;
        this.projectileCountPerLvl = projectileCountPerLvl;
        this.bulletsNeededWithInfinity = bulletsNeededWithInfinity;
        this.bulletsNeeded = bulletsNeeded;
        this.levelToUnlockInfinity = levelToUnlockInfinity;
        this.stackDamage = stackDamage;
        this.maxProjectileAge = maxProjectileAge;
        this.maxProjectileAgeEthereal = maxProjectileAgeEthereal;
        this.minCooldown = minCooldown;
        this.cooldown = cooldown;
        this.reducedCooldownPerFastHands = reducedCooldownPerFastHands;
        this.particleAmount = particleAmount;
        this.particleSpread = particleSpread;
        this.bypassIFrames = bypassIFrames;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        ItemStack bulletStack = this.canShoot(user, stack);
        if (bulletStack != null) {
            this.shootProjectiles(world, user, stack);
            this.spawnShotParticles(world, user, this.particleAmount, this.particleSpread);
            this.postShot(world, user, stack);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.fail(stack);
    }

    public void shootProjectiles(Level world, Player user, ItemStack stack) {
        int projectileCount = (int) (this.projectileCount + this.projectileCountPerLvl * WeaponUtil.getUpgradeLevel(stack));
        for (int i = 0; i < projectileCount; i++) {
            AbstractArrow entity = this.createSilverBulletEntity(world, user, stack);
            world.addFreshEntity(entity);
        }
    }

    public AbstractArrow createSilverBulletEntity(Level world, LivingEntity shooter, ItemStack gunStack) {
        if (WeaponUtil.getLevel(gunStack, EnchantRegistry.MISFIRE_CURSE) > 0 && !world.isClientSide && shooter.getRandom().nextDouble() < ConfigConstructor.misfire_curse_enchant_trigger_chance) {
            world.explode(null, shooter.getX(), shooter.getY(0.5f), shooter.getZ(), 3f, true, Level.ExplosionInteraction.MOB);
            shooter.igniteForSeconds(3);
        }
        float power = this.getCalculatedDamage(this.damage, gunStack);
        int ethereal = WeaponUtil.getLevel(gunStack, EnchantRegistry.ETHEREAL);
        int explosivePower = WeaponUtil.getLevel(gunStack, EnchantRegistry.EXPLOSIVE_ROUNDS);
        int chainLightningLevel = WeaponUtil.getLevel(gunStack, EnchantRegistry.CHAIN_LIGHTNING);
        int blightCarrierLevel = WeaponUtil.getLevel(gunStack, EnchantRegistry.BLIGHT_CARRIER);
        int freezeLevel = WeaponUtil.getLevel(gunStack, EnchantRegistry.FROSTSILVER);
        int phantomTraceLevel = WeaponUtil.getLevel(gunStack, EnchantRegistry.PHANTOM_TRACE);
        int tetherLevel = WeaponUtil.getLevel(gunStack, EnchantRegistry.TETHER);
        int ricochetLevel = WeaponUtil.getLevel(gunStack, EnchantRegistry.RICOCHET);

        SilverBulletEntity entity = this.getModdedProjectile(world, shooter, gunStack);
        if (this.bypassIFrames) {
            entity.setCustomDamageSource(DamageSourceRegistry.create(entity.level(), DamageSourceRegistry.SILVER_BULLET_BYPASS_COOLDOWN));
        }
        entity.setPosRaw(shooter.getX(), shooter.getEyeY() - 0.4f, shooter.getZ());
        entity.pickup = AbstractArrow.Pickup.DISALLOWED;
        entity.setMaxAge(this.maxProjectileAge);
        if (ethereal > 0) {
            entity.setNoPhysics(true);
            entity.setEthereal(true);
            entity.setMaxAge(this.maxProjectileAgeEthereal);
        }
        entity.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot(), 0.0F, this.velocity, this.divergence);
        entity.setPostureLoss(this.getPostureLoss(gunStack));
        entity.setBaseDamage(power);
        if (explosivePower > 0) {
            entity.setExplosionPower(explosivePower);
        }
        if (chainLightningLevel > 0) {
            entity.setChainLightningDamage(this.damage * chainLightningLevel * ConfigConstructor.chain_lightning_enchant_damage_mod_per_level);
            entity.setChainLightningRange(chainLightningLevel * ConfigConstructor.chain_lightning_enchant_range_per_level);
        }
        if (blightCarrierLevel > 0) {
            entity.setBlightCarrier((int) (blightCarrierLevel * ConfigConstructor.blight_carrier_enchant_blight_per_level));
        }
        if (freezeLevel > 0) {
            entity.setFreezeAmplifier((int) (freezeLevel * ConfigConstructor.frostsilver_enchant_permafrost_per_level));
        }
        if (tetherLevel > 0 && ricochetLevel == 0) {
            entity.setTether(tetherLevel);
        }
        if (ricochetLevel > 0) {
            entity.setRicochetBounces((int) (ricochetLevel * ConfigConstructor.ricochet_enchant_bounce_per_level));
        }
        if (phantomTraceLevel > 0) {
            for (int i = 1; i < phantomTraceLevel + 1; i++) {
                SilverBulletEntity copy = this.getModdedProjectile(world, shooter, gunStack);
                copy.restoreFrom(entity);
                copy.setNoPhysics(ethereal > 0);
                copy.setEthereal(ethereal > 0);
                copy.setUUID(UUID.randomUUID());
                copy.setEchoCopy(true);
                copy.setEchoCopyTimer(10 * i);
                copy.setMaxEchoDelay(10 * i);
                copy.setBaseDamage(this.getCalculatedDamage(this.damage * ConfigConstructor.phantom_trace_enchant_phantom_projectile_damage_mod, gunStack));
                world.addFreshEntity(copy);
            }
        }
        return entity;
    }

    @Nullable
    public ItemStack canShoot(Player user, ItemStack stack) {
        boolean infinity = this.hasInfinity(stack);
        boolean bl = user.getAbilities().instabuild || (infinity && this.bulletsNeededWithInfinity <= 0);
        ItemStack bullet = this.getProjectileType(user, stack);
        if (!bullet.isEmpty() || bl) {
            if (bullet.isEmpty()) {
                return new ItemStack(ItemRegistry.SILVER_BULLET);
            }
            int toRemove = bl ? 0 : this.getBulletsNeeded(stack);
            Item bulletItem = ItemRegistry.SILVER_BULLET;
            if (infinity) {
                return bullet;
            }
            for (int slot = 0; slot < user.getInventory().getContainerSize() && toRemove > 0; slot++) {
                ItemStack slotStack = user.getInventory().getItem(slot);
                if (slotStack.is(bulletItem)) {
                    int removed = Math.min(slotStack.getCount(), toRemove);
                    slotStack.shrink(removed);
                    toRemove -= removed;
                }
            }
            return bullet;
        }
        return null;
    }

    public ItemStack getProjectileType(Player player, ItemStack stack) {
        int needed = this.getBulletsNeeded(stack);
        Item bulletItem = ItemRegistry.SILVER_BULLET;
        ItemStack held = ProjectileWeaponItem.getHeldProjectile(player, this.getProjectiles());
        if (!held.isEmpty()) return held;

        int totalFound = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack slotStack = player.getInventory().getItem(slot);
            if (slotStack.is(bulletItem)) {
                totalFound += slotStack.getCount();
                if (totalFound >= needed) break;
            }
        }
        if (totalFound < needed) {
            if (player.getAbilities().instabuild) {
                return new ItemStack(bulletItem, needed);
            }
            else {
                return ItemStack.EMPTY;
            }
        }
        return new ItemStack(bulletItem, needed);
    }

    public SilverBulletEntity getModdedProjectile(Level world, LivingEntity shooter, ItemStack gunStack) {
        return new SilverBulletEntity(world, shooter, gunStack);
    }

    public void spawnShotParticles(Level world, Player user, int amount, float spread) {
        Vec3 look = user.getLookAngle();
        Vec3 eyePos = user.getEyePosition();
        Vec3 muzzle = eyePos.add(look);

        RandomSource rand = user.getRandom();
        for (int i = 0; i < amount; i++) {
            double vx = look.x + rand.nextGaussian() * spread;
            double vy = look.y + rand.nextGaussian() * spread;
            double vz = look.z + rand.nextGaussian() * spread;
            if (i % 2 == 0) {
                world.addParticle(ParticleTypes.FLAME, true,
                        muzzle.x, muzzle.y, muzzle.z,
                        vx, vy, vz);
            } else {
                world.addParticle(ParticleTypes.SMOKE, true,
                        muzzle.x, muzzle.y, muzzle.z,
                        vx, vy, vz);
            }
            world.addParticle(ParticleTypes.SMOKE, true,
                    muzzle.x, muzzle.y, muzzle.z,
                    vx, vy, vz);
        }
    }

    public void postShot(Level world, Player user, ItemStack stack) {
        world.playSound(user, user.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f,1f);
        stack.hurtAndBreak(this.stackDamage, user, WeaponUtil.getActiveHandSlot(user));
        user.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        if (!user.isCreative()) {
            this.applyItemCooldown(stack, user, this.getCooldown(stack));
        }
    }

    public int getCooldown(ItemStack stack) {
        return Math.max(this.minCooldown, this.cooldown - this.getReducedCooldown(stack));
    }

    public int getPostureLoss(ItemStack stack) {
        int lvl = WeaponUtil.getLevel(stack, EnchantRegistry.VISCERAL);
        return (int) (this.postureLoss + lvl * this.postureLossPerVisceral);
    }

    /**
     * Calculates the damage so that the input damage equals the damage dealt, factoring velocity damage increase so that the config reflects correct sum.
     * @return damage value the projectile needs to afflict the resultDamage parameter inputted
     */
    public float getCalculatedDamage(float damage, ItemStack gunStack) {
        // double attr = shooter.getAttributeValue(EntityAttributes_RangedWeapon.DAMAGE.entry); If weapon with bonus was held in offhand (with ANY attribute bonus), it would apply to main hand weapon >:(
        damage += gunStack.getOrDefault(ComponentRegistry.GUN_BONUS_DAMAGE, 0f); // Damage per level is from the upgrade recipe file instead
        return damage / this.velocity;
    }

    public int getReducedCooldown(ItemStack stack) {
        return WeaponUtil.getLevel(stack, EnchantRegistry.FAST_HANDS) * this.reducedCooldownPerFastHands;
    }

    public boolean hasInfinity(ItemStack stack) {
        return EnchantmentHelper.hasTag(stack, ModTags.Enchantments.PREVENTS_AMMO_CONSUME) || WeaponUtil.getUpgradeLevel(stack) >= this.levelToUnlockInfinity;
    }

    public int getBulletsNeeded(ItemStack stack) {
        return this.hasInfinity(stack) ? this.bulletsNeededWithInfinity : this.bulletsNeeded;
    }

    @Override
    public Predicate<ItemStack> getProjectiles() {
        return (stack) -> stack.is(ItemRegistry.SILVER_BULLET) && stack.getCount() >= this.getBulletsNeeded(stack);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        float bonus = stack.getOrDefault(ComponentRegistry.GUN_BONUS_DAMAGE, 0f);
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        MutableComponent damage = Component.literal(String.format("%.1f", (this.damage + bonus)));
        MutableComponent postureLoss = Component.literal(String.valueOf(this.getPostureLoss(stack)));
        MutableComponent cooldown = Component.literal(String.valueOf(this.getCooldown(stack)));
        if (bonus > 0) {
            damage.withStyle(ChatFormatting.BLUE);
        }
        if (this.getPostureLoss(stack) > this.postureLoss) {
            postureLoss.withStyle(ChatFormatting.BLUE);
        }
        if (this.getCooldown(stack) < this.cooldown) {
            cooldown.withStyle(ChatFormatting.BLUE);
        }
        tooltip.add(Component.translatable("tooltip.soulsweapons.gun_posture_loss").append(postureLoss).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.gun_posture_loss_on_players", Mth.floor(ConfigConstructor.silver_bullet_posture_loss_on_player_modifier * 100f) + "%").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.gun_damage").withStyle(ChatFormatting.GRAY).append(damage));
        tooltip.add(Component.translatable("tooltip.soulsweapons.gun_cooldown").append(cooldown).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.gun_bullets_used").append(Component.literal(String.valueOf(this.bulletsNeeded))).withStyle(ChatFormatting.GRAY));
        if (lvl >= this.levelToUnlockInfinity) {
            tooltip.add(Component.translatable("enchantment.minecraft.infinity").withStyle(ChatFormatting.BLUE));
        }
        return tooltip;
    }
}
