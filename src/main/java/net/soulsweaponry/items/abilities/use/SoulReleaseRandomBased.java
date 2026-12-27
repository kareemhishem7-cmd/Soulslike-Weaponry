package net.soulsweaponry.items.abilities.use;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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

import java.util.List;

/**
 * Use to summon a random entity from the entity type list.
 * Can add weighting later if that is needed.
 */
public record SoulReleaseRandomBased(
        int maxSummons, String summonListId, List<EntityType<?>> entitiesToChoose, int soulCost,
        float bonusHealthPerPower, float bonusHealthIncreasePerLvl, float maxBonusHealth,
        float bonusAttackPerPower, float bonusAttackIncreasePerLvl, float maxBonusAttack
) implements ISoulHarvest, ISummonAlliesAbility {

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand, ItemStack stack) {
        int power = user.isCreative() ? this.soulCost : this.getSouls(stack);
        if (power >= this.soulCost && world instanceof ServerLevel serverWorld && this.canSummonEntity(serverWorld, user, this.getSummonsListId())) {
            Vec3 vecBlocksAway = user.getLookAngle().scale(3).add(user.position());
            BlockPos on = BlockPos.containing(vecBlocksAway);
            EntityType<?> type = this.entitiesToChoose.get(user.getRandom().nextInt(this.entitiesToChoose.size()));
            Entity entity = type.create(world);
            if (entity != null) {
                entity.setPosRaw(vecBlocksAway.x, user.getY() + .1f, vecBlocksAway.z);
                if (entity instanceof TamableAnimal tameableEntity) {
                    tameableEntity.tame(user);
                    tameableEntity.setTame(true, false);
                }
                this.updateStats(entity, power, stack, this.bonusHealthPerPower, this.bonusHealthIncreasePerLvl, this.maxBonusHealth, this.bonusAttackPerPower, this.bonusAttackIncreasePerLvl, this.maxBonusAttack);
                entity.push(0, 0.1f, 0);
                world.addFreshEntity(entity);

                this.saveSummonUuid(user, entity.getUUID());
                if (!user.isCreative()) {
                    this.addAmount(stack, -5);
                }
                world.playSound(null, on, SoundRegistry.NIGHTFALL_SPAWN_EVENT, SoundSource.PLAYERS, 0.75f, 1f);
                ParticleHandler.particleOutburstMap(world, 50, vecBlocksAway.x(), vecBlocksAway.y(), vecBlocksAway.z(), ParticleEvents.SOUL_RUPTURE_MAP, 1f);
                return InteractionResultHolder.sidedSuccess(stack, true);
            }
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public int getMaxSummons() {
        return this.maxSummons;
    }

    @Override
    public String getSummonsListId() {
        return this.summonListId;
    }

    @Override
    public List<Component> getTooltipAbilities(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.soulsweapons.soul_release").withStyle(ChatFormatting.DARK_BLUE),
                Component.translatable("tooltip.soulsweapons.soul_release_random.1").withStyle(ChatFormatting.GRAY)
        );
    }
}
