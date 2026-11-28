package com.fstop.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ApertureMiniBulbBlock extends DirectionalBlock {
    public static final DirectionProperty FACING = DirectionalBlock.FACING;

    public ApertureMiniBulbBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getClickedFace());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        if (f == Direction.UP) return Block.box(6, 0, 6, 10, 6.5, 10);
        if (f == Direction.DOWN) return Block.box(6, 9.5, 6, 10, 16, 10);
        if (f == Direction.NORTH) return Block.box(6, 6, 9.5, 10, 10, 16);
        if (f == Direction.SOUTH) return Block.box(6, 6, 0, 10, 10, 6.5);
        if (f == Direction.WEST) return Block.box(9.5, 6, 6, 16, 10, 10);
        return Block.box(0, 6, 6, 6.5, 10, 10);
    }
}
