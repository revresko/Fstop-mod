package com.fstop.client.render.entity;

import com.fstop.entity.ApertureCubeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class ApertureCubeRenderer extends EntityRenderer {
    private static final ResourceLocation TEX = new ResourceLocation("fstop", "textures/block/aperture_cube.png");

    public ApertureCubeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    public ResourceLocation getTextureLocation(Entity entity) {
        return TEX;
    }

    private void quad(VertexConsumer vc, Matrix4f m4, Matrix3f m3, int light,
                      float x1, float y1, float z1, float x2, float y2, float z2,
                      float x3, float y3, float z3, float x4, float y4, float z4,
                      float nx, float ny, float nz) {
        vc.vertex(m4, x1, y1, z1).color(255, 255, 255, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(m3, nx, ny, nz).endVertex();
        vc.vertex(m4, x2, y2, z2).color(255, 255, 255, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(m3, nx, ny, nz).endVertex();
        vc.vertex(m4, x3, y3, z3).color(255, 255, 255, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(m3, nx, ny, nz).endVertex();
        vc.vertex(m4, x4, y4, z4).color(255, 255, 255, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(m3, nx, ny, nz).endVertex();
    }

    public void render(Entity rawEntity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light) {
        float scale = 1.0f;
        if (rawEntity instanceof ApertureCubeEntity cube) {
            scale = cube.getCubeScale();
        }
        float h = 0.475f * scale;

        poseStack.pushPose();
        poseStack.translate(0.0, h, 0.0);
        PoseStack.Pose last = poseStack.last();
        Matrix4f m4 = last.pose();
        Matrix3f m3 = last.normal();
        VertexConsumer vc = buffer.getBuffer(RenderType.entitySolid(TEX));

        quad(vc, m4, m3, light, -h, -h,  h,  h, -h,  h,  h,  h,  h, -h,  h,  h,  0,  0,  1);
        quad(vc, m4, m3, light,  h, -h, -h, -h, -h, -h, -h,  h, -h,  h,  h, -h,  0,  0, -1);
        quad(vc, m4, m3, light, -h, -h, -h, -h, -h,  h, -h,  h,  h, -h,  h, -h, -1,  0,  0);
        quad(vc, m4, m3, light,  h, -h,  h,  h, -h, -h,  h,  h, -h,  h,  h,  h,  1,  0,  0);
        quad(vc, m4, m3, light, -h,  h,  h,  h,  h,  h,  h,  h, -h, -h,  h, -h,  0,  1,  0);
        quad(vc, m4, m3, light, -h, -h, -h,  h, -h, -h,  h, -h,  h, -h, -h,  h,  0, -1,  0);

        poseStack.popPose();
        super.render(rawEntity, yaw, partialTick, poseStack, buffer, light);
    }
}
