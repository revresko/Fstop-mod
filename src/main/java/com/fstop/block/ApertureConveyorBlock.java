package com.fstop.block;

import com.fstop.block.entity.ApertureLogicBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ApertureConveyorBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private final boolean isRamp;

    public ApertureConveyorBlock(Properties properties, boolean isRamp) {
        super(properties);
        this.isRamp = isRamp;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, true));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ApertureLogicBlockEntity(pos, state);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()).setValue(POWERED, true);
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide) level.scheduleTick(pos, this, 2);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!isRamp) return Block.box(0, 0, 0, 16, 6, 16);
        Direction f = state.getValue(FACING);
        if (f == Direction.NORTH) return Shapes.or(Block.box(0, 0, 8, 16, 8, 16), Block.box(0, 0, 0, 16, 16, 8));
        if (f == Direction.SOUTH) return Shapes.or(Block.box(0, 0, 0, 16, 8, 8), Block.box(0, 0, 8, 16, 16, 16));
        if (f == Direction.WEST) return Shapes.or(Block.box(8, 0, 0, 16, 8, 16), Block.box(0, 0, 0, 8, 16, 16));
        return Shapes.or(Block.box(0, 0, 0, 8, 8, 16), Block.box(8, 0, 0, 16, 16, 16));
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof ApertureLogicBlockEntity be) {
            boolean active;
            if (be.getLinkedPositions().isEmpty()) {
                active = !be.isDefaultOpenOrInverted();
            } else {
                boolean any = false;
                for (BlockPos src : be.getLinkedPositions()) {
                    BlockState s = level.getBlockState(src);
                    if (s.hasProperty(BlockStateProperties.POWERED) && s.getValue(BlockStateProperties.POWERED)) { any = true; break; }
                }
                active = be.isDefaultOpenOrInverted() ? !any : any;
            }
            if (state.getValue(POWERED) != active) {
                level.setBlockAndUpdate(pos, state.setValue(POWERED, active));
            }
        }

        if (state.getValue(POWERED)) {
            Direction f = state.getValue(FACING);
            AABB topBox = new AABB(pos.getX() - 0.05, pos.getY() + 0.2, pos.getZ() - 0.05, pos.getX() + 1.05, pos.getY() + 1.4, pos.getZ() + 1.05);
            for (Entity e : level.getEntitiesOfClass(Entity.class, topBox, e -> !e.isSpectator() && !e.isShiftKeyDown())) {
                double vy = isRamp ? 0.24 : e.getDeltaMovement().y;
                Vec3 move = new Vec3(f.getStepX() * 0.16, vy, f.getStepZ() * 0.16);
                e.setDeltaMovement(move);
                e.hurtMarked = true;
                e.fallDistance = 0.0f;
            }
        }
        level.scheduleTick(pos, this, 2);
    }
}
