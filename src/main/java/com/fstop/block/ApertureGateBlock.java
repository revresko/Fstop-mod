package com.fstop.block;

import com.fstop.block.entity.ApertureLogicBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import java.util.List;

public class ApertureGateBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 3);

    public ApertureGateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(OPEN, false)
            .setValue(PART, 0));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, PART);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == 0 ? new ApertureLogicBlockEntity(pos, state) : null;
    }

    public static List<BlockPos> getPositions(BlockPos basePos, Direction facing) {
        Direction right = facing.getClockWise();
        List<BlockPos> list = new ArrayList<>();
        list.add(basePos);
        list.add(basePos.relative(right));
        list.add(basePos.above(1));
        list.add(basePos.above(1).relative(right));
        return list;
    }

    public static BlockPos getBasePos(BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        Direction left = facing.getCounterClockWise();
        int part = state.getValue(PART);
        int col = part % 2;
        int row = part / 2;
        BlockPos res = pos.below(row);
        if (col == 1) res = res.relative(left);
        return res;
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        BlockPos base = ctx.getClickedPos();
        for (BlockPos p : getPositions(base, facing)) {
            if (!ctx.getLevel().getBlockState(p).canBeReplaced()) return null;
        }
        return this.defaultBlockState().setValue(FACING, facing).setValue(PART, 0);
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) {
            Direction facing = state.getValue(FACING);
            List<BlockPos> list = getPositions(pos, facing);
            for (int i = 0; i != list.size(); i = i + 1) {
                level.setBlockAndUpdate(list.get(i), state.setValue(PART, i));
            }
            level.scheduleTick(pos, this, 4);
        }
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide && state.getValue(PART) == 0) {
            level.scheduleTick(pos, this, 4);
        }
    }

    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            BlockPos base = getBasePos(pos, state);
            Direction facing = state.getValue(FACING);
            for (BlockPos p : getPositions(base, facing)) {
                if (level.getBlockState(p).is(this)) {
                    level.removeBlock(p, false);
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        if (f.getAxis() == Direction.Axis.Z) return Block.box(0, 0, 5.5, 16, 16, 10.5);
        return Block.box(5.5, 0, 0, 10.5, 16, 16);
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : getShape(state, level, pos, context);
    }

    public void setGateOpen(Level level, BlockPos anyPos, BlockState anyState, boolean open) {
        BlockPos base = getBasePos(anyPos, anyState);
        BlockState baseState = level.getBlockState(base);
        if (!baseState.is(this) || baseState.getValue(OPEN) == open) return;
        Direction facing = baseState.getValue(FACING);
        List<BlockPos> list = getPositions(base, facing);
        for (int i = 0; i != list.size(); i = i + 1) {
            BlockPos p = list.get(i);
            BlockState s = level.getBlockState(p);
            if (s.is(this)) {
                level.setBlockAndUpdate(p, s.setValue(OPEN, open));
            }
        }
        level.playSound(null, base, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.9f, 0.95f);
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(PART) != 0) return;
        if (level.getBlockEntity(pos) instanceof ApertureLogicBlockEntity be) {
            boolean shouldOpen;
            if (be.getLinkedPositions().isEmpty()) {
                AABB sensor = new AABB(pos.getX() - 2.5, pos.getY() - 0.5, pos.getZ() - 2.5, pos.getX() + 3.5, pos.getY() + 2.5, pos.getZ() + 3.5);
                boolean playerNear = !level.getEntitiesOfClass(Player.class, sensor, p -> !p.isSpectator()).isEmpty();
                shouldOpen = be.isDefaultOpenOrInverted() ? !playerNear : playerNear;
            } else {
                boolean anyActive = false;
                for (BlockPos src : be.getLinkedPositions()) {
                    BlockState srcState = level.getBlockState(src);
                    if (srcState.hasProperty(BlockStateProperties.POWERED) && srcState.getValue(BlockStateProperties.POWERED)) {
                        anyActive = true;
                        break;
                    }
                }
                shouldOpen = be.isDefaultOpenOrInverted() ? !anyActive : anyActive;
            }
            setGateOpen(level, pos, state, shouldOpen);
        }
        level.scheduleTick(pos, this, 4);
    }
}
