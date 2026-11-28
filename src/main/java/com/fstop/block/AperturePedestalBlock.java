package com.fstop.block;

import com.fstop.FStopMod;
import com.fstop.block.entity.AperturePedestalBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AperturePedestalBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 26, 14);

    public AperturePedestalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AperturePedestalBlockEntity(pos, state);
    }

    private boolean applyUpgradeToCamera(ItemStack camera, ItemStack module, Player player) {
        CompoundTag nbt = camera.getOrCreateTag();
        if (module.is(FStopMod.UPGRADE_SCALE)) {
            if (nbt.getBoolean("UpgScale")) {
                player.displayClientMessage(Component.literal("§e[Aperture] Модуль масштабирования уже установлен!"), true);
                return false;
            }
            nbt.putBoolean("UpgScale", true);
            player.displayClientMessage(Component.literal("§a[Aperture] Установлен модуль масштабирования F-Stop!"), true);
            return true;
        }
        if (module.is(FStopMod.UPGRADE_WIDE)) {
            if (nbt.getBoolean("UpgWide")) {
                player.displayClientMessage(Component.literal("§e[Aperture] Широкоугольный захват 3x3x3 уже установлен!"), true);
                return false;
            }
            nbt.putBoolean("UpgWide", true);
            player.displayClientMessage(Component.literal("§a[Aperture] Установлен широкоугольный захват (3x3x3)!"), true);
            return true;
        }
        int targetRange = 0;
        if (module.is(FStopMod.UPGRADE_RANGE_1)) targetRange = 10;
        if (module.is(FStopMod.UPGRADE_RANGE_2)) targetRange = 20;
        if (module.is(FStopMod.UPGRADE_RANGE_3)) targetRange = 30;
        if (targetRange > 0) {
            int cur = nbt.getInt("UpgRange");
            if (cur >= targetRange) {
                player.displayClientMessage(Component.literal("§e[Aperture] На камере уже стоит объектив " + cur + "м или лучше!"), true);
                return false;
            }
            nbt.putInt("UpgRange", targetRange);
            player.displayClientMessage(Component.literal("§a[Aperture] Установлен телеобъектив (" + targetRange + " блоков)!"), true);
            return true;
        }
        return false;
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof AperturePedestalBlockEntity be)) return InteractionResult.PASS;

        ItemStack held = player.getItemInHand(hand);
        ItemStack stored = be.getStoredItem();

        if (stored.isEmpty()) {
            if (held.is(FStopMod.FSTOP_CAMERA)) {
                if (!level.isClientSide) {
                    ItemStack toPlace = held.copy();
                    toPlace.setCount(1);
                    be.setStoredItem(toPlace);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.9f, 1.2f);
                    player.displayClientMessage(Component.literal("§b[Aperture] Камера помещена в витрину для модификации"), true);
                }
                return InteractionResult.SUCCESS;
            } else if (!held.isEmpty()) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.literal("§7[Aperture] Сначала поместите Камеру F-Stop в витрину!"), true);
                }
                return InteractionResult.FAIL;
            }
        } else {
            // Если в витрине стоит камера, а в руке модуль улучшения — устанавливаем апгрейд!
            if (stored.is(FStopMod.FSTOP_CAMERA) && !held.isEmpty()) {
                if (!level.isClientSide) {
                    if (applyUpgradeToCamera(stored, held, player)) {
                        be.setStoredItem(stored);
                        if (!player.getAbilities().instabuild) {
                            held.shrink(1);
                        }
level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7f, 1.5f);
}
}
return InteractionResult.SUCCESS;
}
if (!level.isClientSide) {
if (!player.getInventory().add(stored.copy())) {
player.drop(stored.copy(), false);
}
be.setStoredItem(ItemStack.EMPTY);
level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.9f, 1.2f);
player.displayClientMessage(Component.literal("§a[Aperture] Камера забрана из витрины"), true);
}
return InteractionResult.SUCCESS;
}
return InteractionResult.PASS;
}
public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
if (!state.is(newState.getBlock()) && !level.isClientSide) {
if (level.getBlockEntity(pos) instanceof AperturePedestalBlockEntity be && !be.getStoredItem().isEmpty()) {
Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, be.getStoredItem());
}
}
super.onRemove(state, level, pos, newState, isMoving);
}
}
