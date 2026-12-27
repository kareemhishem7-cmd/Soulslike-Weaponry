package net.soulsweaponry.items.abilities.posthit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public class StackingEffectAttacker extends ApplyStackingEffect {

    public StackingEffectAttacker(String statusEffectId, int startAmp,
                                  int bonusAmpPostHit, float bonusAmpPostHitPerLvl,
                                  int maxAmp, float bonusMaxAmpPerLvl,
                                  int duration, int bonusDurationPerLvl
    ) {
        super(false, statusEffectId, startAmp, bonusAmpPostHit,
                bonusAmpPostHitPerLvl, maxAmp, bonusMaxAmpPerLvl, duration, bonusDurationPerLvl
        );
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        Component text = WeaponUtil.parseStatusEffectId(this.statusEffectId).value().getDisplayName();
        MutableComponent formatted = text.copy().withStyle(ChatFormatting.GOLD);
        return List.of(
                Component.translatable("tooltip.soulsweapons.fury").withStyle(ChatFormatting.RED),
                Component.translatable("tooltip.soulsweapons.fury.1", formatted).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.fury_cap").withStyle(ChatFormatting.YELLOW),
                Component.translatable("tooltip.soulsweapons.fury_cap.1", formatted).withStyle(ChatFormatting.GRAY)
        );
    }
}
