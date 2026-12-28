package net.soulsweaponry.mixin;

import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.ParryData;
import net.soulsweaponry.entitydata.UmbralTrespassData;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.abilities.detonateground.IDetonateGround;
import net.soulsweaponry.items.abilities.posthit.UltraHeavy;
import net.soulsweaponry.registry.*;
import net.soulsweaponry.util.WeaponUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(Player.class)
public class PlayerEntityMixin {

    @Inject(method = "handleFallDamage", at = @At("HEAD"), cancellable = true)
    public void interceptFallDamage(float fallDistance, float damageMultiplier, DamageSource source, CallbackInfoReturnable<Boolean> info) {
        if (IDetonateGround.triggerCalculateFall(((Player)(Object)this), fallDistance, source)) {
            info.setReturnValue(false);
            info.cancel();
        }
    }

    @Inject(method = "tickRiding", at = @At("HEAD"))
    public void interceptTickRiding(CallbackInfo info) {
        Player player = ((Player) (Object)this);
        if (!player.level().isClientSide() && UmbralTrespassData.shouldDamageRiding(player)) {
            int cooldown = UmbralTrespassData.getAbilityCooldown(player);
            player.addEffect(new MobEffectInstance(EffectRegistry.COOLDOWN, cooldown, 0));
            if (!player.hasEffect(EffectRegistry.GHOSTLY)) {
                player.stopRiding();
            }
        }
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    public void attack(Entity target, CallbackInfo info) {
        // Can't attack during Umbral Trespass ability
        Player player = ((Player) (Object)this);
        if (!player.level().isClientSide() && player.hasEffect(EffectRegistry.GHOSTLY)) {
            info.cancel();
        }
    }


    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    public void interceptDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        Player player = ((Player) (Object)this);
        if (player.hasEffect(EffectRegistry.GHOSTLY)) {
            info.setReturnValue(false);
        }
        int parryTicks = ParryData.getParryTicks(player);
        int parryFrames = ParryData.getParryFrames(player);
        if (parryTicks >= 1 && parryTicks <= parryFrames && !source.is(DamageTypeTags.BYPASSES_SHIELD)) {
            player.level().broadcastEntityEvent(player, EntityEvent.ATTACK_BLOCKED);
            if (source.is(DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof Projectile) {
                info.setReturnValue(false);
                return;
            }
            if (source.getEntity() instanceof LivingEntity attacker) {
                if (!attacker.hasEffect(EffectRegistry.POSTURE_BREAK)) {
                    attacker.level().playSound(null, attacker.blockPosition(), SoundRegistry.POSTURE_BREAK_EVENT, SoundSource.PLAYERS, .5f, 1f);
                }
                attacker.addEffect(new MobEffectInstance(EffectRegistry.POSTURE_BREAK, 60, 0));
                attacker.knockback(0.4f,  player.getX() - attacker.getX(), player.getZ() - attacker.getZ());
                info.setReturnValue(false);
            }
        }
    }

    @Inject(method = "attack", at = @At("HEAD"))
    public void interceptAttack(Entity target, CallbackInfo info) {
        Player player = ((Player) (Object)this);
        if (target instanceof LivingEntity && player.hasEffect(EffectRegistry.BLOODTHIRSTY) && (player.getMainHandItem().has(DataComponents.WEAPON) || player.getMainHandItem().has(DataComponents.TOOL))) {
            float attackCooldown = player.getAttackStrengthScale(0.5f);
            float heal = (2f + player.getEffect(EffectRegistry.BLOODTHIRSTY).getAmplifier()) * attackCooldown;
            player.heal(heal);
        }
    }

    // Disable off-hand if ultra heavy weapons is held and config line is enabled
    @Inject(method = "getEquippedStack", at = @At("HEAD"), cancellable = true)
    public void interceptGetEquippedStackHead(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> info) {
        if (WeaponUtil.isFightModLoaded()) {
            return;
        }
        Player player = ((Player) (Object)this);

        ItemStack stack = player.getInventory().getSelected();
        boolean mainHeavy = IHasAbilities.getAbility(stack, UltraHeavy.class).isPresent();

        ItemStack offStack = player.getInventory().offhand.get(0);
        boolean offHeavy = IHasAbilities.getAbility(offStack, UltraHeavy.class).isPresent();
        if (ConfigConstructor.ultra_heavy_disable_offhand_when_held) {
            // If this statement passed if offhand also was heavy, then the item would disappear when put in offhand.
            // Therefore, only disable offhand completely if main hand is heavy, while give mining fatigue if heavy
            // is in offhand and not main hand.
            if (slot == EquipmentSlot.OFFHAND && mainHeavy) {
                info.setReturnValue(ItemStack.EMPTY);
                info.cancel();
            }
            if (offHeavy && !stack.isEmpty() && !mainHeavy) {
                player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 10, 3));
            }
        }
    }
}