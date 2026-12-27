package net.soulsweaponry.items.misc;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.soulsweaponry.config.ConfigConstructor;
import net.soulsweaponry.entity.projectile.ChaosOrbEntity;
import net.soulsweaponry.items.abilities.IConfigDisable;
import net.soulsweaponry.registry.EntityRegistry;

import java.util.List;

public class ChaosOrb extends Item implements IConfigDisable {

    public ChaosOrb(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (this.isDisabled(stack)) {
            this.notifyDisabled(user);
            return InteractionResultHolder.fail(stack);
        }
        if (!world.isClientSide) {
            ChaosOrbEntity orb = new ChaosOrbEntity(EntityRegistry.CHAOS_ORB_ENTITY, world);
            orb.setPos(user.getX(), user.getEyeY(), user.getZ());
            world.gameEvent(GameEvent.PROJECTILE_SHOOT, orb.position(), GameEvent.Context.of(user));
            world.addFreshEntity(orb);
            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.NEUTRAL, 0.5f, 0.4f / (world.getRandom().nextFloat() * 0.4f + 0.8f));
            if (!user.getAbilities().instabuild) {
                stack.shrink(1);
            }
            user.awardStat(Stats.ITEM_USED.get(this));
            user.swing(hand, true);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        if (this.isDisabled(stack)) {
            tooltip.add(Component.translatableWithFallback("tooltip.soulsweapons.disabled","Disabled"));
        }
        super.appendHoverText(stack, context, tooltip, type);
        for (int i = 1; i < 3 + 1; i++) {
            tooltip.add(Component.translatable("tooltip.soulsweapons.chaos_orb." + i).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public boolean isDisabled(ItemStack stack) {
        return ConfigConstructor.disable_use_chaos_orb;
    }
}