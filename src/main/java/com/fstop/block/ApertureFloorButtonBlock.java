package com.fstop.block;

import com.fstop.block.entity.ApertureLogicBlockEntity;
import com.fstop.entity.ApertureCubeEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;

public class ApertureFloorButtonBlock extends Block implements EntityBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape SHAPE_UP = Block.box(0, 0, 0, 16, 8, 16);
    private static final VoxelShape SHAPE_DOWN = Block.box(0, 0, 0, 16, 3, 16);

    public ApertureFloorButtonBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ApertureLogicBlockEntity(pos, state);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(POWERED) ? SHAPE_DOWN : SHAPE_UP;
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, 4);
        }
    }

    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide) {
            checkPressed(level, pos, state);
        }
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        checkPressed(level, pos, state);
        level.scheduleTick(pos, this, 4);
    }

    private void checkPressed(Level level, BlockPos pos, BlockState state) {
        AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 0.9, pos.getZ() + 1);
        List<Entity> list = level.getEntitiesOfClass(Entity.class, box, e -> (e instanceof LivingEntity || e instanceof ApertureCubeEntity) && !e.isSpectator());
        boolean hasWeight = !list.isEmpty();
        boolean cur = state.getValue(POWERED);
        if (hasWeight != cur) {
            level.setBlockAndUpdate(pos, state.setValue(POWERED, hasWeight));
            level.updateNeighborsAt(pos, this);
            level.playSound(null, pos, hasWeight ? SoundEvents.PISTON_CONTRACT : SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.7f, hasWeight ? 0.8f : 1.1f);
        }
    }

    public boolean isSignalSource(BlockState state) {
        return true;
    }

    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }
}
