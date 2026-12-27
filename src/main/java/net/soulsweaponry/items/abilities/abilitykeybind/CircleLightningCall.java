package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.entity.projectile.noclip.WarmupLightningEntity;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record CircleLightningCall(
        float baseSmashDamage, float bonusSmashDamagePerLvl, float enchantBonusSmashDamageMultiplier,
        int lightningCircleAmount, float lightningPerCircle, float rangeBetweenCircles,
        int minCooldown, int cooldown, int reducedCooldownPerLvl
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (this.isCoolingDown(player, stack)) {
            return;
        }
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        AABB box = player.getBoundingBox().inflate(3);
        List<Entity> entities = world.getEntities(player, box);
        for (Entity entity : entities) {
            float damage = this.baseSmashDamage + this.bonusSmashDamagePerLvl * lvl;
            if (entity instanceof LivingEntity living) {
                entity.hurt(world.damageSources().mobAttack(player),
                         damage + this.enchantBonusSmashDamageMultiplier * EnchantmentHelper.modifyDamage(world, stack, living, world.damageSources().playerAttack(player), 0));
                entity.push(0, .25f, 0);
            }
        }
        world.playSound(null, player, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, .75f, 1f);
        float thetaStep = 360f / this.lightningPerCircle;
        for (int i = 1; i < this.lightningCircleAmount + 1; i++) {
            float r = this.rangeBetweenCircles * i;
            for (float theta = 0; theta < 360; theta += thetaStep) {
                double x0 = player.getX();
                double z0 = player.getZ();
                double x = x0 + r * Math.cos(theta * Math.PI / 180);
                double z = z0 + r * Math.sin(theta * Math.PI / 180);
                WarmupLightningEntity entity = new WarmupLightningEntity(EntityRegistry.WARMUP_LIGHTNING, world);
                entity.setPosRaw(x, player.getY(), z);
                entity.setWarmup(2 + i * 8);
                entity.setOwner(player);
                world.addFreshEntity(entity);
            }
        }
        this.applyItemCooldown(stack.getItem(), player, Math.max(this.minCooldown, this.cooldown - lvl * this.reducedCooldownPerLvl));
        stack.hurtAndBreak(3, player, WeaponUtil.getActiveHandSlot(player));
    }

    @Override
    public void useKeybindAbilityClient(ClientLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (this.isCoolingDown(player, stack)) {
            return;
        }
        double d = player.getRandom().nextGaussian() * 0.05D;
        double e = player.getRandom().nextGaussian() * 0.05D;
        for (int j = 0; j < 200; ++j) {
            double newX = player.getRandom().nextDouble() - 0.5D + player.getRandom().nextGaussian() * 0.15D + d;
            double newZ = player.getRandom().nextDouble() - 0.5D + player.getRandom().nextGaussian() * 0.15D + e;
            double newY = player.getRandom().nextDouble() - 0.5D + player.getRandom().nextDouble() * 0.5D;
            world.addParticle(new ItemParticleOption(ParticleTypes.ITEM, Items.STONE.getDefaultInstance()), player.getX(), player.getY(), player.getZ(), newX, newY/2, newZ);
            world.addParticle(new ItemParticleOption(ParticleTypes.ITEM, Items.DIRT.getDefaultInstance()), player.getX(), player.getY(), player.getZ(), newX, newY/2, newZ);
            world.addParticle(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY(), player.getZ(), newX, newY/8, newZ);
            world.addParticle(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY(), player.getZ(), newX*10, newY*2, newZ*10);
        }
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.lightning_call").withStyle(ChatFormatting.GOLD),
                Component.translatable("tooltip.soulsweapons.mjolnir_lightning_call.description.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.mjolnir_lightning_call.description.2").withStyle(ChatFormatting.GRAY)
        );
    }
}
