package com.fstop.client;

import com.fstop.FStopMod;
import com.fstop.block.AperturePortalBlock;
import com.fstop.client.gui.FStopConfigScreen;
import com.fstop.client.render.AperturePedestalRenderer; import com.fstop.client.render.AperturePortalRenderer;
import com.fstop.config.FStopConfig;
import com.fstop.item.CapturedPhotoItem;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class FStopClient implements ClientModInitializer {
    private static KeyMapping openConfigKey;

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
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.fstop.open_config",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            "category.fstop.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfigKey.consumeClick()) {
                client.setScreen(new FStopConfigScreen(client.screen));
            }
        });

        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.BLUE_PORTAL, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.ORANGE_PORTAL, RenderType.translucent()); BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_PEDESTAL, RenderType.translucent());
        BlockEntityRenderers.register(FStopMod.PORTAL_BLOCK_ENTITY, AperturePortalRenderer::new); BlockEntityRenderers.register(FStopMod.PEDESTAL_BLOCK_ENTITY, AperturePedestalRenderer::new);

        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            if (!FStopConfig.INSTANCE.showPlacementPreview) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;

            ItemStack held = mc.player.getMainHandItem();
            if (!held.is(FStopMod.CAPTURED_PHOTO) && !held.is(FStopMod.BLUE_PORTAL_ITEM) && !held.is(FStopMod.ORANGE_PORTAL_ITEM)) {
                held = mc.player.getOffhandItem();
            }
            if (!held.is(FStopMod.CAPTURED_PHOTO) && !held.is(FStopMod.BLUE_PORTAL_ITEM) && !held.is(FStopMod.ORANGE_PORTAL_ITEM)) return;

            if (!(mc.hitResult instanceof BlockHitResult bHit) || bHit.getType() != HitResult.Type.BLOCK) return;

            Direction face = bHit.getDirection();
            BlockPos placePos = bHit.getBlockPos().relative(face);
            Vec3 cam = ctx.camera().getPosition();
            PoseStack ps = ctx.matrixStack();

            Block targetBlock = Blocks.AIR;
            if (held.is(FStopMod.BLUE_PORTAL_ITEM)) targetBlock = FStopMod.BLUE_PORTAL;
            else if (held.is(FStopMod.ORANGE_PORTAL_ITEM)) targetBlock = FStopMod.ORANGE_PORTAL;
            else targetBlock = CapturedPhotoItem.getCapturedBlock(held);

            ps.pushPose();
            ps.translate(-cam.x, -cam.y, -cam.z);

            if (targetBlock instanceof AperturePortalBlock) {
                boolean valid = AperturePortalBlock.canPlacePortal(mc.level, placePos, face);
                float r = valid ? 0.2f : 1.0f;
                float g = valid ? 0.9f : 0.2f;
                float b = valid ? 1.0f : 0.2f;
                Direction dir = face.getAxis().isVertical() ? Direction.NORTH : face;
                for (BlockPos p : AperturePortalBlock.getStructurePositions(placePos, dir)) {
                    LevelRenderer.renderLineBox(ps, ctx.consumers().getBuffer(RenderType.lines()),
                        p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, r, g, b, 0.85f);
                }
            } else {
                boolean valid = mc.level.getBlockState(placePos).canBeReplaced();
                float r = valid ? 0.3f : 1.0f;
                float g = valid ? 1.0f : 0.2f;
                float b = valid ? 0.4f : 0.2f;
                LevelRenderer.renderLineBox(ps, ctx.consumers().getBuffer(RenderType.lines()),
                    placePos.getX(), placePos.getY(), placePos.getZ(), placePos.getX() + 1, placePos.getY() + 1, placePos.getZ() + 1, r, g, b, 0.85f);
            }

            ps.popPose();
        });

        HudRenderCallback.EVENT.register((GuiGraphics graphics, float tickDelta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || mc.level == null) return;

            ItemStack main = mc.player.getMainHandItem();
            ItemStack off = mc.player.getOffhandItem();

            if (FStopConfig.INSTANCE.showCameraViewfinder && (main.is(FStopMod.FSTOP_CAMERA) || off.is(FStopMod.FSTOP_CAMERA))) {
                int w = mc.getWindow().getGuiScaledWidth();
                int h = mc.getWindow().getGuiScaledHeight();
                int m = 18;
                int len = 24;
                int colFrame = 0xCCF07D1E;
                int colBlue = 0xCC5FB9EB;

                graphics.fill(m, m, m + len, m + 2, colFrame);
                graphics.fill(m, m, m + 2, m + len, colFrame);

                graphics.fill(w - m - len, m, w - m, m + 2, colBlue);
                graphics.fill(w - m - 2, m, w - m, m + len, colBlue);

                graphics.fill(m, h - m - 2, m + len, h - m, colBlue);
                graphics.fill(m, h - m - len, m + 2, h - m, colBlue);

                graphics.fill(w - m - len, h - m - 2, w - m, h - m, colFrame);
                graphics.fill(w - m - 2, h - m - len, w - m, h - m, colFrame);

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

                int filmCount = countFilm(mc);
                boolean creative = mc.player.getAbilities().instabuild || !FStopConfig.INSTANCE.requireFilmInSurvival;
                String filmText = creative ? "FILM: INF" : (filmCount > 0 ? "FILM: " + filmCount + " READY" : "NO FILM!");
                int filmColor = (creative || filmCount > 0) ? 0xFF5FB9EB : 0xFFFF4444;

                graphics.drawString(mc.font, "APERTURE F-STOP // OPTICS", m + 6, m + 6, 0xFFF07D1E, true);
                graphics.drawString(mc.font, filmText, m + 6, m + 18, filmColor, true);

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
