package net.soulsweaponry.items.abilities.detonateground;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.SoulsWeaponry;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.spear.CometSpear;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.WeaponRegistry;
import net.soulsweaponry.registry.DamageSourceRegistry;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

public interface IDetonateGround {

    default void detonateGroundEffect(LivingEntity user, int amplifier, float fallDistance, Level world, ItemStack stack) {
        float expansion = this.getDetonationAttributes().baseExpansion() + this.getDetonationAttributes().expansionMod() * Math.min(this.getDetonationAttributes().maxExpansion(), fallDistance / 10);
        float power = Math.min(this.getDetonationAttributes().maxDamage(), amplifier + fallDistance * this.getDetonationAttributes().fallDistanceDamageMod()); // fallDistance was prev. divided by 5
        AABB box = user.getBoundingBox().inflate(expansion);
        List<Entity> entities = world.getEntities(user, box);
        for (Entity targets : entities) {
            if (targets instanceof LivingEntity livingEntity) {
                if (!livingEntity.isAlive() || livingEntity.isAlliedTo(user)) {
                    continue;
                }
                float bonus = world instanceof ServerLevel serverWorld ? EnchantmentHelper.modifyDamage(serverWorld, stack, livingEntity, user.damageSources().mobAttack(user), 0) : 0;
                boolean canDamageTarget = livingEntity.hurt(DamageSourceRegistry.create(world, DamageSourceRegistry.OBLITERATED, user), power + bonus);
                if (canDamageTarget || ConfigConstructor.calculated_fall_hits_immune_entities) {
                    livingEntity.push(0, Math.min(fallDistance * this.getDetonationAttributes().launchMod(), this.getDetonationAttributes().maxLaunchPower()), 0);
                    float healMod = this.getDetonationAttributes().healMod();
                    if (healMod > 0) user.heal(power * healMod); // power was prev. divided by 10
                    this.getDetonationAttributes().onEntityDamage().accept(livingEntity, user, fallDistance);
                }
            }
        }
        this.getDetonationAttributes().onTrigger().accept(user, fallDistance, stack);
        world.playSound(null, user.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f, 1f);
        float pDistance = fallDistance >= 25 ? fallDistance/25 : 1;
        if (!world.isClientSide()) {
            ParticleHandler.particleOutburstMap(world, Mth.floor(200 * pDistance), user.getX(), user.getY(), user.getZ(), ParticleEvents.BASE_GRAND_SKYFALL_MAP, pDistance);
            for (ParticleOptions particle : this.getDetonationAttributes().particles().keySet()) {
                ParticleHandler.particleOutburst(world, Mth.floor(200 * pDistance), user.getX(), user.getY(), user.getZ(), particle, this.getDetonationAttributes().particles().get(particle), pDistance);
            }
        }
    }

    /**
     * Called in the fall damage mixin methods. {@link net.soulsweaponry.mixin.LivingEntityMixin#interceptFallDamage(float, float, DamageSource, CallbackInfoReturnable)}
     * and {@link net.soulsweaponry.mixin.PlayerEntityMixin#interceptFallDamage(float, float, DamageSource, CallbackInfoReturnable)}.
     * <p>Callback info/cancellation of the fall damage is handled in respective methods in the mixins.</p>
     * @param entity wielder of the weapon
     * @param fallDistance distance the user fell
     * @param source damage source (most likely fall damage)
     * @return whether the event was successful, i.e. had the effect, damage was from falling and the ground was detonated
     */
    static boolean triggerCalculateFall(LivingEntity entity, float fallDistance, DamageSource source) {
        if (source.is(DamageTypes.FALL) && entity.hasEffect(EffectRegistry.CALCULATED_FALL)) {
            MobEffectInstance effect = entity.getEffect(EffectRegistry.CALCULATED_FALL);
            DetonateGroundAbility ability = CometSpear.METEOR_STRIKE;
            ItemStack stack = WeaponRegistry.COMET_SPEAR.getDefaultInstance();
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack itemStack = entity.getItemInHand(hand);
                Optional<DetonateGroundAbility> op = IHasAbilities.getAbility(itemStack, DetonateGroundAbility.class);
                if (op.isPresent()) {
                    ability = op.get();
                    stack = itemStack;
                    break;
                }
            }
            ability.detonateGroundEffect(entity, effect.getAmplifier(), fallDistance, entity.level(), stack);
            entity.removeEffect(EffectRegistry.CALCULATED_FALL);
            //Removes, then re-adds for half a second so that "dream_on" advancement may trigger
            entity.addEffect(new MobEffectInstance(EffectRegistry.CALCULATED_FALL, 10, 0));
            return true;
        }
        return false;
    }

    /**
     * Returns the detonation attributes, in other words all parameters for the detonation
     * when the player lands on ground with {@link EffectRegistry#CALCULATED_FALL} effect.
     * <p>
     * Override this to return the proper parameters.
     */
    @NotNull
    default DetonateGroundAttributes getDetonationAttributes() {
        SoulsWeaponry.LOGGER.error("Missing override of getDetonationAttributes() in IDetonateGround! Defaulting to Comet Spears' explosion.");
        return CometSpear.METEOR_STRIKE_ATTRIBUTES;
    }
}
