package com.fstop.item;

import com.fstop.FStopMod;
import com.fstop.block.AperturePortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FStopCameraItem extends Item {
    public FStopCameraItem(Properties properties) {
        super(properties);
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

    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Level level = player.level();
        if (target instanceof Player || target instanceof EnderDragon || target instanceof WitherBoss) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Слишком мощный объект для плёнки!"), true);
            }
            return InteractionResult.FAIL;
        }

        ItemStack filmStack = findFilm(player);
        if (!player.getAbilities().instabuild && filmStack.isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Нет плёнки Aperture в инвентаре!"), true);
                level.playSound(null, target.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.4f);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            if (!player.getAbilities().instabuild) {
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

            Component entityName = target.getDisplayName();
            BlockPos pos = target.blockPosition();
            target.discard();

            if (!player.getInventory().add(photo)) {
                player.drop(photo, false);
            }

            level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.8f, 1.8f);
            ((ServerLevel) level).sendParticles(ParticleTypes.FLASH, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
            player.displayClientMessage(Component.literal("§a[F-Stop] Существо снято: ").append(entityName), true);
        }
        return InteractionResult.SUCCESS;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) == -1.0f || state.hasBlockEntity()) {
            if (!level.isClientSide && state.hasBlockEntity()) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Нельзя сфотографировать контейнер или механизм!"), true);
            }
            return InteractionResult.FAIL;
        }

        ItemStack filmStack = findFilm(player);
        if (!player.getAbilities().instabuild && filmStack.isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("§c[F-Stop] Нет плёнки Aperture в инвентаре!"), true);
                level.playSound(null, pos, SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.4f);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            if (!player.getAbilities().instabuild) {
                filmStack.shrink(1);
            }

            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            ItemStack photo = new ItemStack(FStopMod.CAPTURED_PHOTO);
            CompoundTag nbt = photo.getOrCreateTag();
            nbt.putString("CapturedBlock", blockId.toString());

            if (state.getBlock() instanceof AperturePortalBlock) {
                nbt.putInt("PortalLinkId", state.getValue(AperturePortalBlock.LINK_ID));
                AperturePortalBlock.removePortalStructure(level, pos, state);
            } else {
                nbt.put("CapturedState", NbtUtils.writeBlockState(state));
                level.removeBlock(pos, false);
            }

            if (!player.getInventory().add(photo)) {
player.drop(photo, false);
}
level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.8f, 1.8f);
((ServerLevel) level).sendParticles(ParticleTypes.FLASH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
player.displayClientMessage(Component.literal("§a[F-Stop] Снимок готов: ").append(state.getBlock().getName()), true);
}
return InteractionResult.SUCCESS;
}
}
