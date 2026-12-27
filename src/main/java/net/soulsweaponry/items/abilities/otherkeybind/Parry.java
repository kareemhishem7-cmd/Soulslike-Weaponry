package net.soulsweaponry.items.abilities.otherkeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.soulsweaponry.client.registry.KeyBindRegistry;
import net.soulsweaponry.entitydata.IEntityDataSaver;
import net.soulsweaponry.entitydata.ParryData;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

/**
 * Triggered by pressing R.
 */
public record Parry(int parryFrames, float parryFramesPerLvl, int maxFrames,
                    int minCooldown, int cooldown, int reducedCooldownPerLvl) implements IAbility {

    public void parry(Player player, ItemStack stack) {
        if (!this.isCoolingDown(player, stack)) {
            int lvl = WeaponUtil.getUpgradeLevel(stack);
            int frames = (int) (this.parryFrames + this.parryFramesPerLvl * lvl);
            ParryData.setParryTicks((IEntityDataSaver) player, 1, frames, this.maxFrames);
            this.applyItemCooldownNoCheck(stack.getItem(), player, player.isCreative() ? 10
                    : Math.max(this.minCooldown, this.cooldown - this.reducedCooldownPerLvl * lvl));
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.parry").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.parry_description_1",
                        IHasAbilities.formatKeybindText(KeyBindRegistry.parry.getTranslatedKeyMessage())).withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.parry_description_2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.parry_description_3").withStyle(ChatFormatting.GRAY)
        );
    }
}
