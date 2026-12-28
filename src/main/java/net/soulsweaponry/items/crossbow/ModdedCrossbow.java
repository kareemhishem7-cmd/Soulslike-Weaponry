package net.soulsweaponry.items.crossbow;

import net.rpg_foundation.ranged_weapon.api.CustomCrossbow;
import net.rpg_foundation.ranged_weapon.api.RangedConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.BasicInfoAbility;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;
import net.soulsweaponry.items.bow.ModdedBow;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public abstract class ModdedCrossbow extends CustomCrossbow implements IHasAbilities {

    protected final List<IAbility> abilities = new ArrayList<>();

    public ModdedCrossbow(Properties settings, RangedConfig rangedConfig, Supplier<Ingredient> repairIngredientSupplier) {
        super(settings, rangedConfig, repairIngredientSupplier);
        List<Component> list = new ArrayList<>();
        BasicInfoAbility pullSpeedAbility = new BasicInfoAbility(list);
        String pullBonus = String.format("%.2f", rangedConfig.pull_time_bonus());
        if (rangedConfig.pull_time_bonus() > 0) {
            list.add(Component.translatable("tooltip.soulsweapons.slow_pull").withStyle(ChatFormatting.RED));
            list.add(Component.translatable("tooltip.soulsweapons.slow_pull.1", pullBonus).withStyle(ChatFormatting.GRAY));
        } else if (rangedConfig.pull_time_bonus() < 0) {
            list.add(Component.translatable("tooltip.soulsweapons.fast_pull").withStyle(ChatFormatting.WHITE));
            list.add(Component.translatable("tooltip.soulsweapons.fast_pull.1", pullBonus).withStyle(ChatFormatting.GRAY));
        }
        this.addAbility(pullSpeedAbility);
    }

    @Override
    public List<IAbility> getAbilities() {
        return this.abilities;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        if (this.isDisabled(user.getItemInHand(hand))) {
            this.notifyDisabled(user);
            return InteractionResultHolder.fail(user.getItemInHand(hand));
        }
        return super.use(world, user, hand);
    }

    public static RangedConfig createConfig(int pullTime, float damage, float bonusVelocity) {
        return ModdedBow.createConfig(pullTime, damage, bonusVelocity);
    }
}