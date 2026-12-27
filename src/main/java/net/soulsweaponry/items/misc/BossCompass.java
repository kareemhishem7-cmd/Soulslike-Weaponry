package net.soulsweaponry.items.misc;

import java.util.Optional;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.soulsweaponry.registry.ComponentRegistry;
import net.soulsweaponry.util.ModTags;

public class BossCompass extends Item {

    public BossCompass(Properties settings) {
        super(settings);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if (!world.isClientSide && entity.tickCount % 40 == 0) {
            this.updatePos((ServerLevel)world, entity.blockPosition(), stack);
        }
    }

    public void updatePos(ServerLevel world, BlockPos center, ItemStack stack) {
        Optional<HolderSet.Named<Structure>> optional;
        if (world.dimension() == Level.NETHER) {
            optional = world.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(ModTags.Structures.DECAYING_KINGDOM);
        } else if (world.dimension() == Level.OVERWORLD) {
            optional = world.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(ModTags.Structures.CHAMPIONS_GRAVES);
        } else {
            optional = Optional.empty();
        }
        if (optional.isPresent()) {
            Pair<BlockPos, Holder<Structure>> pair = world.getChunkSource().getGenerator().findNearestMapStructure(world, optional.get(), center, 100, false);
            if (pair != null) {
                stack.set(ComponentRegistry.SAVED_BLOCK_POS, pair.getFirst());
            }
        }
        //structurePos = world.locateStructure(ModTags.Structures.DECAYING_KINGDOM, center, 100, false);
    }

    public GlobalPos getStructurePos(Level world, ItemStack stack) {
        return GlobalPos.of(world.dimension(), Optional.ofNullable(stack.get(ComponentRegistry.SAVED_BLOCK_POS)).orElse(BlockPos.ZERO));
    }
}
