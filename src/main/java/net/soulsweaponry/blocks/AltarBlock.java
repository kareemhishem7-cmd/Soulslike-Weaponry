package net.soulsweaponry.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.soulsweaponry.config.BossConfig;
import net.soulsweaponry.entity.mobs.DraugrBoss;
import net.soulsweaponry.entity.mobs.Moonknight;
import net.soulsweaponry.entity.mobs.ReturningKnight;
import net.soulsweaponry.registry.*;
import net.soulsweaponry.util.ModTags;

public class AltarBlock extends SpawnBossBlock {

    public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;

    public AltarBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public boolean spawnBoss(Level world, BlockPos pos, Player player, ItemStack itemStack) {
        if (itemStack.is(ModTags.Items.LOST_SOUL)) {
            ReturningKnight entity = new ReturningKnight(EntityRegistry.RETURNING_KNIGHT, world);
            entity.setSpawning(true);
            return spawnEntity(world, pos, player, entity, BossConfig.returning_knight_disable_respawn, itemStack, BossConfig.returning_knight_consume_item_on_summoning);
        } else if (itemStack.is(WeaponRegistry.DRAUGR)) {
            DraugrBoss entity = new DraugrBoss(EntityRegistry.DRAUGR_BOSS, world);
            entity.setSpawning();
            return spawnEntity(world, pos, player, entity, BossConfig.old_champions_remains_disable_respawn, itemStack, BossConfig.old_champions_remains_consume_item_on_summoning);
        } else if (itemStack.is(ItemRegistry.ESSENCE_OF_EVENTIDE)) {
            Moonknight entity = new Moonknight(EntityRegistry.MOONKNIGHT, world);
            entity.setSpawning(true);
            return spawnEntity(world, pos, player, entity, BossConfig.fallen_icon_disable_respawn, itemStack, BossConfig.fallen_icon_consume_item_on_summoning);
        }
        return false;
    }

    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (world.isClientSide() && random.nextInt(5) < 2) {
            double e = .5f;
            double d = .375f;
            double f = .375f;
            world.addParticle(ParticleTypes.FLAME, (double)pos.getX() + d + e, (double)pos.getY() + e + d*1.8f, (double)pos.getZ() + f + e, 0.0D, 0.0D, 0.0D);
            world.addParticle(ParticleTypes.FLAME, (double)pos.getX() - d + e, (double)pos.getY() + e + d*1.8f, (double)pos.getZ() - f + e, 0.0D, 0.0D, 0.0D);
            world.addParticle(ParticleTypes.FLAME, (double)pos.getX() + d + e, (double)pos.getY() + e + d*1.8f, (double)pos.getZ() - f + e, 0.0D, 0.0D, 0.0D);
            world.addParticle(ParticleTypes.FLAME, (double)pos.getX() - d + e, (double)pos.getY() + e + d*1.8f, (double)pos.getZ() + f + e, 0.0D, 0.0D, 0.0D);

            particleCircle(world, pos, 3, 4f);
            particlePentagram(world, pos, this.getParticleType(), 4f);
        }
    }

    private void particleCircle(Level world, BlockPos pos, int spaceBetweenEach, float radius) {
        for (int theta = 0; theta < 360; theta += spaceBetweenEach) {
            float x0 = pos.getX() + .5f;
            float z0 = pos.getZ() + .5f;
            double x = x0 + radius * Math.cos(theta * Math.PI / 180);
            double z = z0 + radius * Math.sin(theta * Math.PI / 180);
            world.addParticle(this.getParticleType(), x, pos.getY() + 0.2f, z, 0, 0, 0);
        }
    }

    private void particlePentagram(Level world, BlockPos pos, ParticleOptions particle, float radius) {
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 0.2;
        double centerZ = pos.getZ() + 0.5;

        double[][] points = new double[5][2];
        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(72 * i - 90); // Pentagram points: 360 deg divided into 5, starting at -90 deg for proper rotation
            points[i][0] = centerX + radius * Math.cos(angle);
            points[i][1] = centerZ + radius * Math.sin(angle);
        }

        // Draw lines between points in a pentagram pattern
        int[] order = {0, 2, 4, 1, 3, 0}; // Connection order for a pentagram
        for (int i = 0; i < order.length - 1; i++) {
            double startX = points[order[i]][0];
            double startZ = points[order[i]][1];
            double endX = points[order[i + 1]][0];
            double endZ = points[order[i + 1]][1];

            drawParticleLine(world, particle, startX, centerY, startZ, endX, endZ, 20); // 20 particles per line
        }
    }

    private void drawParticleLine(Level world, ParticleOptions particle, double x1, double y, double z1, double x2, double z2, int steps) {
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double x = x1 + t * (x2 - x1);
            double z = z1 + t * (z2 - z1);
            world.addParticle(particle, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    private ParticleOptions getParticleType() {
        return ParticleRegistry.NIGHTFALL_PARTICLE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getNearestLookingDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
