package com.fstop.client;

import com.fstop.FStopMod;
import com.fstop.block.AperturePortalBlock;
import com.fstop.block.entity.ApertureLogicBlockEntity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.fstop.client.gui.ApertureElevatorScreen;
import com.fstop.client.gui.FStopConfigScreen;
import com.fstop.client.render.AperturePedestalRenderer;
import com.fstop.client.render.AperturePortalRenderer;
import com.fstop.block.ApertureWireAnchorBlock;
import com.fstop.client.render.entity.ApertureCubeRenderer;
import com.fstop.client.render.entity.PropBuildingRenderer;
import com.fstop.client.render.entity.ApertureMannequinRenderer;
import com.fstop.config.FStopConfig;
import com.fstop.item.CapturedPhotoItem;
import com.fstop.item.FStopCameraItem;
import com.fstop.network.FStopNetworking;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import org.lwjgl.glfw.GLFWScrollCallback;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class FStopClient implements ClientModInitializer {
    private static KeyMapping openConfigKey;
    private static boolean scrollHooked = false;
    private static GLFWScrollCallback prevScrollCallback = null;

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

    private void drawHologramBox(PoseStack ps, VertexConsumer vc, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        Matrix4f m = ps.last().pose();
        vc.vertex(m, x1, y1, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y1, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y2, z2).color(r, g, b, a).endVertex();

        vc.vertex(m, x2, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y2, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z1).color(r, g, b, a).endVertex();

        vc.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y1, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y2, z1).color(r, g, b, a).endVertex();

        vc.vertex(m, x2, y1, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).endVertex();

        vc.vertex(m, x1, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y2, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y2, z1).color(r, g, b, a).endVertex();

        vc.vertex(m, x1, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y1, z1).color(r, g, b, a).endVertex();
        vc.vertex(m, x2, y1, z2).color(r, g, b, a).endVertex();
        vc.vertex(m, x1, y1, z2).color(r, g, b, a).endVertex();
    }

    public void onInitializeClient() {
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.fstop.open_config",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            "category.fstop.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!scrollHooked && client.getWindow() != null) {
                scrollHooked = true;
                long win = client.getWindow().getWindow();
                prevScrollCallback = GLFW.glfwSetScrollCallback(win, (w, xoff, yoff) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player != null && mc.screen == null && mc.player.isShiftKeyDown() && yoff != 0) {
                        ItemStack held = mc.player.getMainHandItem();
                        if (!held.is(FStopMod.CAPTURED_PHOTO)) {
                            held = mc.player.getOffhandItem();
                        }
                        if (held.is(FStopMod.CAPTURED_PHOTO)) {
                            CompoundTag nbt = held.getTag();
                            if (nbt != null && nbt.getBoolean("CanScale")) {
                                FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                                buf.writeInt(yoff > 0 ? 1 : -1);
                                ClientPlayNetworking.send(FStopNetworking.SCROLL_SCALE_ID, buf);
                                return;
                            }
                        }
                    }
                    if (prevScrollCallback != null) {
                        prevScrollCallback.invoke(w, xoff, yoff);
                    }
                });
            }
            while (openConfigKey.consumeClick()) {
                client.setScreen(new FStopConfigScreen(client.screen));
            }
        });

        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.BLUE_PORTAL, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.ORANGE_PORTAL, RenderType.translucent());
        FStopMod.CLIENT_ELEVATOR_OPENER = pos -> Minecraft.getInstance().setScreen(new ApertureElevatorScreen(pos));
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_PEDESTAL, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_ELEVATOR_GLASS, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.PROP_LINKED_PORTAL_DOOR, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_ORANGE_FIELD, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_RED_FIELD, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_PURPLE_FIELD, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(FStopMod.APERTURE_AUTO_DOOR, RenderType.cutout());
        BlockEntityRenderers.register(FStopMod.PORTAL_BLOCK_ENTITY, AperturePortalRenderer::new);
        BlockEntityRenderers.register(FStopMod.PEDESTAL_BLOCK_ENTITY, AperturePedestalRenderer::new);
        EntityRendererRegistry.register(FStopMod.APERTURE_CUBE_ENTITY, ApertureCubeRenderer::new);
        EntityRendererRegistry.register(FStopMod.APERTURE_MANNEQUIN_ENTITY, ApertureMannequinRenderer::new);
        EntityRendererRegistry.register(FStopMod.PROP_BUILDING_ENTITY, PropBuildingRenderer::new);
        EntityRendererRegistry.register(FStopMod.NPC_ANDROID_ENTITY, ctx -> new net.minecraft.client.renderer.entity.LivingEntityRenderer(ctx, new net.minecraft.client.model.HumanoidModel(ctx.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)), 0.45f) {
            public net.minecraft.resources.ResourceLocation getTextureLocation(net.minecraft.world.entity.Entity e) { return new net.minecraft.resources.ResourceLocation("fstop", "textures/entity/npc_android.png"); }
            protected boolean shouldShowName(net.minecraft.world.entity.LivingEntity e) { return false; }
        });

        // Объёмные чёрные 3D-кабели (1 пиксель толщиной), привязанные точно к штырькам изоляторов
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;
            Vec3 cam = ctx.camera().getPosition();
            PoseStack ps = ctx.matrixStack();
            ps.pushPose();
            ps.translate(-cam.x, -cam.y, -cam.z);
            BlockPos pPos = mc.player.blockPosition();
            BlockPos.betweenClosedStream(pPos.offset(-28, -14, -28), pPos.offset(28, 14, 28)).forEach(scan -> {
                BlockState st1 = mc.level.getBlockState(scan);
                if (st1.getBlock() instanceof ApertureWireAnchorBlock && mc.level.getBlockEntity(scan) instanceof ApertureLogicBlockEntity be) {
                    Direction d1 = st1.getValue(ApertureWireAnchorBlock.FACING);
                    float x1 = scan.getX() + 0.5f - d1.getStepX() * 0.25f;
                    float y1 = scan.getY() + 0.5f - d1.getStepY() * 0.25f;
                    float z1 = scan.getZ() + 0.5f - d1.getStepZ() * 0.25f;
                    for (BlockPos target : be.getLinkedPositions()) {
                        BlockState st2 = mc.level.getBlockState(target);
                        if (scan.asLong() < target.asLong() && st2.getBlock() instanceof ApertureWireAnchorBlock) {
                            Direction d2 = st2.getValue(ApertureWireAnchorBlock.FACING);
                            float x2 = target.getX() + 0.5f - d2.getStepX() * 0.25f;
                            float y2 = target.getY() + 0.5f - d2.getStepY() * 0.25f;
                            float z2 = target.getZ() + 0.5f - d2.getStepZ() * 0.25f;
                            int segs = 14;
                            float r = 0.032f;
                            for (int i = 0; i != segs; i = i + 1) {
                                float t1 = (float) i / segs;
                                float t2 = (float) (i + 1) / segs;
                                float sag1 = 4.0f * t1 * (1.0f - t1) * 0.55f;
                                float sag2 = 4.0f * t2 * (1.0f - t2) * 0.55f;
                                double ax = x1 + (x2 - x1) * t1, ay = y1 + (y2 - y1) * t1 - sag1, az = z1 + (z2 - z1) * t1;
                                double bx = x1 + (x2 - x1) * t2, by = y1 + (y2 - y1) * t2 - sag2, bz = z1 + (z2 - z1) * t2;
                                DebugRenderer.renderFilledBox(ps, ctx.consumers(),
                                    Math.min(ax, bx) - r, Math.min(ay, by) - r, Math.min(az, bz) - r,
                                    Math.max(ax, bx) + r, Math.max(ay, by) + r, Math.max(az, bz) + r,
                                    0.07f, 0.08f, 0.10f, 1.0f);
                            }
                        }
                    }
                }
            });
            ps.popPose();
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;
            Vec3 cam = ctx.camera().getPosition();
            PoseStack ps = ctx.matrixStack();
            ps.pushPose();
            ps.translate(-cam.x, -cam.y, -cam.z);
            VertexConsumer lines = ctx.consumers().getBuffer(RenderType.lines());
            org.joml.Matrix4f mat = ps.last().pose();
            BlockPos pPos = mc.player.blockPosition();
            BlockPos.betweenClosedStream(pPos.offset(-28, -14, -28), pPos.offset(28, 14, 28)).forEach(scan -> {
                if (mc.level.getBlockState(scan).getBlock() instanceof ApertureWireAnchorBlock && mc.level.getBlockEntity(scan) instanceof ApertureLogicBlockEntity be) {
                    for (BlockPos target : be.getLinkedPositions()) {
                        if (scan.asLong() < target.asLong() && mc.level.getBlockState(target).getBlock() instanceof ApertureWireAnchorBlock) {
                            float x1 = scan.getX() + 0.5f, y1 = scan.getY() + 0.5f, z1 = scan.getZ() + 0.5f;
                            float x2 = target.getX() + 0.5f, y2 = target.getY() + 0.5f, z2 = target.getZ() + 0.5f;
                            int segs = 12;
                            for (int i = 0; i != segs; i = i + 1) {
                                float t1 = (float) i / segs;
                                float t2 = (float) (i + 1) / segs;
                                float sag1 = 4.0f * t1 * (1.0f - t1) * 0.65f;
                                float sag2 = 4.0f * t2 * (1.0f - t2) * 0.65f;
                                lines.vertex(mat, x1 + (x2 - x1) * t1, y1 + (y2 - y1) * t1 - sag1, z1 + (z2 - z1) * t1).color(0.08f, 0.09f, 0.11f, 1.0f).normal(0, 1, 0).endVertex();
                                lines.vertex(mat, x1 + (x2 - x1) * t2, y1 + (y2 - y1) * t2 - sag2, z1 + (z2 - z1) * t2).color(0.08f, 0.09f, 0.11f, 1.0f).normal(0, 1, 0).endVertex();
                            }
                        }
                    }
                }
            });
            ps.popPose();
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;

            // Рыжие аутлайны и линии соединений, когда в руке Мультитул Aperture
            if (mc.player.getMainHandItem().is(FStopMod.APERTURE_WRENCH) || mc.player.getOffhandItem().is(FStopMod.APERTURE_WRENCH)) {
                Vec3 cam = ctx.camera().getPosition();
                PoseStack ps = ctx.matrixStack();
                ps.pushPose();
                ps.translate(-cam.x, -cam.y, -cam.z);
                VertexConsumer lines = ctx.consumers().getBuffer(RenderType.lines());
                BlockPos pPos = mc.player.blockPosition();
                BlockPos.betweenClosedStream(pPos.offset(-24, -12, -24), pPos.offset(24, 12, 24)).forEach(scan -> {
                    if (!(mc.level.getBlockState(scan).getBlock() instanceof ApertureWireAnchorBlock) && mc.level.getBlockEntity(scan) instanceof ApertureLogicBlockEntity be && !be.getLinkedPositions().isEmpty()) {
                        LevelRenderer.renderLineBox(ps, lines, scan.getX(), scan.getY(), scan.getZ(), scan.getX() + 1, scan.getY() + 1, scan.getZ() + 1, 1.0f, 0.48f, 0.1f, 0.95f);
                        for (BlockPos target : be.getLinkedPositions()) {
                            LevelRenderer.renderLineBox(ps, lines, target.getX(), target.getY(), target.getZ(), target.getX() + 1, target.getY() + 2, target.getZ() + 1, 1.0f, 0.48f, 0.1f, 0.95f);
                            org.joml.Matrix4f mat = ps.last().pose();
                            lines.vertex(mat, scan.getX() + 0.5f, scan.getY() + 0.5f, scan.getZ() + 0.5f).color(1.0f, 0.48f, 0.1f, 1.0f).normal(0, 1, 0).endVertex();
                            lines.vertex(mat, target.getX() + 0.5f, target.getY() + 1.0f, target.getZ() + 0.5f).color(1.0f, 0.48f, 0.1f, 1.0f).normal(0, 1, 0).endVertex();
                        }
                    }
                });
                ps.popPose();
            }
        });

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

            
            VertexConsumer lineConsumer = ctx.consumers().getBuffer(RenderType.lines());

            if (targetBlock instanceof AperturePortalBlock) {
                boolean valid = AperturePortalBlock.canPlacePortal(mc.level, placePos, face);
                float r = valid ? 0.15f : 0.95f;
                float g = valid ? 0.72f : 0.22f;
                float b = valid ? 1.0f : 0.22f;
                Direction dir = face.getAxis().isVertical() ? Direction.NORTH : face;
                for (BlockPos p : AperturePortalBlock.getStructurePositions(placePos, dir)) {
                    DebugRenderer.renderFilledBox(ps, ctx.consumers(), p.getX() + 0.01f, p.getY() + 0.01f, p.getZ() + 0.01f, p.getX() + 0.99f, p.getY() + 0.99f, p.getZ() + 0.99f, r, g, b, 0.28f);
                    LevelRenderer.renderLineBox(ps, lineConsumer, p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, r, g, b, 0.85f);
                }
            } else if (CapturedPhotoItem.isMultiBlock(held)) {
                BlockPos.betweenClosedStream(placePos.offset(-1, 0, -1), placePos.offset(1, 2, 1)).forEach(p -> {
                    boolean valid = mc.level.getBlockState(p).canBeReplaced();
                    float r = valid ? 0.15f : 0.95f;
                    float g = valid ? 0.75f : 0.22f;
                    float b = valid ? 1.0f : 0.22f;
                    DebugRenderer.renderFilledBox(ps, ctx.consumers(), p.getX() + 0.02f, p.getY() + 0.02f, p.getZ() + 0.02f, p.getX() + 0.98f, p.getY() + 0.98f, p.getZ() + 0.98f, r, g, b, 0.24f);
                });
            } else if (CapturedPhotoItem.getCapturedEntityType(held) == FStopMod.APERTURE_CUBE_ENTITY) {
                float sc = CapturedPhotoItem.getPreviewScale(held);
                float half = 0.475f * sc;
                double cx = placePos.getX() + 0.5;
                double cy = placePos.getY();
                double cz = placePos.getZ() + 0.5;
                DebugRenderer.renderFilledBox(ps, ctx.consumers(), cx - half, cy, cz - half, cx + half, cy + half * 2.0f, cz + half, 0.15f, 0.85f, 1.0f, 0.34f);
                LevelRenderer.renderLineBox(ps, lineConsumer, cx - half, cy, cz - half, cx + half, cy + half * 2.0f, cz + half, 0.2f, 0.95f, 1.0f, 0.95f);
            } else {
                boolean valid = mc.level.getBlockState(placePos).canBeReplaced();
                float r = valid ? 0.15f : 0.95f;
                float g = valid ? 0.75f : 0.22f;
                float b = valid ? 1.0f : 0.22f;
                DebugRenderer.renderFilledBox(ps, ctx.consumers(), placePos.getX() + 0.01f, placePos.getY() + 0.01f, placePos.getZ() + 0.01f, placePos.getX() + 0.99f, placePos.getY() + 0.99f, placePos.getZ() + 0.99f, r, g, b, 0.32f);
                LevelRenderer.renderLineBox(ps, lineConsumer, placePos.getX(), placePos.getY(), placePos.getZ(), placePos.getX() + 1, placePos.getY() + 1, placePos.getZ() + 1, r, g, b, 0.9f);
            }

            ps.popPose();
        });

        HudRenderCallback.EVENT.register((GuiGraphics graphics, float tickDelta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || mc.level == null) return;

            ItemStack main = mc.player.getMainHandItem();
            ItemStack off = mc.player.getOffhandItem();
            ItemStack camStack = main.is(FStopMod.FSTOP_CAMERA) ? main : (off.is(FStopMod.FSTOP_CAMERA) ? off : ItemStack.EMPTY);

            if (FStopConfig.INSTANCE.showCameraViewfinder && !camStack.isEmpty()) {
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
int maxRange = FStopCameraItem.getMaxRange(camStack);
graphics.drawString(mc.font, "APERTURE F-STOP // RANGE: " + maxRange + "M", m + 6, m + 6, 0xFFF07D1E, true);
graphics.drawString(mc.font, filmText, m + 6, m + 18, filmColor, true);
Vec3 eye = mc.player.getEyePosition();
Vec3 look = mc.player.getViewVector(1.0f);
Vec3 end = eye.add(look.scale(maxRange));
BlockHitResult bHit = mc.level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
double bDist = bHit.getType() != HitResult.Type.MISS ? bHit.getLocation().distanceToSqr(eye) : maxRange * maxRange;
AABB scanBox = mc.player.getBoundingBox().expandTowards(look.scale(maxRange)).inflate(1.0);
EntityHitResult eHit = ProjectileUtil.getEntityHitResult(mc.player, eye, end, scanBox, e -> !e.isSpectator() && e.isPickable(), bDist);
if (eHit != null) {
String targetName = "TARGET: " + eHit.getEntity().getDisplayName().getString();
graphics.drawString(mc.font, targetName, cx - mc.font.width(targetName) / 2, cy + box + 8, 0xFFE879F9, true);
} else if (bHit.getType() == HitResult.Type.BLOCK) {
BlockState bState = mc.level.getBlockState(bHit.getBlockPos());
if (!bState.isAir()) {
String targetName = "TARGET: " + bState.getBlock().getName().getString();
graphics.drawString(mc.font, targetName, cx - mc.font.width(targetName) / 2, cy + box + 8, 0xFF7DD3FC, true);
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
if (entityType == FStopMod.APERTURE_CUBE_ENTITY) {
graphics.pose().pushPose();
graphics.pose().translate(x, y, 0);
graphics.pose().scale(2.0f, 2.0f, 1.0f);
graphics.renderItem(new ItemStack(FStopMod.APERTURE_CUBE_ITEM), 0, 0);
graphics.pose().popPose();
} else if (entityType != null) {
try {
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
} catch (Exception ignored) {}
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
