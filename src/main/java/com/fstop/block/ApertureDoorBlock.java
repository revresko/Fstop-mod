package com.fstop.block;

import com.fstop.block.entity.ApertureLogicBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ApertureDoorBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private final boolean isAutomatic;

    public ApertureDoorBlock(Properties properties, boolean isAutomatic) {
        super(properties);
        this.isAutomatic = isAutomatic;
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(OPEN, false)
            .setValue(HALF, DoubleBlockHalf.LOWER));
    }

    public boolean isAutomaticDoor() {
        return isAutomatic;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, HALF);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ApertureLogicBlockEntity(pos, state);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        if (!ctx.getLevel().getBlockState(pos.above()).canBeReplaced()) return null;
        return this.defaultBlockState()
            .setValue(FACING, ctx.getHorizontalDirection().getOpposite())
            .setValue(HALF, DoubleBlockHalf.LOWER);
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER));
            level.scheduleTick(pos, this, 4);
        }
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide && state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            level.scheduleTick(pos, this, 4);
        }
    }

    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            if (level.getBlockState(pos.above()).is(this)) level.removeBlock(pos.above(), false);
            if (level.getBlockState(pos.below()).is(this)) level.removeBlock(pos.below(), false);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        boolean open = state.getValue(OPEN);
        if (open) {
            if (isAutomatic) {
                if (f.getAxis() == Direction.Axis.Z) {
                    return Shapes.or(Block.box(0, 0, 5, 3, 16, 11), Block.box(13, 0, 5, 16, 16, 11));
                }
                return Shapes.or(Block.box(5, 0, 0, 11, 16, 3), Block.box(5, 0, 13, 11, 16, 16));
            } else {
                // Распахнутая на 90 градусов дверь у петли
                if (f == Direction.NORTH) return Block.box(0, 0, 0, 3, 16, 16);
                if (f == Direction.SOUTH) return Block.box(13, 0, 0, 16, 16, 16);
                if (f == Direction.WEST) return Block.box(0, 0, 13, 16, 16, 16);
                return Block.box(0, 0, 0, 16, 16, 3);
            }
        }
        if (f.getAxis() == Direction.Axis.Z) return Block.box(0, 0, 6, 16, 16, 10);
        return Block.box(6, 0, 0, 10, 16, 16);
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : getShape(state, level, pos, context);
    }

    public BlockPos getBaseDoorPos(Level level, BlockPos pos) {
        if (level.getBlockState(pos.below()).is(this)) return pos.below();
        return pos;
    }

    public void setDoorOpen(Level level, BlockPos anyPos, boolean open) {
        BlockPos base = getBaseDoorPos(level, anyPos);
        BlockState s1 = level.getBlockState(base);
        if (s1.is(this) && s1.getValue(OPEN) != open) {
            level.setBlockAndUpdate(base, s1.setValue(OPEN, open).setValue(HALF, DoubleBlockHalf.LOWER));
            BlockState s2 = level.getBlockState(base.above());
            if (s2.is(this)) {
                level.setBlockAndUpdate(base.above(), s2.setValue(OPEN, open).setValue(HALF, DoubleBlockHalf.UPPER));
            }
            level.playSound(null, base, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.8f, 1.15f);
        }
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (isAutomatic) return InteractionResult.PASS;

        BlockPos base = getBaseDoorPos(level, pos);
        if (level.getBlockEntity(base) instanceof ApertureLogicBlockEntity be && be.isLocked()) {
            if (!level.isClientSide) {
                level.playSound(null, base, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.8f, 1.2f);
                player.displayClientMessage(Component.literal("§c[Aperture] Дверь заперта! (Разблокируется Мультитулом)"), true);
            }
            return InteractionResult.SUCCESS;
        }

        if (!level.isClientSide) {
            setDoorOpen(level, base, !state.getValue(OPEN));
        }
        return InteractionResult.SUCCESS;
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isAutomatic) return;
        BlockPos base = getBaseDoorPos(level, pos);
        if (!base.equals(pos)) return;

        if (level.getBlockEntity(base) instanceof ApertureLogicBlockEntity be) {
            boolean shouldOpen;
            if (be.getLinkedPositions().isEmpty()) {
                AABB sensor = new AABB(base.getX() - 2.2, base.getY() - 0.5, base.getZ() - 2.2, base.getX() + 3.2, base.getY() + 2.5, base.getZ() + 3.2);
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
            setDoorOpen(level, base, shouldOpen);
        }
        level.scheduleTick(base, this, 4);
    }
}
