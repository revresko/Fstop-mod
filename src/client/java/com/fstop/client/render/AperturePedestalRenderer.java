package com.fstop.client.render;

import com.fstop.block.entity.AperturePedestalBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AperturePedestalRenderer implements BlockEntityRenderer {
    public AperturePedestalRenderer(BlockEntityRendererProvider.Context ctx) {}

    public void render(BlockEntity rawBe, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        if (!(rawBe instanceof AperturePedestalBlockEntity be)) return;
        ItemStack stack = be.getStoredItem();
        if (stack.isEmpty() || be.getLevel() == null) return;

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        float time = (be.getLevel().getGameTime() + partialTick);
        float bob = (float) Math.sin(time * 0.08f) * 0.035f;
        float spin = (time * 1.5f) % 360.0f;

        poseStack.pushPose();
        // Центрируем строго внутри светящегося стеклянного куба (высота y = 1.28)
        poseStack.translate(0.5, 1.28 + bob, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.scale(0.85f, 0.85f, 0.85f);
        itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, 15728880, overlay, poseStack, buffer, be.getLevel(), 0);
        poseStack.popPose();
    }
}
