package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entitydata.PostureData;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.registry.EnchantRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.ArrayList;
import java.util.List;

public record UltraHeavy(int postureLossPostHit, int hasteDuration, int hasteAmp) implements IAbility {

    @Override
    public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        PostureData.addPostureLoss(target, this.postureLossPostHit);
        if (ConfigConstructor.ultra_heavy_haste_when_strength && attacker.hasEffect(MobEffects.DAMAGE_BOOST)) {
            attacker.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, this.hasteDuration, this.hasteAmp));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>();
        int postureLoss = Mth.floor(ConfigConstructor.stagger_enchant_posture_loss_on_player_modifier * ConfigConstructor.stagger_enchant_posture_loss_applied_per_level);
        postureLoss = Mth.floor(postureLoss * ConfigConstructor.ultra_heavy_posture_loss_modifier_when_stagger_enchant);
        postureLoss *= WeaponUtil.getLevel(stack, EnchantRegistry.STAGGER);
        postureLoss += this.postureLossPostHit;
        tooltip.add(Component.translatable("tooltip.soulsweapons.heavy_weapon").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.soulsweapons.heavy_weapon.description.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulsweapons.heavy_weapon.description.2", postureLoss).withStyle(ChatFormatting.GRAY));
        if (ConfigConstructor.ultra_heavy_disables_shields) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.heavy_weapon.description.3").withStyle(ChatFormatting.GRAY));
        }
        return tooltip;
    }
}
