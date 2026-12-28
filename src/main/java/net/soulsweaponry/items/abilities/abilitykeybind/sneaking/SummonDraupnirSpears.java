package net.soulsweaponry.items.abilities.abilitykeybind.sneaking;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.entity.projectile.DraupnirSpearEntity;
import net.soulsweaponry.items.abilities.abilitykeybind.ExplodeSavedEntities;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record SummonDraupnirSpears(float rangeOut, int spearAmount, int minCooldown, int cooldown, int reducedCooldownPerLvl) implements ISneakKeybindAbility {

    @Override
    public void sneakingUseKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (this.hasCooldownEffect(player)) {
            this.notifyCooldown(player);
            return;
        }
        int thetaAdded = 360 / this.spearAmount;
        world.playSound(null, player.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, 1f, 1f);
        for (int theta = 0; theta < 360; theta += thetaAdded) {
            double x0 = player.getX();
            double z0 = player.getZ();
            double x = x0 + this.rangeOut * Math.cos(theta * Math.PI / 180);
            double z = z0 + this.rangeOut * Math.sin(theta * Math.PI / 180);
            double x1 = Math.cos(theta * Math.PI / 180);
            double z1 = Math.sin(theta * Math.PI / 180);

            DraupnirSpearEntity entity = new DraupnirSpearEntity(world, player, stack);
            entity.setPosRaw(x, player.getY() + 5, z);
            entity.setDeltaMovement(x1, -3, z1);
            entity.pickup = AbstractArrow.Pickup.DISALLOWED;
            world.addFreshEntity(entity);
            ExplodeSavedEntities.saveEntityOnItem(stack, entity);
            ParticleHandler.particleOutburst(world, 10, x, player.getY() + 5, z, ParticleTypes.CLOUD, new Vec3(4, 4, 4), 0.5f);
        }
        if (!player.isCreative()) {
            this.applyEffectCooldown(player, this.getScaledCooldownSummon(stack));
        }
    }

    private int getScaledCooldownSummon(ItemStack stack) {
        return Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.draupnirs_call").withStyle(ChatFormatting.LIGHT_PURPLE),
                Component.translatable("tooltip.soulsweapons.draupnirs_call.1", this.spearAmount).withStyle(ChatFormatting.GRAY)
        );
    }
}
