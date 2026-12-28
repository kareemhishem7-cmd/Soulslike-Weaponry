package net.soulsweaponry.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.EchoDamageData;
import net.soulsweaponry.entitydata.FrostData;
import net.soulsweaponry.entitydata.IEntityDataSaver;
import net.soulsweaponry.entitydata.UmbralTrespassData;
import net.soulsweaponry.events.LivingEntityTickCallback;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.detonateground.IDetonateGround;
import net.soulsweaponry.items.abilities.posthit.UltraHeavy;
import net.soulsweaponry.items.abilities.userdamaged.ElectricCherry;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.ModifyDamageUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    // Recursion depth tracker per thread to prevent abilities from infinitely calling onUserDamaged
    @Unique
    private static final ThreadLocal<Integer> soulsweapons$abilityDamageDepth = ThreadLocal.withInitial(() -> 0);

    @Unique
    private DamageSource capturedDamageSource;

    @Inject(method = "modifyAppliedDamage", at = @At("HEAD"))
    private void captureDamageSource(DamageSource source, float amount, CallbackInfoReturnable<Float> info) {
        this.capturedDamageSource = source;
    }

    /*
     * NB! Only called if the damage is bigger than 0 (decimals count)
     */
    @ModifyReturnValue(method = "modifyAppliedDamage", at = @At("TAIL"))
    private float modifyDamageReturnValue(float originalAmount) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (capturedDamageSource != null) {
            return ModifyDamageUtil.modifyDamageTakenTail(entity, originalAmount, capturedDamageSource);
        }
        return originalAmount;
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    public void interceptDamageHead(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        if (source.is(DamageTypeTags.IS_LIGHTNING) && entity.hasEffect(EffectRegistry.STORMVEIL)) {
            entity.heal(ConfigConstructor.tonitrus_stormveil_effect_lightning_damage_heal + entity.getEffect(EffectRegistry.STORMVEIL).getAmplifier());
            info.setReturnValue(false);
            info.cancel();
        }
        if (source.is(DamageTypeTags.IS_FIRE)) {
            FrostData.setFrost((IEntityDataSaver) entity, 0, false);
            FrostData.setFrostSource(entity, FrostData.NIL_UUID);
            if (entity.hasEffect(EffectRegistry.FREEZING)) {
                entity.removeEffect(EffectRegistry.FREEZING);
            }
        }
        boolean anyFalse = false;
        // Do not re-enter ability-trigger code while already inside it
        if (soulsweapons$abilityDamageDepth.get() > 0) {
            return;
        }
        soulsweapons$abilityDamageDepth.set(soulsweapons$abilityDamageDepth.get() + 1);
        try {
            for (ItemStack armorStack : entity.getArmorSlots()) {
                if (armorStack.getItem() instanceof IHasAbilities hasUser && !hasUser.isDisabled(armorStack)) {
                    for (IAbility a : hasUser.getAbilities()) {
                        if (!a.onUserDamaged(source, amount, armorStack, entity)) {
                            anyFalse = true;
                        }
                    }
                }
            }
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack userStack = entity.getItemInHand(hand);
                if (userStack.getItem() instanceof IHasAbilities hasUser && !hasUser.isDisabled(userStack)) {
                    for (IAbility a : hasUser.getAbilities()) {
                        if (!a.onUserDamaged(source, amount, userStack, entity)) {
                            anyFalse = true;
                        }
                    }
                }
                if (source.getEntity() instanceof LivingEntity attacker) {
                    ItemStack attackerStack = attacker.getItemInHand(hand);
                    if (attackerStack.getItem() instanceof IHasAbilities hasAtk && !hasAtk.isDisabled(attackerStack)) {
                        for (IAbility a : hasAtk.getAbilities()) {
                            if (!a.onTargetDamaged(source, amount, attackerStack, entity)) {
                                anyFalse = true;
                            }
                        }
                    }
                }
            }
        } finally {
            int depth = soulsweapons$abilityDamageDepth.get() - 1;
            if (depth <= 0) {
                soulsweapons$abilityDamageDepth.remove();
            } else {
                soulsweapons$abilityDamageDepth.set(depth);
            }
        }

        // Do lightning-thorns when having Stormveil effect
        if (entity.hasEffect(EffectRegistry.STORMVEIL) && source.getEntity() instanceof LivingEntity attacker) {
            ElectricCherry.EFFECT_INSTANCE.trigger(entity, attacker, entity.getEffect(EffectRegistry.STORMVEIL).getAmplifier());
        }
        if (anyFalse) {
            info.setReturnValue(false);
            info.cancel();
        }
    }

    @Inject(method = "damage", at = @At("TAIL"))
    public void interceptDamageTail(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        // Remove stacks of Blade Dance when taking damage
        if (info.getReturnValue() && entity.hasEffect(EffectRegistry.BLADE_DANCE)) {
            int amp = entity.getEffect(EffectRegistry.BLADE_DANCE).getAmplifier();
            int duration = entity.getEffect(EffectRegistry.BLADE_DANCE).getDuration();
            entity.removeEffect(EffectRegistry.BLADE_DANCE);
            amp--;
            if (amp >= 0) {
                entity.addEffect(new MobEffectInstance(EffectRegistry.BLADE_DANCE, duration, amp));
            }
        }
        // Store damage taken if the entity has Echo effect
        if (entity.hasEffect(EffectRegistry.ECHO)) {
            EchoDamageData.addEchoDamage(entity, amount);
        }
    }

    @Inject(method = "onDeath", at = @At("HEAD"))
    public void interceptOnDeath(DamageSource damageSource, CallbackInfo info) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        if (damageSource.getEntity() instanceof LivingEntity attacker) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack userStack = entity.getItemInHand(hand);
                ItemStack attackerStack = attacker.getItemInHand(hand);
                if (userStack.getItem() instanceof IHasAbilities has && !has.isDisabled(userStack)) {
                    has.getAbilities().forEach(a -> a.onUserDeath(damageSource, userStack, entity, attacker));
                }
                if (attackerStack.getItem() instanceof IHasAbilities has && !has.isDisabled(attackerStack)) {
                    has.getAbilities().forEach(a -> a.onTargetDeath(damageSource, attackerStack, entity, attacker));
                }
            }
        }
    }

    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    public void interceptHeal(float amount, CallbackInfo info) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        if (entity.hasEffect(EffectRegistry.DISABLE_HEAL)) {
            info.cancel();
        }
    }

    @Inject(method = "handleFallDamage", at = @At("HEAD"), cancellable = true)
    public void interceptFallDamage(float fallDistance, float damageMultiplier, DamageSource source, CallbackInfoReturnable<Boolean> info) {
        //Another interceptFallDamage is made for players in PlayerEntityMixin since it won't trigger if they are in creative
        //from this, but in survival it would trigger twice. This check is therefore needed to prevent the double call.
        LivingEntity entity = ((LivingEntity)(Object)this);
        if (!(entity instanceof Player) && IDetonateGround.triggerCalculateFall(entity, fallDistance, source)) {
            info.setReturnValue(false);
            info.cancel();
        }
    }

    @Inject(method = "onDismounted", at = @At("HEAD"))
    public void interceptDismount(Entity entity, CallbackInfo info) {
        LivingEntity thisEntity = ((LivingEntity)(Object)this);
        if (!thisEntity.level().isClientSide() && entity instanceof LivingEntity target && thisEntity instanceof Player player) {
            if (UmbralTrespassData.shouldDamageRiding(player)) {
                float damage = UmbralTrespassData.getAbilityDamage(player);
                float healMod = UmbralTrespassData.getHealModifier(player);
                double maxDamageBonus = UmbralTrespassData.getMaxHealthDamageBonus(player);
                if (healMod > 0) {
                    damage += (float) (target.getMaxHealth() * maxDamageBonus);
                    float healing = damage * healMod;
                    player.heal(healing);
                }
                player.removeEffect(MobEffects.INVISIBILITY);
                player.removeEffect(EffectRegistry.GHOSTLY);
                target.hurt(player.level().damageSources().mobAttack(player), damage);
                UmbralTrespassData.setShouldDamageRiding(player, false);
                if (!player.level().isClientSide() && player.blockPosition() != null) {
                    player.level().playSound(null, player.blockPosition(), SoundRegistry.SLICE_TARGET_EVENT, SoundSource.PLAYERS, 0.8f, 1f);
                    ParticleHandler.particleOutburstMap(player.level(), 150, player.getX(), player.getEyeY(), player.getZ(), ParticleEvents.SOUL_FLAME_SMALL_OUTBURST_MAP, 1f);
                }
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"), cancellable = true)
    private void interceptTick(CallbackInfo info) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        InteractionResult result = LivingEntityTickCallback.EVENT.invoker().tick(entity);
        if (result == InteractionResult.FAIL) {
            info.cancel();
        }
    }

    // Disable shields with ultra heavy if config line is enabled
    @Inject(method = "disablesShield", at = @At("HEAD"), cancellable = true)
    private void interceptDisablesShield(CallbackInfoReturnable<Boolean> info) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        if (ConfigConstructor.ultra_heavy_disables_shields && IHasAbilities.getAbility(entity.getMainHandItem(), UltraHeavy.class).isPresent()) {
            info.setReturnValue(true);
            info.cancel();
        }
    }

    @Inject(method = "canHaveStatusEffect", at = @At("HEAD"), cancellable = true)
    private void canHaveStatusEffect(MobEffectInstance effect, CallbackInfoReturnable<Boolean> info) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        for (ItemStack stack : entity.getArmorSlots()) {
            this.declineEffect(stack, entity, effect, info);
        }
        for (InteractionHand hand : InteractionHand.values()) {
            this.declineEffect(entity.getItemInHand(hand), entity, effect, info);
        }
    }

    @Unique
    private void declineEffect(ItemStack stack, LivingEntity entity, MobEffectInstance effect, CallbackInfoReturnable<Boolean> info) {
        if (stack.getItem() instanceof IHasAbilities hasAbilities && !hasAbilities.isDisabled(stack)) {
            boolean apply = true;
            for (IAbility ability : hasAbilities.getAbilities()) {
                if (ability.getStatusEffectsImmuneTo().contains(effect.getEffect())) {
                    apply = false;
                    ability.onStatusEffectDeclined(entity, effect, stack);
                }
            }
            if (!apply) {
                info.setReturnValue(false);
                info.cancel();
            }
        }
    }

    @Inject(method = "onEquipStack", at = @At("HEAD"))
    private void onEquipStack(EquipmentSlot slot, ItemStack oldStack, ItemStack newStack, CallbackInfo info) {
        LivingEntity entity = ((LivingEntity)(Object)this);
        if (newStack.getItem() instanceof IHasAbilities abilities && !abilities.isDisabled(newStack)) {
            abilities.getAbilities().forEach(a -> a.onEquipStack(entity, slot, oldStack, newStack));
        }
    }
}
