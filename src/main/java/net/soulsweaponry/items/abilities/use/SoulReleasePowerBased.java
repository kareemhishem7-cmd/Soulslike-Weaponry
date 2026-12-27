package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.soulsweaponry.items.abilities.ISummonAlliesAbility;
import net.soulsweaponry.items.abilities.targetdeath.ISoulHarvest;
import net.soulsweaponry.particles.ParticleEvents;
import net.soulsweaponry.particles.ParticleHandler;
import net.soulsweaponry.registry.SoundRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Use to spawn entities based on the amount of souls the item has harvested by fetching {@link #getSouls(ItemStack)}.
 * The ability will prioritize the best entity based on power needed.
 * <p>
 * For example: if the required for 3 entities is 5, 10 and 50, and the power is 67, first entity is the one requiring 50 and
 * so 50 souls is deducted. 17 souls remain, so then it would choose the one requiring 10. 7 souls remain, and so entity
 * needing 5 is chosen. 2 souls remain so nothing happens.
 * <p>
 * If the player sneaks, then the {@code second best} entity will always be chosen.
 * <p>
 * Being in creative will always spawn the best entity.
 *
 * @param maxSummons max amount of allies that can exist at once
 * @param entityPowerMap tree map containing the mappings of the entity and how many souls that are required
 * @param bonusHealthPerPower bonus health per power (per soul)
 * @param bonusHealthIncreasePerLvl added to {@code bonusHealthPerPower} before the bonus health per soul calculation, is based on weapon level
 * @param maxBonusHealth max bonus health the summon can get
 * @param bonusAttackPerPower bonus attack damage per power (per soul)
 * @param bonusAttackIncreasePerLvl added to {@code bonusAttackPerPower} before the bonus attack per soul calculation, is based on weapon level
 * @param maxBonusAttack max bonus attack damage the summon can get
 */
public record SoulReleasePowerBased(int maxSummons, String summonListId, NavigableMap<Integer, EntityType<?>> entityPowerMap,
                                    float bonusHealthPerPower, float bonusHealthIncreasePerLvl, float maxBonusHealth,
                                    float bonusAttackPerPower, float bonusAttackIncreasePerLvl, float maxBonusAttack
) implements ISoulHarvest, ISummonAlliesAbility {

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand, ItemStack stack) {
        int power = player.isCreative() ? this.entityPowerMap.lastKey() : this.getSouls(stack);
        if (entityPowerMap.isEmpty() || power < entityPowerMap.firstKey()) {
            return InteractionResultHolder.fail(stack);
        }
        boolean sneaking = player.isShiftKeyDown();
        Map.Entry<Integer, EntityType<?>> chosen = sneaking ? secondBestEntry(power) : bestEntry(power);
        if (chosen == null) {
            return InteractionResultHolder.fail(stack);
        }
        EntityType<?> type = chosen.getValue();
        int cost = chosen.getKey();
        Vec3 vecBlocksAway = player.getLookAngle().scale(3).add(player.position());
        ParticleHandler.particleOutburstMap(world, 50, vecBlocksAway.x(), vecBlocksAway.y(), vecBlocksAway.z(), ParticleEvents.CONJURE_ENTITY_MAP, 1f);
        world.playSound(null, player.blockPosition(), SoundRegistry.NIGHTFALL_SPAWN_EVENT, SoundSource.PLAYERS, 0.8f, 1f);
        Entity e = type.create(world);
        if (e != null) {
            e.setPosRaw(vecBlocksAway.x, player.getY() + .1f, vecBlocksAway.z);
            if (e instanceof TamableAnimal t) {
                t.tame(player);
            }
            this.updateStats(e, power, stack, this.bonusHealthPerPower, this.bonusHealthIncreasePerLvl, this.maxBonusHealth, this.bonusAttackPerPower, this.bonusAttackIncreasePerLvl, this.maxBonusAttack);
            world.addFreshEntity(e);
            this.saveSummonUuid(player, e.getUUID());
            if (!player.isCreative()) {
                this.addAmount(stack, - cost);
            }
        }
        stack.hurtAndBreak(3, player, LivingEntity.getSlotForHand(hand));
        return InteractionResultHolder.sidedSuccess(stack, true);
    }

    /**
     * Gets the best entry based on power.
     * Returns null if the power is under the smallest threshold.
     */
    @Nullable
    private Map.Entry<Integer, EntityType<?>> bestEntry(int power) {
        return entityPowerMap.floorEntry(power);
    }

    /**
     * Gets the second-best entry based on power.
     * Returns null if the power is under the smallest threshold.
     */
    @Nullable
    private Map.Entry<Integer, EntityType<?>> secondBestEntry(int power) {
        var best = entityPowerMap.floorEntry(power);
        return (best == null) ? null : Objects.requireNonNullElse(entityPowerMap.lowerEntry(best.getKey()), best);
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.soul_release").withStyle(ChatFormatting.DARK_BLUE),
                Component.translatable("tooltip.soulsweapons.soul_release.1").withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.soulsweapons.soul_release.2").withStyle(ChatFormatting.GRAY)
        );
    }

    @Override
    public int getMaxSummons() {
        return this.maxSummons;
    }

    @Override
    public String getSummonsListId() {
        return this.summonListId;
    }
}
