package net.soulsweaponry.items.abilities.usagetick;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.soulsweaponry.items.abilities.use.ShootSilverBullet;
import net.soulsweaponry.registry.EnchantRegistry;
import net.soulsweaponry.registry.SoundRegistry;
import net.soulsweaponry.util.WeaponUtil;

import java.util.List;

public class GatlingSilverBullets extends ShootSilverBullet implements IChargeUsageTicks {

    private final int maxUseTime;
    private final int useTimePerFastHands;
    private final int updateTick;

    public GatlingSilverBullets(
            float damage, float velocity, float divergence,
            int postureLoss, float postureLossPerVisceral,
            int projectileCount, float projectileCountPerLvl,
            int bulletsNeededWithInfinity, int bulletsNeeded,
            int levelToUnlockInfinity, int stackDamage, int maxProjectileAge,
            int maxProjectileAgeEthereal, int minCooldown, int cooldown,
            int reducedCooldownPerFastHands, int particleAmount, float particleSpread,
            int maxUseTime, int useTimePerFastHands, int updateTick,
            boolean bypassIFrames
    ) {
        super(
                damage, velocity, divergence, postureLoss, postureLossPerVisceral,
                projectileCount, projectileCountPerLvl, bulletsNeededWithInfinity,
                bulletsNeeded, levelToUnlockInfinity, stackDamage, maxProjectileAge,
                maxProjectileAgeEthereal, minCooldown, cooldown, reducedCooldownPerFastHands,
                particleAmount, particleSpread, bypassIFrames
        );
        this.maxUseTime = maxUseTime;
        this.useTimePerFastHands = useTimePerFastHands;
        this.updateTick = updateTick;
    }

    @Override
    public void usageTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (remainingUseTicks > 0) {
            if (remainingUseTicks == this.getMaxUseTime(stack, user)) {
                world.playSound(user, user.blockPosition(), SoundRegistry.GATLING_GUN_STARTUP_EVENT, SoundSource.PLAYERS, 1f, 1f);
            }
            if (remainingUseTicks < this.getMaxUseTime(stack, user) - 15 && remainingUseTicks % this.updateTick == 0 && user instanceof Player playerEntity) {
                ItemStack itemStack = this.canShoot(playerEntity, stack);
                if (itemStack != null) {
                    this.shootProjectiles(world, playerEntity, stack);
                    this.spawnShotParticles(world, playerEntity, this.particleAmount + WeaponUtil.getLevel(stack, EnchantRegistry.FAST_HANDS), this.particleSpread);
                    world.playSound(playerEntity, user.blockPosition(), SoundRegistry.GATLING_GUN_BARRAGE_EVENT, SoundSource.PLAYERS, 1f, 1f);
                    playerEntity.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                }
            }
        } else {
            user.releaseUsingItem();
        }
    }

    @Override
    public int getCooldown(ItemStack stack, int ticksUsed) {
        return Math.max(this.minCooldown, this.cooldown - this.getReducedCooldown(stack) - ticksUsed + (this.hasInfinity(stack) ? 30 : 0));
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        int lvl = WeaponUtil.getLevel(stack, EnchantRegistry.FAST_HANDS);
        return this.maxUseTime + this.useTimePerFastHands * lvl;
    }

    @Override
    public ItemUseAnimation getUseAction() {
        return ItemUseAnimation.BOW;
    }

    @Override
    public void stop(LivingEntity user, ItemStack stack, int ticksUsed) {
        IChargeUsageTicks.super.stop(user, stack, ticksUsed);
        user.level().playSound(null, user.blockPosition(), SoundRegistry.GATLING_GUN_STOP_EVENT, SoundSource.PLAYERS, 1f, 1f);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        return InteractionResultHolder.pass(user.getItemInHand(hand));
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        List<Component> tooltip = super.getTooltipAbilities(stack);
        tooltip.add(Component.translatable("tooltip.soulsweapons.gun_max_use_time").append(Component.literal(String.valueOf(this.getMaxUseTime(stack, null)))).withStyle(ChatFormatting.GRAY));
        return tooltip;
    }
}
