package com.fstop.block;

import com.fstop.block.entity.ApertureLogicBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LinkedPortalDoorBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

    public LinkedPortalDoorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ApertureLogicBlockEntity(pos, state); }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        if (!ctx.getLevel().getBlockState(ctx.getClickedPos().above()).canBeReplaced()) return null;
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) level.setBlockAndUpdate(pos.above(), state);
    }

    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            if (level.getBlockState(pos.above()).is(this)) level.removeBlock(pos.above(), false);
            if (level.getBlockState(pos.below()).is(this)) level.removeBlock(pos.below(), false);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    public BlockPos getBasePos(Level level, BlockPos pos) { return level.getBlockState(pos.below()).is(this) ? pos.below() : pos; }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        return f.getAxis() == Direction.Axis.Z ? Block.box(0, 0, 6, 16, 16, 10) : Block.box(6, 0, 0, 10, 16, 16);
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }

    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof Player player)) return;
        long now = level.getGameTime();
        if (now - COOLDOWN.getOrDefault(player.getUUID(), 0L) <= 25) return;

        BlockPos base = getBasePos(level, pos);
        if (level.getBlockEntity(base) instanceof ApertureLogicBlockEntity be && !be.getLinkedPositions().isEmpty()) {
            BlockPos dest = be.getLinkedPositions().get(0);
            BlockState destSt = level.getBlockState(dest);
            if (destSt.getBlock() instanceof LinkedPortalDoorBlock) {
                COOLDOWN.put(player.getUUID(), now);
                Direction outF = destSt.getValue(FACING);
                BlockPos exit = dest.relative(outF);
                player.teleportTo((ServerLevel) level, exit.getX() + 0.5, exit.getY(), exit.getZ() + 0.5, Collections.emptySet(), outF.toYRot(), player.getXRot());
                level.playSound(null, exit, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.35f);
                ((ServerLevel) level).sendParticles(ParticleTypes.SOUL_FIRE_FLAME, exit.getX() + 0.5, exit.getY() + 0.8, exit.getZ() + 0.5, 14, 0.2, 0.4, 0.2, 0.02);
            }
        }
    }
}
