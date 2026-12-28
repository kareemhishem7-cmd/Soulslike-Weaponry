package net.soulsweaponry.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.util.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.HasAbilitiesHooks;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Covers ability implementation for all items.
 * <p>
 * Some items override methods from Item class, like SwordItem with postHit method, therefore
 * some additional mixins are made to ensure abilities are still called. RangedWeaponItem
 * for example also overrides onStoppedUsing and use methods, so abilities aren't called there.
 * <p>
 * This is the case for items like
 * <li> {@link net.minecraft.world.item.DiggerItem} </li>
 * <li> {@link net.minecraft.world.item.MaceItem} </li>
 * <li> {@link net.minecraft.world.item.TridentItem} </li>
 * <li> {@link net.minecraft.world.item.ProjectileWeaponItem} </li>
 * <li> {@link net.minecraft.world.item.BowItem} </li>
 * <li> {@link net.minecraft.world.item.CrossbowItem} </li>
 * <li> and more... so keep that in mind! </li>
 * <p>
 * So far, only these mixins are made to address this problem, since some items with abilities extending
 * those classes are being used. There are no items nor abilities extending MaceItem so no mixin is made
 * for that yet.
 * <li> {@link MiningToolItemMixin} (postHit) </li>
 * <li> {@link SwordItemMixin} (postHit) </li>
 */
@Mixin(Item.class)
public class ItemMixin implements IHasAbilities {

    @Unique
    protected final List<IAbility> abilities = new ArrayList<>();

    @Override
    public List<IAbility> getAbilities() {
        return this.abilities;
    }

    @Inject(method = "appendTooltip", at = @At("HEAD"))
    public void interceptAppendTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag type, CallbackInfo info) {
        this.appendTooltipAbilities(stack, tooltip);
    }

    @Inject(method = "postHit", at = @At("RETURN"), cancellable = true)
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker, CallbackInfoReturnable<Boolean> info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        boolean vanilla = info.getReturnValue();
        boolean abilities = HasAbilitiesHooks.postHit(this, stack, target, attacker);
        info.setReturnValue(vanilla || abilities);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    public void use(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        InteractionResultHolder<ItemStack> result = HasAbilitiesHooks.use(this, world, user, hand);
        if (!result.getResult().equals(InteractionResult.PASS)) {
            info.setReturnValue(result);
        }
    }

    @Inject(method = "onStoppedUsing", at = @At("HEAD"))
    public void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks, CallbackInfo info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        HasAbilitiesHooks.onStoppedUsing(this, stack, world, user, remainingUseTicks);
    }

    @Inject(method = "getBonusAttackDamage", at = @At("RETURN"), cancellable = true)
    private void getBonusAttackDamage(Entity target, float baseAttackDamage, DamageSource damageSource, CallbackInfoReturnable<Float> info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        float vanilla = info.getReturnValue();
        float bonus = HasAbilitiesHooks.getBonusAttackDamage(this, target, baseAttackDamage, damageSource);
        info.setReturnValue(vanilla + bonus);
    }

    @Inject(method = "getUseAction", at = @At("HEAD"), cancellable = true)
    public void getUseAction(ItemStack stack, CallbackInfoReturnable<ItemUseAnimation> info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        ItemUseAnimation abilityAction = HasAbilitiesHooks.getUseAction(this, stack);
        if (abilityAction != ItemUseAnimation.NONE) {
            info.setReturnValue(abilityAction);
        }
    }

    @Inject(method = "getMaxUseTime", at = @At("HEAD"), cancellable = true)
    public void getMaxUseTime(ItemStack stack, LivingEntity user, CallbackInfoReturnable<Integer> info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        int ability = HasAbilitiesHooks.getMaxUseTime(this, stack, user);
        if (ability != 0) {
            info.setReturnValue(ability);
        }
    }

    @Inject(method = "useOnEntity", at = @At("HEAD"), cancellable = true)
    public void useOnEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        InteractionResult result = HasAbilitiesHooks.useOnEntity(this, stack, user, entity, hand);
        if (result != InteractionResult.PASS) {
            info.setReturnValue(result);
        }
    }

    @Inject(method = "inventoryTick", at = @At("HEAD"))
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected, CallbackInfo info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        HasAbilitiesHooks.inventoryTick(this, stack, world, entity, slot, selected);
    }

    @Inject(method = "finishUsing", at = @At("HEAD"))
    public void finishUsing(ItemStack stack, Level world, LivingEntity user, CallbackInfoReturnable<ItemStack> info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        HasAbilitiesHooks.finishUsing(this, stack, world, user);
    }

    @Inject(method = "usageTick", at = @At("HEAD"))
    public void usageTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks, CallbackInfo info) {
        if (this.getAbilities().isEmpty()) {
            return;
        }
        HasAbilitiesHooks.usageTick(this, world, user, stack, remainingUseTicks);
    }

    // Meant for custom items so just ignore
    @Override
    public boolean isDisabled(ItemStack stack) {
        return false;
    }
}
