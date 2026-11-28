package com.fstop.item;

import com.fstop.FStopMod;
import com.fstop.entity.ApertureCubeEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ApertureCubeItem extends Item {
    private final int cubeKind;

    public ApertureCubeItem(Properties properties) { this(properties, 0); }
    public ApertureCubeItem(Properties properties, int cubeKind) { super(properties); this.cubeKind = cubeKind; }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.isClientSide) {
            ApertureCubeEntity cube = new ApertureCubeEntity(FStopMod.APERTURE_CUBE_ENTITY, level);
            float yaw = context.getPlayer() != null ? context.getPlayer().getYRot() + 180.0f : 0.0f;
            cube.setPos(pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5);
            cube.setYRot(yaw);
            cube.setCubeKind(this.cubeKind);
            level.addFreshEntity(cube);
            if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, pos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.9f, 1.0f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Vec3 spawnPos = player.getEyePosition().add(player.getLookAngle().scale(2.0));
            ApertureCubeEntity cube = new ApertureCubeEntity(FStopMod.APERTURE_CUBE_ENTITY, level);
            cube.setPos(spawnPos.x, spawnPos.y - 0.4, spawnPos.z);
            cube.setYRot(player.getYRot() + 180.0f);
            cube.setCubeKind(this.cubeKind);
            level.addFreshEntity(cube);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            level.playSound(null, player.blockPosition(), SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.9f, 1.0f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
