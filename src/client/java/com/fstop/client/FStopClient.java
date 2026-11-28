package com.fstop.client;

import com.fstop.FStopMod;
import com.fstop.client.render.AperturePortalRenderer;
import com.fstop.item.CapturedPhotoItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class FStopClient implements ClientModInitializer {
    private int countFilm(Minecraft mc) {
        if (mc.player == null) return 0;
        int total = 0;
        if (mc.player.getOffhandItem().is(FStopMod.APERTURE_FILM)) {
            total = total + mc.player.getOffhandItem().getCount();
        }
        for (ItemStack s : mc.player.getInventory().items) {
            if (s.is(FStopMod.APERTURE_FILM)) {
                total = total + s.getCount();
            }
        }
        return total;
    }

    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.BLUE_PORTAL, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.ORANGE_PORTAL, RenderType.translucent());
        BlockEntityRenderers.register(FStopMod.PORTAL_BLOCK_ENTITY, AperturePortalRenderer::new);

        HudRenderCallback.EVENT.register((GuiGraphics graphics, float tickDelta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || mc.level == null) return;

            ItemStack main = mc.player.getMainHandItem();
            ItemStack off = mc.player.getOffhandItem();

            // 1. Видоискатель Камеры F-Stop (когда камера в руке)
            if (main.is(FStopMod.FSTOP_CAMERA) || off.is(FStopMod.FSTOP_CAMERA)) {
                int w = mc.getWindow().getGuiScaledWidth();
                int h = mc.getWindow().getGuiScaledHeight();
                int m = 18;
                int len = 24;
                int colFrame = 0xCCF07D1E;
                int colBlue = 0xCC5FB9EB;

                // Уголки видоискателя
                graphics.fill(m, m, m + len, m + 2, colFrame);
                graphics.fill(m, m, m + 2, m + len, colFrame);

                graphics.fill(w - m - len, m, w - m, m + 2, colBlue);
                graphics.fill(w - m - 2, m, w - m, m + len, colBlue);

                graphics.fill(m, h - m - 2, m + len, h - m, colBlue);
                graphics.fill(m, h - m - len, m + 2, h - m, colBlue);

                graphics.fill(w - m - len, h - m - 2, w - m, h - m, colFrame);
                graphics.fill(w - m - 2, h - m - len, w - m, h - m, colFrame);

                // Центральная рамка фокусировки
                int cx = w / 2;
                int cy = h / 2;
                int box = 28;
                graphics.fill(cx - box, cy - box, cx - box + 8, cy - box + 1, 0x99FFFFFF);
                graphics.fill(cx - box, cy - box, cx - box + 1, cy - box + 8, 0x99FFFFFF);
                graphics.fill(cx + box - 8, cy - box, cx + box, cy - box + 1, 0x99FFFFFF);
                graphics.fill(cx + box - 1, cy - box, cx + box, cy - box + 8, 0x99FFFFFF);
                graphics.fill(cx - box, cy + box - 1, cx - box + 8, cy + box, 0x99FFFFFF);
                graphics.fill(cx - box, cy + box - 8, cx - box + 1, cy + box, 0x99FFFFFF);
                graphics.fill(cx + box - 8, cy + box - 1, cx + box, cy + box, 0x99FFFFFF);
                graphics.fill(cx + box - 1, cy + box - 8, cx + box, cy + box, 0x99FFFFFF);

                // Индикатор плёнки и статус Aperture
                int filmCount = countFilm(mc);
                boolean creative = mc.player.getAbilities().instabuild;
                String filmText = creative ? "FILM: INF [CREATIVE]" : (filmCount > 0 ? "FILM: " + filmCount + " READY" : "NO FILM!");
                int filmColor = (creative || filmCount > 0) ? 0xFF5FB9EB : 0xFFFF4444;

                graphics.drawString(mc.font, "APERTURE F-STOP // OPTICS", m + 6, m + 6, 0xFFF07D1E, true);
                graphics.drawString(mc.font, filmText, m + 6, m + 18, filmColor, true);

                // Определение цели под прицелом
                HitResult hit = mc.hitResult;
                if (hit != null) {
                    if (hit.getType() == HitResult.Type.ENTITY && hit instanceof EntityHitResult eHit) {
                        String targetName = "TARGET: " + eHit.getEntity().getDisplayName().getString();
                        graphics.drawString(mc.font, targetName, cx - mc.font.width(targetName) / 2, cy + box + 8, 0xFFE879F9, true);
                    } else if (hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult bHit) {
                        BlockPos bPos = bHit.getBlockPos();
                        BlockState bState = mc.level.getBlockState(bPos);
                        if (!bState.isAir()) {
                            String targetName = "TARGET: " + bState.getBlock().getName().getString();
                            graphics.drawString(mc.font, targetName, cx - mc.font.width(targetName) / 2, cy + box + 8, 0xFF7DD3FC, true);
                        }
                    }
                }
                return;
            }

            // 2. Карточка Polaroid в углу экрана (когда в руке проявленный снимок)
            ItemStack held = main.is(FStopMod.CAPTURED_PHOTO) ? main : off;
            if (!held.is(FStopMod.CAPTURED_PHOTO)) return;

            EntityType entityType = CapturedPhotoItem.getCapturedEntityType(held);
            Block block = CapturedPhotoItem.getCapturedBlock(held);
            if (entityType == null && block == Blocks.AIR) return;

            int x = 14;
            int y = 14;
            graphics.fill(x - 4, y - 4, x + 36, y + 46, 0xEEEDEAE2);
            graphics.fill(x - 1, y - 1, x + 33, y + 33, 0xFF23262B);

            if (entityType != null) {
                Entity preview = entityType.create(mc.level);
                if (preview instanceof LivingEntity living) {
                    InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + 16, y + 30, 14, 0.4f, 0.0f, living);
                } else {
                    SpawnEggItem egg = SpawnEggItem.byId(entityType);
                    if (egg != null) {
                        graphics.pose().pushPose();
                        graphics.pose().translate(x, y, 0);
                        graphics.pose().scale(2.0f, 2.0f, 1.0f);
                        graphics.renderItem(new ItemStack(egg), 0, 0);
                        graphics.pose().popPose();
                    }
                }
            } else {
                graphics.pose().pushPose();
                graphics.pose().translate(x, y, 0);
                graphics.pose().scale(2.0f, 2.0f, 1.0f);
                graphics.renderItem(new ItemStack(block), 0, 0);
                graphics.pose().popPose();
            }

            graphics.fill(x, y + 37, x + 15, y + 40, 0xFFF07D1E);
            graphics.fill(x + 17, y + 37, x + 32, y + 40, 0xFF5FB9EB);
        });
    }
}
