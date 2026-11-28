package com.fstop.block;

import com.fstop.block.entity.ApertureLogicBlockEntity;
import com.fstop.FStopMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ApertureLeverBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public ApertureLeverBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction face = ctx.getClickedFace();
        if (face.getAxis().isVertical()) {
            face = ctx.getHorizontalDirection().getOpposite();
        }
        return this.defaultBlockState().setValue(FACING, face);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ApertureLogicBlockEntity(pos, state);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        if (f == Direction.NORTH) return Block.box(5, 3, 12, 11, 13, 16);
        if (f == Direction.SOUTH) return Block.box(5, 3, 0, 11, 13, 4);
        if (f == Direction.WEST) return Block.box(12, 3, 5, 16, 13, 11);
        return Block.box(0, 3, 5, 4, 13, 11);
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player.getItemInHand(hand).is(FStopMod.APERTURE_WRENCH)) return InteractionResult.PASS;
        boolean next = !state.getValue(POWERED);
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(POWERED, next));
            level.updateNeighborsAt(pos, this);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.8f, next ? 1.1f : 0.8f);
            player.displayClientMessage(Component.literal(next ? "§a[Aperture] Рубильник: ВКЛ" : "§c[Aperture] Рубильник: ВЫКЛ"), true);
        }
        return InteractionResult.SUCCESS;
    }

    public boolean isSignalSource(BlockState state) {
        return true;
    }

    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }
}
