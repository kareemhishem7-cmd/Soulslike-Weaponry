package net.soulsweaponry.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class PurifiedBloodCauldronBlock extends LayeredCauldronBlock {

    public PurifiedBloodCauldronBlock(Biome.Precipitation precipitation, CauldronInteraction.InteractionMap behaviorMap, BlockBehaviour.Properties settings) {
        super(precipitation, behaviorMap, settings);
    }

    @Override
    public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
        super.entityInside(state, world, pos, entity);
        if (this.isEntityInsideContent(state, pos, entity) && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 0));
        }
    }

    public void incrementFluidLevel(Level world, BlockPos pos, BlockState state) {
        int level = state.getValue(LEVEL);
        if (level < 3) {
            world.setBlock(pos, state.setValue(LEVEL, level + 1), 3);
        }
    }
}
