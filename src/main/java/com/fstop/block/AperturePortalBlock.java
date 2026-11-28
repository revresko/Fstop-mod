package com.fstop.block;

import com.fstop.FStopMod;
import com.fstop.block.entity.AperturePortalBlockEntity;
import com.fstop.config.FStopConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AperturePortalBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty LINK_ID = IntegerProperty.create("link_id", 0, 64);
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 5);
    private final boolean isBlue;

    public AperturePortalBlock(Properties properties, boolean isBlue) {
        super(properties);
        this.isBlue = isBlue;
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(LINK_ID, 0)
            .setValue(PART, 0));
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (state.getValue(PART) == 0) {
            return new AperturePortalBlockEntity(pos, state);
        }
        return null;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LINK_ID, PART);
    }

    public boolean isBluePortal() {
        return isBlue;
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction face = ctx.getClickedFace();
        if (face.getAxis().isVertical()) {
            return null;
        }
        BlockPos basePos = ctx.getClickedPos();
        if (!canPlacePortal(ctx.getLevel(), basePos, face)) {
            return null;
        }
        return this.defaultBlockState().setValue(FACING, face);
    }

    public static List<BlockPos> getStructurePositions(BlockPos basePos, Direction facing) {
        Direction right = facing.getClockWise();
        List<BlockPos> list = new ArrayList<>();
        list.add(basePos);
        list.add(basePos.relative(right));
        list.add(basePos.above(1));
        list.add(basePos.above(1).relative(right));
        list.add(basePos.above(2));
        list.add(basePos.above(2).relative(right));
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

    public static boolean canPlacePortal(Level level, BlockPos basePos, Direction facing) {
        if (facing.getAxis().isVertical()) return false;
        Direction wallDir = facing.getOpposite();
        for (BlockPos p : getStructurePositions(basePos, facing)) {
            if (!level.getBlockState(p).canBeReplaced()) return false;
            if (FStopConfig.INSTANCE.portalsRequireWhitePanels) {
                BlockPos wallPos = p.relative(wallDir);
                if (!level.getBlockState(wallPos).is(FStopMod.APERTURE_WHITE_PANEL)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void placePortalStructure(Level level, BlockPos basePos, Direction facing, Block portalBlock, int linkId) {
        List<BlockPos> positions = getStructurePositions(basePos, facing);
        int idx = 0;
        for (BlockPos p : positions) {
            BlockState st = portalBlock.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(LINK_ID, linkId)
                .setValue(PART, idx);
            level.setBlockAndUpdate(p, st);
            idx = idx + 1;
        }
    }

    public static void removePortalStructure(Level level, BlockPos anyPos, BlockState state) {
        BlockPos base = getBasePos(anyPos, state);
        Direction facing = state.getValue(FACING);
        Block block = state.getBlock();
        for (BlockPos p : getStructurePositions(base, facing)) {
            if (level.getBlockState(p).is(block)) {
                level.removeBlock(p, false);
            }
        }
    }

    public static void setStructureLinkId(Level level, BlockPos anyPos, BlockState state, int linkId) {
        BlockPos base = getBasePos(anyPos, state);
        Direction facing = state.getValue(FACING);
        Block block = state.getBlock();
        for (BlockPos p : getStructurePositions(base, facing)) {
            BlockState cur = level.getBlockState(p);
            if (cur.is(block)) {
                level.setBlockAndUpdate(p, cur.setValue(LINK_ID, linkId));
            }
        }
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) {
            Direction facing = state.getValue(FACING);
            placePortalStructure(level, pos, facing, this, 0);
        }
    }

    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            removePortalStructure(level, pos, state);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        if (f == Direction.NORTH) return Block.box(0, 0, 11, 16, 16, 16);
        if (f == Direction.SOUTH) return Block.box(0, 0, 0, 16, 16, 5);
        if (f == Direction.WEST) return Block.box(11, 0, 0, 16, 16, 16);
        return Block.box(0, 0, 0, 5, 16, 16);
    }

    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || entity.isOnPortalCooldown()) return;

        int linkId = state.getValue(LINK_ID);
        if (linkId == 0) return;

        Block targetBlock = isBlue ? FStopMod.ORANGE_PORTAL : FStopMod.BLUE_PORTAL;
        Optional<BlockPos> found = BlockPos.betweenClosedStream(pos.offset(-64, -32, -64), pos.offset(64, 32, 64))
            .filter(p -> {
                BlockState s = level.getBlockState(p);
                return s.is(targetBlock) && s.getValue(LINK_ID) == linkId && s.getValue(PART) == 0;
            })
            .map(BlockPos::immutable)
            .findFirst();

        if (found.isPresent()) {
            BlockPos destBase = found.get();
            BlockState destState = level.getBlockState(destBase);
            Direction outDir = destState.getValue(FACING);
            Direction right = outDir.getClockWise();

            double tx = destBase.getX() + 0.5 + right.getStepX() * 0.5 + outDir.getStepX() * 0.85;
            double ty = destBase.getY() + 0.1;
            double tz = destBase.getZ() + 0.5 + right.getStepZ() * 0.5 + outDir.getStepZ() * 0.85;

            entity.setPortalCooldown(35);
            level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.8f, isBlue ? 1.3f : 0.9f);
            entity.setYRot(outDir.toYRot());
            entity.teleportTo(tx, ty, tz);
            level.playSound(null, destBase, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.8f, isBlue ? 0.9f : 1.3f);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.PORTAL, tx, ty + 1.0, tz, 25, 0.4, 0.8, 0.4, 0.1);
            }
        }
    }
}
