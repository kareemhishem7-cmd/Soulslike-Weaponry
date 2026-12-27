package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.entity.projectile.DragonStaffProjectile;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record ShootDragonProjectile(
        float projectileSpeed, int projectileMaxAge,
        float cloudBaseRadius, float cloudBonusRadiusPerLvl,
        int cloudDuration, int cloudBonusDurationPerLvl,
        float cloudRadiusGrowth, float cloudBonusRadiusGrowthPerLvl,
        int effectDuration, int effectAmp,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player user, @Nullable InteractionHand hand) {
        if (this.isCoolingDown(user, stack)) {
            return;
        }
        if (!user.isCreative()) {
            this.applyItemCooldown(stack.getItem(), user, this.getCooldown(stack));
        }
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        DragonStaffProjectile fireball = this.getDragonStaffProjectile(world, user, lvl);
        fireball.shootFromRotation(user, user.getXRot(), user.getYRot(), 0.0f, this.projectileSpeed, 0f);
        world.addFreshEntity(fireball);
        stack.hurtAndBreak(1, user, WeaponUtil.getActiveHandSlot(user));
        world.playSound(user, user.getX(), user.getY(), user.getZ(), SoundEvents.ENDER_DRAGON_SHOOT,
                SoundSource.NEUTRAL, 0.5f, 2f / (world.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    @Override
    public void useKeybindAbilityClient(ClientLevel world, ItemStack stack, Player user, @Nullable InteractionHand hand) {
        if (this.isCoolingDown(user, stack)) {
            return;
        }
        user.swing(hand == null ? InteractionHand.MAIN_HAND : hand);
    }

    private DragonStaffProjectile getDragonStaffProjectile(Level world, Player user, int lvl) {
        DragonStaffProjectile fireball = new DragonStaffProjectile(world, user);
        fireball.setProjectileMaxAge(this.projectileMaxAge);
        fireball.setCloudRadius(this.cloudBaseRadius + this.cloudBonusRadiusPerLvl * lvl);
        fireball.setCloudDuration(this.cloudDuration + this.cloudBonusDurationPerLvl * lvl);
        fireball.setCloudRadiusGrowth(this.cloudRadiusGrowth + this.cloudBonusRadiusGrowthPerLvl * lvl);
        fireball.setEffectDuration(this.effectDuration);
        fireball.setEffectAmp(this.effectAmp);
        fireball.setPosRaw(user.getX(), user.getY() + 1.0f, user.getZ());
        return fireball;
    }

    private int getCooldown(ItemStack stack) {
        return Math.max(this.minCooldown, this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.purified_mist").withStyle(ChatFormatting.DARK_PURPLE),
                Component.translatable("tooltip.soulsweapons.purified_mist.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.purified_mist.2").withStyle(ChatFormatting.GRAY)
        );
    }
}
