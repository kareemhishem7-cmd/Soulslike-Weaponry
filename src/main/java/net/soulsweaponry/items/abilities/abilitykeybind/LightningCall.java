package net.soulsweaponry.items.abilities.abilitykeybind;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.EffectRegistry;
import net.soulsweaponry.util.WeaponUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Press ability keybind to summon lightning on mobs around you if the skies are clear, or
 * trigger "Storm Stomp" which damages and knocks targets away from you instead if they
 * had blocks above them.
 */
public record LightningCall(
        float blockRadius, int lightningAmount, float bonusLightningPerLvl,
        float stormStompDamage, float bonusStormStompDamagePerLvl, float stormStompKnockback,
        int minCooldown, int cooldown, int reducedCooldownPerLvl, float rainingCooldownMod
) implements IKeybindAbility {

    @Override
    public void useKeybindAbilityServer(ServerLevel world, ItemStack stack, Player player, @Nullable InteractionHand hand) {
        if (this.isCoolingDown(player, stack)) {
            return;
        }
        AABB chunkBox = new AABB(player.getX() - this.blockRadius, player.getY() - this.blockRadius * 0.5f, player.getZ() - this.blockRadius,
                player.getX() + this.blockRadius, player.getY() + this.blockRadius * 0.5f, player.getZ() + this.blockRadius);
        List<Entity> nearbyEntities = world.getEntities(player, chunkBox);
        if (nearbyEntities.isEmpty()) {
            return;
        }
        stack.hurtAndBreak(3, player, WeaponUtil.getActiveHandSlot(player));
        player.addEffect(new MobEffectInstance(EffectRegistry.STORMVEIL, 20, 0));
        int lvl = WeaponUtil.getUpgradeLevel(stack);
        int lightning = (int) (this.lightningAmount + this.bonusLightningPerLvl * lvl);
        for (Entity nearbyEntity : nearbyEntities) {
            if (nearbyEntity instanceof LivingEntity target) {
                if (nearbyEntity instanceof TamableAnimal tamed && tamed.isTame()) {
                    continue;
                }
                if (world.canSeeSky(target.blockPosition())) {
                    for (int i = 0; i < lightning; i++) {
                        LightningBolt entity = new LightningBolt(EntityType.LIGHTNING_BOLT, world);
                        entity.setPosRaw(target.getX(), target.getY(), target.getZ());
                        world.addFreshEntity(entity);
                    }
                } else {
                    double x = target.getX() - player.getX();
                    double z = target.getX() - player.getX();
                    target.knockback(this.stormStompKnockback, -x, -z);
                    target.hurt(world.damageSources().mobAttack(player), this.stormStompDamage + this.bonusStormStompDamagePerLvl * lvl);
                    ParticleHandler.particleSphereList(world, 20, target.getX(), target.getY(), target.getZ(), ParticleEvents.DARK_EXPLOSION_LIST, 0.3f);
                }
                world.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1f, 1f);
            }
        }
        this.applyItemCooldown(stack.getItem(), player, this.getScaledCooldownAbility(world, stack));
    }

    private int getScaledCooldownAbility(Level world, ItemStack stack) {
        return (int) Math.max(this.minCooldown, (this.cooldown - WeaponUtil.getUpgradeLevel(stack) * this.reducedCooldownPerLvl) * (world.isRaining() ? this.rainingCooldownMod : 1f));
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.lightning_call").withStyle(ChatFormatting.YELLOW),
                Component.translatable("tooltip.soulsweapons.lightning_call.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.storm_stomp").withStyle(ChatFormatting.WHITE),
                Component.translatable("tooltip.soulsweapons.storm_stomp.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
