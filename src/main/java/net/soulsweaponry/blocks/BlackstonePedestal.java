package net.soulsweaponry.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.*;
import net.soulsweaponry.entity.mobs.AccursedLordBoss.AccursedLordAnimations;
import net.soulsweaponry.registry.EntityRegistry;
import net.soulsweaponry.registry.ItemRegistry;

public class BlackstonePedestal extends SpawnBossBlock {

    public BlackstonePedestal(Properties settings) {
        super(settings);
    }

    @Override
    public boolean spawnBoss(Level world, BlockPos pos, Player player, ItemStack itemStack) {
        if (itemStack.is(ItemRegistry.SHARD_OF_UNCERTAINTY)) {
            ChaosMonarch entity = new ChaosMonarch(EntityRegistry.CHAOS_MONARCH, world);
            entity.setAttack(1);
            return spawnEntity(world, pos, player, entity, BossConfig.chaos_monarch_disable_respawn, itemStack, BossConfig.chaos_monarch_consume_item_on_summoning);
        } else if (itemStack.is(ItemRegistry.DEMON_CHUNK) || itemStack.is(ItemRegistry.WITHERED_DEMON_HEART)) {
            AccursedLordBoss entity = new AccursedLordBoss(EntityRegistry.ACCURSED_LORD_BOSS, world);
            entity.setAttackAnimation(AccursedLordAnimations.SPAWN);
            return spawnEntity(world, pos, player, entity, BossConfig.decaying_king_disable_respawn, itemStack, BossConfig.decaying_king_consume_item_on_summoning);
        }
        return false;
    }
}
