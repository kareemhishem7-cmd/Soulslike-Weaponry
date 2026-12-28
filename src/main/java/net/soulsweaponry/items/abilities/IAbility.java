package net.soulsweaponry.items.abilities;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.soulsweaponry.client.registry.KeyBindRegistry;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.items.abilities.predicate.EssenceNeeded;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public interface IAbility extends ICooldownItem {

    /**
     * Called when the player readies his main hand (scrolling to/selecting the slot the item is in)
     */
    default void onMainHandEquip(Player player, ItemStack stack) {}

    /**
     * Called when equipping/inserting the item in a slot, such as putting it in the armor slot or switching from
     * offhand to main-hand. This is NOT called when scrolling to/selecting the item and readying it
     * in the main-hand, {@link #onMainHandEquip(Player, ItemStack)} is called instead.
     * @param entity owner of the items
     * @param slot equipment slot inserted in
     * @param oldStack old stack that was in the slot
     * @param newStack the new item inserted in the slot (which calls this method)
     */
    default void onEquipStack(LivingEntity entity, EquipmentSlot slot, ItemStack oldStack, ItemStack newStack) {}

    default void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {}

    default float getBonusAttackDamage(Entity target, float baseAttackDamage, DamageSource damageSource) { return 0f; }

    /**
     * Called when {@link #isChargeToUse()} returns {@code true}.
     * Will not be called if the user is sneaking or if the item is in offhand,
     * if so {@link #sneakingOnStoppedUsing(ItemStack, Level, LivingEntity, int)}
     * or {@link #offhandOnStoppedUsing(ItemStack, Level, LivingEntity, int)}
     * will be called instead.
     * @param stack itemstack used
     * @param world world
     * @param user user wielding the stack
     * @param ticksUsed ticks used, this automatically calls {@link WeaponUtil#getChargeTime(ItemStack, LivingEntity, int)}
     *                          to get accurate ticks based on mods installed (epic fight mod messes things up for example), so no need
     *                          to call it again
     */
    default void onStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {}

    /**
     * Called when {@link #isChargeToUse()} returns {@code true} and the user is sneaking.
     * Remember to override {@link #isSneakAbility()} to return {@code true} when overriding this.
     * @param stack itemstack used
     * @param world world
     * @param user user wielding the stack
     * @param ticksUsed ticks used, this automatically calls {@link WeaponUtil#getChargeTime(ItemStack, LivingEntity, int)}
     *                          to get accurate ticks based on mods installed (epic fight mod messes things up for example), so no need
     *                          to call it again
     */
    default void sneakingOnStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {}

    /**
     * Called when {@link #isChargeToUse()} returns {@code true} and only if the item is in offhand.
     * Remember to override {@link #isOffhandAbility()} to return {@code true} when overriding this.
     * @deprecated This should be avoided since many weapons can't be equipped in offhand with Better Combat installed.
     * Try turning it into a keybind or sneaking ability instead.
     * @param stack itemstack used
     * @param world world
     * @param user user wielding the stack
     * @param ticksUsed ticks used, this automatically calls {@link WeaponUtil#getChargeTime(ItemStack, LivingEntity, int)}
     *                          to get accurate ticks based on mods installed (epic fight mod messes things up for example), so no need
     *                          to call it again
     */
    @Deprecated
    default void offhandOnStoppedUsing(ItemStack stack, Level world, LivingEntity user, int ticksUsed) {}

    /**
     * Called when {@link #isChargeToUse()} returns {@code false}.
     * Will not be called if the user is sneaking, if so {@link #sneakingUse(Level, Player, InteractionHand, ItemStack)}
     * will be called instead.
     * @param world world
     * @param user user
     * @param hand hand used
     * @param stack stack in the hand used
     * @return the typed action result
     */
    default InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) { return InteractionResultHolder.pass(user.getItemInHand(hand)); }

    /**
     * Called when {@link #isChargeToUse()} returns {@code false} and the user is sneaking.
     * Remember to override {@link #isSneakAbility()} to return {@code true} when overriding this.
     * @param world world
     * @param user user
     * @param hand hand used
     * @param stack stack in the hand used
     * @return the typed action result
     */
    default InteractionResultHolder<ItemStack> sneakingUse(Level world, Player user, InteractionHand hand, ItemStack stack) { return InteractionResultHolder.pass(user.getItemInHand(hand)); }

    /**
     * Called when {@link #isChargeToUse()} returns {@code false} and the item is in offhand.
     * Remember to override {@link #isOffhandAbility()} to return {@code true} when overriding this.
     * @deprecated This should be avoided since many weapons can't be equipped in offhand with Better Combat installed.
     * Try turning it into a keybind or sneaking ability instead.
     * @param world world
     * @param user user
     * @param hand hand used
     * @param stack stack in the hand used
     * @return the typed action result
     */
    @Deprecated
    default InteractionResultHolder<ItemStack> offhandUse(Level world, Player user, InteractionHand hand, ItemStack stack) { return InteractionResultHolder.pass(user.getItemInHand(hand)); }

    /**
     * NOTE: This must return true if the ability needs to be charged (hold down right click) for a certain time to be
     * used, for example shooting moonlight beams with Moonlight Greatsword.
     * <p>
     * If this returns false, then the {@link #use(Level, Player, InteractionHand, ItemStack)} method will be called for all abilities.
     * <p>
     * If this returns true, then the {@link #onStoppedUsing(ItemStack, Level, LivingEntity, int)} method will be called after releasing the charge on the item
     * and the {@link #use(Level, Player, InteractionHand, ItemStack)} call is skipped for all other abilities as well.
     * <p>
     * In other words, either only {@code use()} is called or only {@code onStoppedUsing()} is called for all abilities depending on the return of this.
     */
    default boolean isChargeToUse() { return false; }

    /**
     * If true, all "sneaking" methods will be called instead of the regular ones, such as {@link #use(Level, Player, InteractionHand, ItemStack)}
     * and {@link #onStoppedUsing(ItemStack, Level, LivingEntity, int)}.
     * <p>
     * This way, if no ability returns true, regular use methods are called, meaning those are the
     * only abilities that exist on the item and should still trigger, preventing nothing from happening at all.
     */
    default boolean isSneakAbility() { return false; }

    /**
     * If true, calls for both {@link #use(Level, Player, InteractionHand, ItemStack)} and {@link #onStoppedUsing(ItemStack, Level, LivingEntity, int)}
     * will be prevented.
     * <p>
     * This way, if no ability returns true, regular use methods are called, meaning those are the
     * only abilities that exist on the item and should still trigger, preventing nothing from happening at all.
     */
    default boolean isOffhandAbility() { return false; }

    /**
     * @return true if this ability should react to the keybind.
     * Used so the dispatcher can tell which abilities are keybind-based,
     * and which sneaking abilities are unrelated (like sneaking charge/use).
     */
    default boolean isKeybindAbility() {
        return false;
    }

    /**
     * Called when the user is damaged when this item is equipped.
     * @return whether the target should take damage in the end or not
     */
    default boolean onUserDamaged(DamageSource source, float amount, ItemStack stack, LivingEntity user) {
        return true;
    }

    /**
     * Called whenever the user dies, this means the user is already dead and
     * cannot be revived, use {@link #onUserDamaged(DamageSource, float, ItemStack, LivingEntity)}
     * if you want to revive the user.
     */
    default void onUserDeath(DamageSource damageSource, ItemStack stack, LivingEntity user, LivingEntity attacker) {}

    /**
     * Called every tick the item is in the users inventory.
     */
    default void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {}

    /**
     * Server side effects when pressing the {@link KeyBindRegistry#keybindAbility}.
     * Will not be called if {@link #isSneakAbility()} returns {@code true}.
     * @param world server world
     * @param stack item stack
     * @param player (server) player
     * @param hand hand, might be null if the method was called from for example an armor slot
     */
    default void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {}

    /**
     * Server side effects when pressing the {@link KeyBindRegistry#keybindAbility} and the player is sneaking.
     * Will only be called if {@link #isSneakAbility()} returns {@code true}.
     * @param world server world
     * @param stack item stack
     * @param player (server) player
     * @param hand hand, might be null if the method was called from for example an armor slot
     */
    default void sneakingUseKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {}

    /**
     * Server side effects when pressing the {@link KeyBindRegistry#keybindAbility} and the item is in offhand.
     * Remember to override {@link #isOffhandAbility()} to return {@code true} when overriding this.
     * @deprecated This should be avoided since many weapons can't be equipped in offhand with Better Combat installed.
     * Try turning it into a keybind or sneaking ability instead.
     * @param world server world
     * @param stack item stack
     * @param player (server) player
     * @param hand hand, might be null if the method was called from for example an armor slot
     */
    @Deprecated
    default void offhandUseKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {}

    /**
     * Client side effects when pressing the {@link KeyBindRegistry#keybindAbility}.
     * Will not be called if {@link #isSneakAbility()} returns {@code true}.
     * @param world client world
     * @param stack item stack
     * @param player client player
     * @param hand hand, might be null if the method was called from for example an armor slot
     */
    default void useKeybindAbilityClient(ClientLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {}

    /**
     * Client side effects when pressing the {@link KeyBindRegistry#keybindAbility} and the player is sneaking.
     * Will only be called if {@link #isSneakAbility()} returns {@code true}.
     * @param world client world
     * @param stack item stack
     * @param player client player
     * @param hand hand, might be null if the method was called from for example an armor slot
     */
    default void sneakingUseKeybindAbilityClient(ClientLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {}

    /**
     * Client side effects when pressing the {@link KeyBindRegistry#keybindAbility} and the item is in offhand.
     * Remember to override {@link #isOffhandAbility()} to return {@code true} when overriding this.
     * @deprecated This should be avoided since many weapons can't be equipped in offhand with Better Combat installed.
     * Try turning it into a keybind or sneaking ability instead.
     * @param world client world
     * @param stack item stack
     * @param player client player
     * @param hand hand, might be null if the method was called from for example an armor slot
     */
    @Deprecated
    default void offhandUseKeybindAbilityClient(ClientLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {}

    /**
     * Called whenever an entity dies and the last damage source was the attacker,
     * this means the target is already dead and cannot be revived,
     * use {@link #onTargetDamaged(DamageSource, float, ItemStack, LivingEntity)}
     * if you want to revive the target.
     */
    default void onTargetDeath(DamageSource damageSource, ItemStack stack, LivingEntity target, LivingEntity attacker) {}

    /**
     * Called when the target is damaged by the user of the item having this ability.
     * @return whether the target should take damage in the end or not
     */
    default boolean onTargetDamaged(DamageSource source, float amount, ItemStack stack, LivingEntity target) {
        return true;
    }

    /**
     * When a target triggers the bleed buildup (taking massive bleed damage), it sends a signal
     * out 20x their bounding box size to other entities to call this method if they hold an
     * {@link IHasAbilities} item.
     * @param stack held ability item stack
     * @param target target that bled
     * @param attacker wielder of the stack
     */
    default void onTargetBleedTrigger(ItemStack stack, LivingEntity target, LivingEntity attacker) {}

    /**
     * Called when the user interacts with an entity with the item with this ability.
     */
    default InteractionResult useOnEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    /**
     * Called when the user finishes using the item.
     */
    default ItemStack finishUsing(ItemStack stack, Level world, LivingEntity user) {
        return stack;
    }

    /**
     * If true, <b>prevents</b> any usage ability call, namely the calls:
     * <li> {@link IHasAbilities#use(Level, Player, InteractionHand)}
     * <li> {@link IHasAbilities#onStoppedUsing(ItemStack, Level, LivingEntity, int)}
     * <li> {@link IHasAbilities#inventoryTick(ItemStack, Level, Entity, int, boolean)}
     * <li> {@link IHasAbilities#useKeybindAbilityClient(ClientWorld, ItemStack, PlayerEntity, Hand)}
     * <li> {@link IHasAbilities#useKeybindAbilityServer(ServerLevel, ItemStack, Player, InteractionHand)}
     * <li> {@link IHasAbilities#useOnEntity(ItemStack, Player, LivingEntity, InteractionHand)}
     * <p>
     * Can be overwritten to for example prevent use() call if {@link EssenceNeeded}
     * returns insufficient essence amount, so the ability can't be used.
     */
    default boolean preventUsePredicate(ItemStack stack, Player user) {
        return false;
    }

    /**
     * Called each tick when the player uses the item.
     * @param world world
     * @param user living entity user
     * @param stack item stack
     * @param remainingUseTicks remaining use ticks, this automatically calls {@link WeaponUtil#getChargeTime(ItemStack, LivingEntity, int)}
     *                          to get accurate ticks based on mods installed (epic fight mod messes things up for example), so no need
     *                          to call it again
     */
    default void usageTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {}

    /**
     * Called each tick when sneaking and {@link #isSneakAbility()} returns true.
     * @param world world
     * @param user living entity user
     * @param stack item stack
     * @param remainingUseTicks remaining use ticks, this automatically calls {@link WeaponUtil#getChargeTime(ItemStack, LivingEntity, int)}
     *                          to get accurate ticks based on mods installed (epic fight mod messes things up for example), so no need
     *                          to call it again
     */
    default void sneakingUsageTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {}

    /**
     * Called each tick when in offhand and {@link #isOffhandAbility()} returns true.
     * @deprecated Avoid calling this due to Better Combat not allowing certain items to be in offhand.
     * @param world world
     * @param user living entity user
     * @param stack item stack
     * @param remainingUseTicks remaining use ticks, this automatically calls {@link WeaponUtil#getChargeTime(ItemStack, LivingEntity, int)}
     *                          to get accurate ticks based on mods installed (epic fight mod messes things up for example), so no need
     *                          to call it again
     */
    @Deprecated
    default void offhandUsageTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {}

    /**
     * Called when the player presses the attack button (usually left click).
     * The hand will always be the main hand (unless an obscure mod changes this).
     * @param world client world
     * @param stack stack
     * @param player client player
     */
    default void onAttackClickClient(ClientLevel world, ItemStack stack, Player player) {}

    /**
     * Called when the player presses the attack button (usually left click).
     * The hand will always be the main hand (unless an obscure mod changes this).
     * @param world server world
     * @param stack stack
     * @param player server player
     */
    default void onAttackClickServer(ServerLevel world, ItemStack stack, Player player) {}

    /**
     * Called at the end of the {@link LivingEntity#hurt(DamageSource, float)} method.
     * Use to modify the users damage taken, either increase, decrease or nullify.
     * @return the modified {@param damageTaken} value
     */
    default float modifyUserDamageTaken(LivingEntity user, float damageTaken, DamageSource source, ItemStack stack, InteractionHand hand) {
        return damageTaken;
    }

    /**
     * Called at the end of the {@link LivingEntity#hurt(DamageSource, float)} method.
     * Use to modify the targets damage taken, either increase, decrease or nullify.
     * @return the modified {@param damageTaken} value
     */
    default float modifyTargetDamageTaken(LivingEntity target, float damageTaken, DamageSource source, ItemStack stack, LivingEntity attacker, InteractionHand hand) {
        return damageTaken;
    }

    /**
     * Override to give a custom max ues time. Returns -1 by default, meaning the item will
     * default to 72000 ticks if the item has any charge to use ability, else 0.
     * This is calculated inside {@link IHasAbilities}
     */
    default int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return -1;
    }

    /**
     * What animation to show when holding the item.
     */
    default ItemUseAnimation getUseAction() {
        return ItemUseAnimation.NONE;
    }

    /**
     * Determine the use action priority, highest wins.
     */
    default int useActionPriority() {
        return 0;
    }

    /**
     * Called in {@link net.minecraft.world.item.ProjectileWeaponItem} items. Override to make the ranged item need
     * certain items, such as Silver Bullets for the {@link net.soulsweaponry.items.gun.GunItem} abilities.
     */
    default Predicate<ItemStack> getProjectiles() {
        return null;
    }

    /**
     * Used in armor items only.
     * @param builder the builder to add attributes to, should have vanilla components before passing in
     * @param equipmentSlot equipment slot the armor item is meant for
     * @param attributeModifierSlot attribute modifier slot the item will apply to
     */
    default void addArmorAttributeModifiers(ItemAttributeModifiers.Builder builder, EquipmentSlot equipmentSlot, EquipmentSlotGroup attributeModifierSlot) {}

    /**
     * @return set of status effects the wielder cannot gain at all (trying to apply returns false and fails)
     */
    default Set<Holder<MobEffect>> getStatusEffectsImmuneTo() {
        return Set.of();
    }

    /**
     * Called when {@link LivingEntity#canBeAffected(MobEffectInstance)} returns false because the
     * effect was inside the {@link #getStatusEffectsImmuneTo()} list.
     * @param entity entity that got the effect
     * @param declinedEffectInstance the declined status effect instance
     */
    default void onStatusEffectDeclined(LivingEntity entity, MobEffectInstance declinedEffectInstance, ItemStack stack) {}

    List<Component> getTooltipAbilities(ItemStack stack);

    /**
     * Override this when you want to add additional tooltip right after the main tooltip.
     */
    default List<Component> getBonusAbilityTooltip(ItemStack stack) {
        return List.of();
    }

    /**
     * Override this when you want to add lore tooltips which are specific to the ability instead
     * of item. If item specific, override {@link IHasAbilities#getItemLore()} on the item instead.
     */
    default List<Component> getLoreTooltips(ItemStack stack) {
        return List.of();
    }

    /**
     * Notify the player that it is out of range for the ability to trigger if config value allows it.
     */
    default void notifyRange(Player player) {
        if (ConfigConstructor.inform_player_about_out_of_range) {
            player.displayClientMessage(Component.translatable("soulsweapons.weapon.out_of_range"), true);
        }
    }

    default Component getLocalizedEffectInstanceNames(List<MobEffectInstance> effects) {
        if (effects == null || effects.isEmpty()) {
            return Component.empty();
        }
        var entries = effects.stream()
                .map(MobEffectInstance::getEffect)
                .toList();
        return getLocalizedEffectNames(entries);
    }

    default Component getLocalizedEffectNames(Collection<Holder<MobEffect>> effects) {
        if (effects == null || effects.isEmpty()) {
            return Component.empty();
        }
        var effectNames = effects.stream()
                .map(eff -> Component.translatable(eff.value().getDescriptionId())
                        .withStyle(ChatFormatting.DARK_GREEN))
                .toList();
        return ComponentUtils.formatList(effectNames, Component.literal(", ").withStyle(ChatFormatting.GRAY));
    }
}
