package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.client.registry.KeyBindRegistry;
import net.soulsweaponry.entity.mobs.FreyrSwordEntity;
import net.soulsweaponry.entitydata.FreyrSwordSummonData;
import net.soulsweaponry.items.abilities.IAbility;
import net.soulsweaponry.items.abilities.IHasAbilities;

import java.util.List;
import java.util.UUID;

public class SummonFreyrSword implements IAbility {

    //TODO make FreyrSwordEntity more dynamic/open up for damage changes and even model changes
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        FreyrSwordEntity entity = new FreyrSwordEntity(world, user, stack);
        UUID uuid = entity.getUUID();
        UUID prevUuid = FreyrSwordSummonData.getSummonUuid(user);
        if (world instanceof ServerLevel serverWorld) {
            if (prevUuid == null) {
                FreyrSwordSummonData.setSummonUuid(user, uuid);
                prevUuid = uuid;
            }
            Entity sword = serverWorld.getEntity(prevUuid);
            if (sword instanceof FreyrSwordEntity) {
                return InteractionResultHolder.fail(stack);
            } else {
                user.getInventory().removeItem(stack);
                entity.setPosRaw(user.getX(), user.getY(), user.getZ());
                entity.setStationaryPos(FreyrSwordEntity.NULLISH_POS);
                world.addFreshEntity(entity);
            }
            FreyrSwordSummonData.setSummonUuid(user, uuid);
        }
        user.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 1f, 1f);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.summon_weapon").withStyle(ChatFormatting.AQUA),
                Component.translatable("tooltip.soulsweapons.summon_weapon.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.summon_weapon.2", IHasAbilities.formatKeybindText(KeyBindRegistry.returnFreyrSword.getTranslatedKeyMessage())).withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.summon_weapon.3", IHasAbilities.formatKeybindText(KeyBindRegistry.stationaryFreyrSword.getTranslatedKeyMessage())).withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.summon_weapon.4").withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("tooltip.soulsweapons.summon_weapon.5").withStyle(ChatFormatting.DARK_GRAY)
        );
    }
}
