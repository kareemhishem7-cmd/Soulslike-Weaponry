package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.targetdeath.ISoulHarvest;
import net.soulsweaponry.registry.ComponentRegistry;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class WitherSoulRelease implements ISoulHarvest {

    private final float baseSkullExplosionPower;
    private final float criticalSkullExplosionPower;

    public WitherSoulRelease(float baseSkullExplosionPower, float criticalSkullExplosionPower) {
        this.baseSkullExplosionPower = baseSkullExplosionPower;
        this.criticalSkullExplosionPower = criticalSkullExplosionPower;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        if (!world.isClientSide) {
            this.detonatePrevEntity((ServerLevel) world, stack);
        }
        Integer kills = stack.get(ComponentRegistry.SOULS_HARVESTED);
        if (kills != null) {
            int power = this.getSouls(stack);
            if (power > 0 || user.isCreative()) {
                WitherSkull entity = new WitherSkull(EntityType.WITHER_SKULL, world);
                entity.setPosRaw(user.getX(), user.getEyeY(), user.getZ());
                entity.setOwner(user);
                if (this.isCritical(stack)) {
                    entity.setDangerous(true);
                    stack.set(ComponentRegistry.WITHER_SOUL_RELEASE_COUNTER, 1);
                } else {
                    stack.set(ComponentRegistry.WITHER_SOUL_RELEASE_COUNTER, 1 + Optional.ofNullable(stack.get(ComponentRegistry.WITHER_SOUL_RELEASE_COUNTER)).orElse(0));
                }
                entity.shootFromRotation(user, user.getXRot(), user.getYRot(), 0.0F, 3f, 1.0F);
                world.addFreshEntity(entity);
                this.setPrevUuid(stack, entity);
                if (!user.isCreative()) {
                    this.addAmount(stack, -1);
                }
                this.applyItemCooldown(stack.getItem(), user, 10);
                stack.hurtAndBreak(1, user, LivingEntity.getSlotForHand(hand));
                return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
            }
        }
        return InteractionResultHolder.fail(stack);
    }

    /**
     * Due to the skulls' drag at 0.95 (and 0.73 for the charged ones), the projectiles WILL get stuck in the air
     * at some point. Therefore, to avoid this, the previous projectile's UUID will be stored into NBT, then
     * checked in the world whether it exists or not, then removed accordingly.
     */
    private void detonatePrevEntity(ServerLevel world, ItemStack stack) {
        UUID prev = stack.get(ComponentRegistry.SAVED_UUID);
        if (prev != null) {
            Entity entity = world.getEntity(prev);
            if (entity instanceof WitherSkull skull) {
                world.explode(skull, skull.getX(), skull.getY(), skull.getZ(), skull.isDangerous() ?
                        this.criticalSkullExplosionPower : this.baseSkullExplosionPower, false, Level.ExplosionInteraction.MOB);
                skull.discard();
            }
        }
    }

    private void setPrevUuid(ItemStack stack, Entity entityToSet) {
        stack.set(ComponentRegistry.SAVED_UUID, entityToSet.getUUID());
    }

    private boolean isCritical(ItemStack stack) {
        return Optional.ofNullable(stack.get(ComponentRegistry.WITHER_SOUL_RELEASE_COUNTER)).orElseGet(() -> {
            stack.set(ComponentRegistry.WITHER_SOUL_RELEASE_COUNTER, 1);
            return 1;
        }) >= 3;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.soul_release_wither").withStyle(ChatFormatting.DARK_RED),
                Component.translatable("tooltip.soulsweapons.soul_release_wither.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.soul_release_wither.2").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.soul_release_wither.3").withStyle(ChatFormatting.GRAY)
        );
    }
}
