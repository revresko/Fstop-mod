package com.fstop.block;

import com.fstop.FStopMod;
import com.fstop.block.entity.ApertureLogicBlockEntity;
import com.fstop.entity.ApertureCubeEntity;
import com.fstop.entity.ApertureMannequinEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import java.util.List;

public class ApertureFieldBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public enum FieldSide implements StringRepresentable {
        LEFT("left"), RIGHT("right");
        private final String name;
        FieldSide(String n) { this.name = n; }
        public String getSerializedName() { return name; }
    }

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final EnumProperty<FieldSide> SIDE = EnumProperty.create("side", FieldSide.class);
    private final int fieldType;

    public ApertureFieldBlock(Properties properties, int fieldType) {
        super(properties);
        this.fieldType = fieldType;
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(ACTIVE, true)
            .setValue(SIDE, FieldSide.LEFT));
    }

    public int getFieldType() { return fieldType; }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE, SIDE);
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return getBasePos(null, pos, state).equals(pos) ? new ApertureLogicBlockEntity(pos, state) : null;
    }

    public static List<BlockPos> getStructurePositions(BlockPos basePos, Direction facing) {
        Direction right = facing.getClockWise();
        List<BlockPos> list = new ArrayList<>();
        for (int dy = 0; dy != 3; dy++) {
            list.add(basePos.above(dy));
            list.add(basePos.above(dy).relative(right));
        }
        return list;
    }

    public static BlockPos getBasePos(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        BlockPos cur = pos;
        if (state.getValue(SIDE) == FieldSide.RIGHT) {
            cur = cur.relative(facing.getCounterClockWise());
        }
        if (level != null) {
            while (level.getBlockState(cur.below()).is(state.getBlock())) {
                cur = cur.below();
            }
        }
        return cur;
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        BlockPos base = ctx.getClickedPos();
        for (BlockPos p : getStructurePositions(base, facing)) {
            if (!ctx.getLevel().getBlockState(p).canBeReplaced()) return null;
        }
        return this.defaultBlockState().setValue(FACING, facing).setValue(ACTIVE, true).setValue(SIDE, FieldSide.LEFT);
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) {
            Direction facing = state.getValue(FACING);
            Direction right = facing.getClockWise();
            for (int dy = 0; dy != 3; dy++) {
                level.setBlockAndUpdate(pos.above(dy), state.setValue(SIDE, FieldSide.LEFT));
                level.setBlockAndUpdate(pos.above(dy).relative(right), state.setValue(SIDE, FieldSide.RIGHT));
            }
            level.scheduleTick(pos, this, 4);
        }
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide && state.getValue(SIDE) == FieldSide.LEFT) {
            level.scheduleTick(pos, this, 4);
        }
    }

    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            BlockPos base = getBasePos(level, pos, state);
            for (BlockPos p : getStructurePositions(base, state.getValue(FACING))) {
                if (level.getBlockState(p).is(this)) level.removeBlock(p, false);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction f = state.getValue(FACING);
        if (f.getAxis() == Direction.Axis.Z) return Block.box(0, 0, 6, 16, 16, 10);
        return Block.box(6, 0, 0, 10, 16, 16);
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    private boolean isPhysicalPropItem(ItemStack s) {
        return !s.isEmpty() && !s.is(FStopMod.FSTOP_CAMERA) && !s.is(FStopMod.CAPTURED_PHOTO)
            && !s.is(FStopMod.APERTURE_FILM) && !s.is(FStopMod.APERTURE_WRENCH);
    }

    private boolean erasePhotos(Player player) {
        boolean cleared = false;
        for (int i = 0; i != player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(FStopMod.CAPTURED_PHOTO)) {
                player.getInventory().setItem(i, ItemStack.EMPTY);
                cleared = true;
            }
        }
        return cleared;
    }

    private boolean destroyPhysicalHeld(Player player) {
        boolean destroyed = false;
        if (isPhysicalPropItem(player.getMainHandItem())) {
            player.getInventory().setItem(player.getInventory().selected, ItemStack.EMPTY);
            destroyed = true;
        }
        if (isPhysicalPropItem(player.getOffhandItem())) {
            player.getInventory().offhand.set(0, ItemStack.EMPTY);
            destroyed = true;
        }
        return destroyed;
    }

    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !state.getValue(ACTIVE)) return;

        boolean wipesPhotos = (fieldType == 1 || fieldType == 3);
        boolean destroysPhysics = (fieldType == 2 || fieldType == 3);

        if (destroysPhysics && (entity instanceof ApertureCubeEntity || entity instanceof ApertureMannequinEntity || entity instanceof ItemEntity)) {
            ((ServerLevel) level).sendParticles(ParticleTypes.SMOKE, entity.getX(), entity.getY() + 0.5, entity.getZ(), 16, 0.25, 0.25, 0.25, 0.03);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.5f);
            entity.discard();
            return;
        }

        if (entity instanceof Player player) {
            boolean didPhotos = wipesPhotos && erasePhotos(player);
            boolean didPhys = destroysPhysics && destroyPhysicalHeld(player);
            if (didPhotos && didPhys) {
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.9f, 1.3f);
                player.displayClientMessage(Component.literal("§d[Фиолетовое поле] Кадры стёрты, а физический объект аннигилирован!"), true);
            } else if (didPhotos) {
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.5f);
                player.displayClientMessage(Component.literal("§6[Оранжевое поле] Отснятые кадры стёрты с плёнки!"), true);
            } else if (didPhys) {
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8f, 1.2f);
                player.displayClientMessage(Component.literal("§c[Красная решётка] Физический объект аннигилирован (кадры сохранены)!"), true);
            }
        }
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos base = getBasePos(level, pos, state);
        if (!base.equals(pos)) return;
        if (level.getBlockEntity(base) instanceof ApertureLogicBlockEntity be) {
            boolean shouldBeActive;
            if (be.getLinkedPositions().isEmpty()) {
                shouldBeActive = !be.isDefaultOpenOrInverted();
            } else {
                boolean anyPowered = false;
for (BlockPos src : be.getLinkedPositions()) {
BlockState s = level.getBlockState(src);
if (s.hasProperty(BlockStateProperties.POWERED) && s.getValue(BlockStateProperties.POWERED)) {
anyPowered = true;
break;
}
}
shouldBeActive = be.isDefaultOpenOrInverted() ? anyPowered : !anyPowered;
}
if (state.getValue(ACTIVE) != shouldBeActive) {
for (BlockPos p : getStructurePositions(base, state.getValue(FACING))) {
BlockState st = level.getBlockState(p);
if (st.is(this)) level.setBlockAndUpdate(p, st.setValue(ACTIVE, shouldBeActive));
}
level.playSound(null, base, shouldBeActive ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.5f, 1.5f);
}
}
level.scheduleTick(base, this, 4);
}
}
