package com.fstop.item;

import net.minecraft.world.level.block.Block;

import com.fstop.block.ApertureButtonBlock;
import com.fstop.block.ApertureDoorBlock;
import com.fstop.block.ApertureElevatorPanelBlock;
import com.fstop.block.ApertureFloorButtonBlock;
import com.fstop.block.ApertureGateBlock;
import com.fstop.block.ApertureLeverBlock;
import com.fstop.block.AperturePuzzleBlock;
import com.fstop.block.LinkedPortalDoorBlock;

import com.fstop.FStopMod;
import com.fstop.block.AperturePortalBlock;
import com.fstop.block.ApertureWallBlock;
import com.fstop.config.FStopConfig;
import com.fstop.entity.ApertureCubeEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public class FStopCameraItem extends Item {
    public FStopCameraItem(Properties properties) {
        super(properties);
    }

    public static int getMaxRange(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt != null && nbt.getInt("UpgRange") > 0) {
            return nbt.getInt("UpgRange");
        }
        return 5;
    }

    public static boolean hasScaleUpgrade(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.getBoolean("UpgScale");
    }

    public static boolean hasWideUpgrade(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.getBoolean("UpgWide");
    }

    private ItemStack findFilm(Player player) {
        if (player.getOffhandItem().is(FStopMod.APERTURE_FILM)) {
            return player.getOffhandItem();
        }
        for (ItemStack s : player.getInventory().items) {
            if (s.is(FStopMod.APERTURE_FILM)) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    private boolean isFilmFree(Player player) {
        return player.getAbilities().instabuild || !FStopConfig.INSTANCE.requireFilmInSurvival;
    }

        private static boolean isTransparentGlass(BlockState s) {
        Block b = s.getBlock();
        String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath();
        return b instanceof net.minecraft.world.level.block.AbstractGlassBlock
            || b instanceof net.minecraft.world.level.block.IronBarsBlock
            || b == com.fstop.FStopMod.APERTURE_ELEVATOR_GLASS
            || id.contains("glass") || id.contains("pane");
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        double range = getMaxRange(stack);

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0f);
        Vec3 end = eye.add(look.scale(range));

        Vec3 rayStart = eye;
        BlockHitResult bHit = level.clip(new ClipContext(rayStart, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        int safety = 0;
        while (bHit.getType() == HitResult.Type.BLOCK && isTransparentGlass(level.getBlockState(bHit.getBlockPos())) && safety != 32) {
            safety = safety + 1;
            rayStart = bHit.getLocation().add(look.scale(0.12));
            if (rayStart.distanceToSqr(eye) >= range * range) {
                bHit = BlockHitResult.miss(end, net.minecraft.core.Direction.UP, BlockPos.containing(end));
                break;
            }
            bHit = level.clip(new ClipContext(rayStart, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        }

        double blockDist = bHit.getType() != HitResult.Type.MISS ? bHit.getLocation().distanceToSqr(eye) : range * range;

        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        EntityHitResult eHit = ProjectileUtil.getEntityHitResult(player, eye, end, box, e -> !e.isSpectator() && e.isPickable(), blockDist);

        if (eHit != null) {
            boolean ok = captureEntity(stack, player, eHit.getEntity(), level);
            return ok ? InteractionResultHolder.sidedSuccess(stack, level.isClientSide) : InteractionResultHolder.fail(stack);
        }

        if (bHit.getType() == HitResult.Type.BLOCK) {
            boolean ok = captureBlock(stack, player, bHit.getBlockPos(), level);
            return ok ? InteractionResultHolder.sidedSuccess(stack, level.isClientSide) : InteractionResultHolder.fail(stack);
        }

        return InteractionResultHolder.pass(stack);
    }

    private boolean captureEntity(ItemStack camera, Player player, Entity target, Level level) {
        if (target instanceof Player || target instanceof EnderDragon || target instanceof WitherBoss) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Слишком мощный объект для плёнки!"), true);
            }
            return false;
        }

        boolean isCube = target instanceof ApertureCubeEntity;
        if (!(target instanceof LivingEntity) && !isCube) {
            return false;
        }

        ItemStack filmStack = findFilm(player);
        if (!isFilmFree(player) && filmStack.isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Нет плёнки Aperture в инвентаре!"), true);
                level.playSound(null, target.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.4f);
            }
            return false;
        }

        if (!level.isClientSide) {
            if (!isFilmFree(player)) {
                filmStack.shrink(1);
            }

            ItemStack photo = new ItemStack(FStopMod.CAPTURED_PHOTO);
            CompoundTag nbt = photo.getOrCreateTag();
            ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
            nbt.putString("CapturedEntity", entityId.toString());

            CompoundTag entityData = new CompoundTag();
            target.saveWithoutId(entityData);
            entityData.remove("UUID");
            entityData.remove("Pos");
            nbt.put("EntityData", entityData);

            // Разрешаем менять размер колёсиком мыши, если на камере стоит модуль масштабирования
            if (isCube && hasScaleUpgrade(camera)) {
                nbt.putBoolean("CanScale", true);
                nbt.putFloat("FStopScaleFactor", 1.0f);
            }

            Component entityName = target.getDisplayName();
            BlockPos pos = target.blockPosition();
            target.discard();

            if (!player.getInventory().add(photo)) {
                player.drop(photo, false);
            }

            level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.8f, 1.8f);
            ((ServerLevel) level).sendParticles(ParticleTypes.FLASH, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
            player.displayClientMessage(Component.literal("§a[F-Stop] Объект снят: ").append(entityName), true);
        }
        return true;
    }

    private boolean canCaptureSingleBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        // Изменитель (4) и Отражатель (5) при фотографировании!
        if (state.getBlock() instanceof AperturePuzzleBlock pz && (pz.getPuzzleKind() == 4 || pz.getPuzzleKind() == 5)) {
            Player player = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 48.0, false);
            if (!level.isClientSide && player != null) {
                BlockPos oldPlayerPos = player.blockPosition();
                double tx = pos.getX() + 0.5;
                double ty = pos.getY();
                double tz = pos.getZ() + 0.5;
                if (pz.getPuzzleKind() == 4) {
                    // Изменитель: меняемся местами с блоком
                    level.removeBlock(pos, false);
                    if (level.getBlockState(oldPlayerPos).canBeReplaced()) {
                        level.setBlockAndUpdate(oldPlayerPos, state);
                    }
                    player.teleportTo((ServerLevel) level, tx, ty, tz, java.util.Collections.emptySet(), player.getYRot(), player.getXRot());
                    level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9f, 1.2f);
                    player.displayClientMessage(Component.literal("§a[Изменитель F-Stop] Обмен позициями выполнен!"), true);
                } else {
                    // Отражатель: перемещаемся прямо к объекту
                    player.teleportTo((ServerLevel) level, tx, ty + 0.9, tz, java.util.Collections.emptySet(), player.getYRot(), player.getXRot());
                    level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9f, 1.5f);
                    player.displayClientMessage(Component.literal("§d[Отражатель F-Stop] Перемещение к цели!"), true);
                }
            }
            return true;
        }
        if (state.isAir()) return false;
        if (isTransparentGlass(state) || state.getBlock() instanceof ApertureWallBlock) return false;
        if (state.getBlock() instanceof AperturePortalBlock) return false;
        if (state.getDestroySpeed(level, pos) == -1.0f) return false;
        if (state.hasBlockEntity()) return false;
        return true;
    }

    private boolean captureBlock(ItemStack camera, Player player, BlockPos pos, Level level) {
        BlockState state = level.getBlockState(pos);
        if (isTransparentGlass(state) || state.getBlock() instanceof ApertureWallBlock) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Защищённая конструкция Aperture Science!"), true);
                level.playSound(null, pos, SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.7f, 1.1f);
            }
            return false;
        }

        boolean isPortal = state.getBlock() instanceof AperturePortalBlock;
        if (state.isAir() || state.getDestroySpeed(level, pos) == -1.0f || (state.hasBlockEntity() && !isPortal)) {
            if (!level.isClientSide && state.hasBlockEntity() && !isPortal) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Нельзя сфотографировать контейнер или механизм!"), true);
            }
            return false;
        }

        ItemStack filmStack = findFilm(player);
        if (!isFilmFree(player) && filmStack.isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Нет плёнки Aperture в инвентаре!"), true);
                level.playSound(null, pos, SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.4f);
            }
            return false;
        }

        if (!level.isClientSide) {
            if (!isFilmFree(player)) {
                filmStack.shrink(1);
            }

            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            ItemStack photo = new ItemStack(FStopMod.CAPTURED_PHOTO);
            CompoundTag nbt = photo.getOrCreateTag();
            nbt.putString("CapturedBlock", blockId.toString());

            if (isPortal) {
                nbt.putInt("PortalLinkId", state.getValue(AperturePortalBlock.LINK_ID));
                AperturePortalBlock.removePortalStructure(level, pos, state);
            } else if (hasWideUpgrade(camera)) {
                ListTag multiList = new ListTag();
                BlockPos.betweenClosedStream(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)).forEach(p -> {
                    if (canCaptureSingleBlock(level, p)) {
                        CompoundTag entry = new CompoundTag();
                        entry.putInt("dx", p.getX() - pos.getX());
entry.putInt("dy", p.getY() - pos.getY());
entry.putInt("dz", p.getZ() - pos.getZ());
entry.put("State", NbtUtils.writeBlockState(level.getBlockState(p)));
multiList.add(entry);
level.removeBlock(p, false);
}
});
nbt.put("MultiBlocks", multiList);
} else {
nbt.put("CapturedState", NbtUtils.writeBlockState(state));
level.removeBlock(pos, false);
}
if (!player.getInventory().add(photo)) {
player.drop(photo, false);
}
level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.8f, 1.8f);
((ServerLevel) level).sendParticles(ParticleTypes.FLASH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
String extra = (!isPortal && hasWideUpgrade(camera)) ? " (Широкий захват 3x3x3)" : "";
player.displayClientMessage(Component.literal("§a[F-Stop] Снимок готов: ").append(state.getBlock().getName()).append(extra), true);
}
return true;
}
public void appendHoverText(ItemStack stack, Level level, List tooltip, TooltipFlag flag) {
tooltip.add(Component.literal("Дальность съёмки: " + getMaxRange(stack) + " блоков").withStyle(ChatFormatting.AQUA));
if (hasScaleUpgrade(stack)) {
tooltip.add(Component.literal("• Модуль масштабирования (Shift + Колёсико)").withStyle(ChatFormatting.GREEN));
}
if (hasWideUpgrade(stack)) {
tooltip.add(Component.literal("• Широкоугольный захват 3x3x3 [АКТИВЕН]").withStyle(ChatFormatting.GOLD));
}
tooltip.add(Component.literal("Улучшения ставятся через Витрину Aperture").withStyle(ChatFormatting.DARK_GRAY));
}
}
