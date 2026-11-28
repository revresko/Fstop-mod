package com.fstop.block;

import com.fstop.FStopMod;
import com.fstop.block.entity.ApertureLogicBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ApertureElevatorPanelBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public ApertureElevatorPanelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction face = ctx.getClickedFace();
        if (face.getAxis().isVertical()) face = ctx.getHorizontalDirection().getOpposite();
        return this.defaultBlockState().setValue(FACING, face);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ApertureLogicBlockEntity(pos, state);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        if (f == Direction.NORTH) return Block.box(4, 2, 14, 12, 14, 16);
        if (f == Direction.SOUTH) return Block.box(4, 2, 0, 12, 14, 2);
        if (f == Direction.WEST) return Block.box(14, 2, 4, 16, 14, 12);
        return Block.box(0, 2, 4, 2, 14, 12);
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player.getItemInHand(hand).is(FStopMod.APERTURE_WRENCH)) return InteractionResult.PASS;
        if (level.isClientSide) {
            FStopMod.openElevatorGui(pos);
        }
        return InteractionResult.SUCCESS;
    }
}
