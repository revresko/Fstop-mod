package com.fstop.client.render;

import com.fstop.block.AperturePortalBlock;
import com.fstop.block.entity.AperturePortalBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AperturePortalRenderer implements BlockEntityRenderer {
    public AperturePortalRenderer(BlockEntityRendererProvider.Context ctx) {}

    public void render(BlockEntity rawBe, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        if (!(rawBe instanceof AperturePortalBlockEntity be)) return;
        Level level = be.getLevel();
        if (level == null) return;
        BlockPos dest = be.findLinkedDestination();
        if (dest == null) return;

        BlockState state = be.getBlockState();
        BlockState destState = level.getBlockState(dest);
        if (!(state.getBlock() instanceof AperturePortalBlock) || !(destState.getBlock() instanceof AperturePortalBlock)) return;

        Direction srcFacing = state.getValue(AperturePortalBlock.FACING);
        Direction dstFacing = destState.getValue(AperturePortalBlock.FACING);
        Direction srcRight = srcFacing.getClockWise();

        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();

        poseStack.pushPose();
        // Центрируем строго в плоскости экрана портала (глубина сплющена до 0.02f, чтобы ничего не выпирало!)
        poseStack.translate(0.5 + srcRight.getStepX() * 0.5, 1.5, 0.5 + srcRight.getStepZ() * 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-srcFacing.toYRot()));
        poseStack.translate(0, 0, -0.34);
        poseStack.scale(0.18f, 0.18f, 0.01f);
        poseStack.mulPose(Axis.YP.rotationDegrees(dstFacing.toYRot()));

        BlockPos camOrigin = dest.relative(dstFacing, 2).above(1);
        BlockPos.betweenClosedStream(camOrigin.offset(-3, -3, -3), camOrigin.offset(3, 3, 3)).forEach(scanPos -> {
            BlockState scanState = level.getBlockState(scanPos);
            if (!scanState.isAir() && !(scanState.getBlock() instanceof AperturePortalBlock)) {
                poseStack.pushPose();
                poseStack.translate(scanPos.getX() - camOrigin.getX(), scanPos.getY() - camOrigin.getY(), scanPos.getZ() - camOrigin.getZ());
                dispatcher.renderSingleBlock(scanState, poseStack, buffer, 15728880, overlay);
                poseStack.popPose();
            }
        });

        poseStack.popPose();
    }
}
