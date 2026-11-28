package com.fstop.client.render.entity;

import com.fstop.entity.PropBuildingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class PropBuildingRenderer extends EntityRenderer<PropBuildingEntity> {
    private static final ResourceLocation TEX = new ResourceLocation("fstop", "textures/item/prop_building.png");

    public PropBuildingRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    public void render(PropBuildingEntity entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        float s = entity.getCubeScale();
        ps.scale(s, s, s);
        ps.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));

        // Каменный фундамент-цоколь и ступенька крыльца
        DebugRenderer.renderFilledBox(ps, buf, -0.78, 0.0, -0.68, 0.78, 0.14, 0.68, 0.34f, 0.37f, 0.42f, 1.0f);
        DebugRenderer.renderFilledBox(ps, buf, -0.36, 0.0, 0.68, 0.36, 0.09, 0.86, 0.45f, 0.48f, 0.54f, 1.0f);

        // Основные стены (тёплая штукатурка 1970-х) и угловые белые балки каркаса
        DebugRenderer.renderFilledBox(ps, buf, -0.72, 0.14, -0.62, 0.72, 1.28, 0.62, 0.86f, 0.78f, 0.54f, 1.0f);
        float[][] corners = {{-0.74f, -0.64f}, {0.66f, -0.64f}, {-0.74f, 0.56f}, {0.66f, 0.56f}};
        for (float[] c : corners) {
            DebugRenderer.renderFilledBox(ps, buf, c[0], 0.14, c[1], c[0] + 0.08, 1.28, c[1] + 0.08, 0.92f, 0.93f, 0.95f, 1.0f);
        }

        // Дверная рама и светящийся портальный вход
        DebugRenderer.renderFilledBox(ps, buf, -0.32, 0.14, 0.60, 0.32, 1.06, 0.66, 0.28f, 0.22f, 0.18f, 1.0f);
        DebugRenderer.renderFilledBox(ps, buf, -0.25, 0.14, 0.63, 0.25, 0.99, 0.67, 0.18f, 0.76f, 0.98f, 0.95f);

        // Боковые окна с рамами и тёплым светом внутри
        for (int side : new int[]{-1, 1}) {
            double wx = side * 0.73;
            DebugRenderer.renderFilledBox(ps, buf, wx - 0.02, 0.52, -0.24, wx + 0.02, 0.96, 0.24, 0.25f, 0.26f, 0.30f, 1.0f);
            DebugRenderer.renderFilledBox(ps, buf, wx - 0.025, 0.56, -0.20, wx + 0.025, 0.92, 0.20, 1.0f, 0.92f, 0.65f, 1.0f);
        }

        // Остроконечная черепичная крыша (5 ярусов) + дымоход
        for (int i = 0; i != 5; i++) {
            double inset = i * 0.14;
            double y1 = 1.28 + i * 0.13;
            float shade = 0.76f - i * 0.04f;
            DebugRenderer.renderFilledBox(ps, buf, -0.84 + inset, y1, -0.74 + inset, 0.84 - inset, y1 + 0.13, 0.74 - inset, shade, 0.22f, 0.18f, 1.0f);
        }
        DebugRenderer.renderFilledBox(ps, buf, 0.34, 1.45, -0.38, 0.50, 1.98, -0.22, 0.48f, 0.24f, 0.20f, 1.0f);

        // Индикатор канала связи (#0..#5) над дверью
        int pair = entity.getPairId();
        float r = (pair % 2 == 0) ? 0.92f : 0.22f;
        float g = (pair == 1 || pair == 4) ? 0.82f : 0.45f;
        float b = (pair >= 2) ? 0.95f : 0.15f;
        DebugRenderer.renderFilledBox(ps, buf, -0.12, 1.10, 0.63, 0.12, 1.20, 0.66, r, g, b, 1.0f);

        ps.popPose();
        super.render(entity, yaw, partialTick, ps, buf, light);
    }

    public ResourceLocation getTextureLocation(PropBuildingEntity entity) {
        return TEX;
    }
}
