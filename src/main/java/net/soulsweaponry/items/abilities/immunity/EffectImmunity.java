package net.soulsweaponry.items.abilities.immunity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.items.abilities.IAbility;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.*;

/**
 * Grants immunity to the effects while also triggering the consumer.
 * An example usage is granting immunity to Decay and granting the user Regeneration afterward.
 */
public class EffectImmunity implements IAbility {

    private final List<MobEffectCategory> categoriesImmuneTo;
    private final Set<Holder<MobEffect>> statusEffectsImmuneTo;
    private final TriConsumer<LivingEntity, MobEffectInstance, ItemStack> onEffectDeclined;
    private boolean hasPositiveEffects = true;

    public EffectImmunity(List<MobEffectCategory> categoriesImmuneTo, Set<Holder<MobEffect>> statusEffectsImmuneTo, TriConsumer<LivingEntity, MobEffectInstance, ItemStack> onEffectDeclined) {
        this.categoriesImmuneTo = categoriesImmuneTo;
        this.statusEffectsImmuneTo = statusEffectsImmuneTo;
        this.onEffectDeclined = onEffectDeclined;
    }

    public EffectImmunity(Set<Holder<MobEffect>> statusEffectsImmuneTo, TriConsumer<LivingEntity, MobEffectInstance, ItemStack> onEffectDeclined) {
        this(List.of(), statusEffectsImmuneTo, onEffectDeclined);
    }

    public EffectImmunity(Set<Holder<MobEffect>> statusEffectsImmuneTo) {
        this(List.of(), statusEffectsImmuneTo, (entity, effect, stack) -> {});
        this.hasPositiveEffects = false;
    }

    public EffectImmunity(List<MobEffectCategory> categoriesImmuneTo) {
        this(categoriesImmuneTo, Set.of(), (entity, effect, stack) -> {});
        this.hasPositiveEffects = false;
    }

    @Override
    public Set<Holder<MobEffect>> getStatusEffectsImmuneTo() {
        if (this.categoriesImmuneTo.isEmpty()) {
            return this.statusEffectsImmuneTo;
        }
        // Immunity to all effects with the categories inside categoriesImmuneTo
        Set<Holder<MobEffect>> out = new LinkedHashSet<>(this.statusEffectsImmuneTo);
        BuiltInRegistries.MOB_EFFECT.holders()
                .filter(entry -> this.categoriesImmuneTo.contains(entry.value().getCategory()))
                .forEach(out::add);
        return out;
    }

    @Override
    public void onMainHandEquip(Player player, ItemStack stack) {
        // onEquipStack already handles removing effects and then calling onStatusEffectDeclined
        this.onEquipStack(player, EquipmentSlot.MAINHAND, stack, stack);
    }

    @Override
    public void onStatusEffectDeclined(LivingEntity entity, MobEffectInstance declinedEffectInstance, ItemStack stack) {
        this.onEffectDeclined.accept(entity, declinedEffectInstance, stack);
    }

    @Override
    public void onEquipStack(LivingEntity entity, EquipmentSlot slot, ItemStack oldStack, ItemStack newStack) {
        // Catch the effect with the highest amp so it can be passed to onStatusEffectDeclined
        List<MobEffectInstance> effects = new ArrayList<>();
        for (MobEffectInstance effectInstance : entity.getActiveEffects()) {
            if (this.getStatusEffectsImmuneTo().contains(effectInstance.getEffect())) {
                effects.add(effectInstance);
            }
        }
        MobEffectInstance highest = effects.stream()
                .max(Comparator.comparingInt(MobEffectInstance::getAmplifier))
                .orElse(null);
        effects.forEach(effectInstance -> entity.removeEffect(effectInstance.getEffect()));
        if (highest != null) {
            this.onStatusEffectDeclined(entity, highest, newStack);
        }
    }

    public void setHasPositiveEffects(boolean hasPositiveEffects) {
        this.hasPositiveEffects = hasPositiveEffects;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable("tooltip.soulsweapons.cleansing_artifact").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable("tooltip.soulsweapons.cleansing_artifact.1", this.getLocalizedEffectNames(this.statusEffectsImmuneTo)).withStyle(ChatFormatting.GRAY));
        if (this.hasPositiveEffects) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.cleansing_artifact.2").withStyle(ChatFormatting.GRAY));
        }
        return tooltip;
    }
}
