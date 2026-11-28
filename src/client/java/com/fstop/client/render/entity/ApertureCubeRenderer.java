package com.fstop.client.render.entity;

import com.fstop.entity.ApertureCubeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ApertureCubeRenderer extends EntityRenderer<ApertureCubeEntity> {
    private static final ResourceLocation TEX = new ResourceLocation("fstop", "textures/item/aperture_cube.png");

    public ApertureCubeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    public void render(ApertureCubeEntity entity, float yaw, float partialTick, PoseStack ps, MultiBufferSource buf, int light) {
        ps.pushPose();
        float s = entity.getCubeScale();
        int kind = entity.getCubeKind();
        ps.scale(s, s, s);
        ps.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));

        // 1. Внутренний тёмный каркас (швы)
        DebugRenderer.renderFilledBox(ps, buf, -0.45, 0.02, -0.45, 0.45, 0.92, 0.45, 0.16f, 0.18f, 0.21f, 1.0f);

        // 2. Основные панели корпуса (0 = сталь, 1 = светло-серо-розовый, 2 = ретро-дерево 1970)
        float br = (kind == 2) ? 0.64f : (kind == 1 ? 0.84f : 0.76f);
        float bg = (kind == 2) ? 0.42f : (kind == 1 ? 0.80f : 0.79f);
        float bb = (kind == 2) ? 0.22f : (kind == 1 ? 0.83f : 0.84f);
        DebugRenderer.renderFilledBox(ps, buf, -0.46, 0.06, -0.40, 0.46, 0.88, 0.40, br, bg, bb, 1.0f);
        DebugRenderer.renderFilledBox(ps, buf, -0.40, 0.06, -0.46, 0.40, 0.88, 0.46, br, bg, bb, 1.0f);
        DebugRenderer.renderFilledBox(ps, buf, -0.40, 0.01, -0.40, 0.40, 0.93, 0.40, br, bg, bb, 1.0f);

        // 3. 8 угловых бамперов (белые для 0/1, латунные для ретро-куба 2)
        float cr = (kind == 2) ? 0.88f : 0.94f;
        float cg = (kind == 2) ? 0.72f : 0.95f;
        float cb = (kind == 2) ? 0.24f : 0.97f;
        double[] xs = {-0.49, 0.25};
        double[] ys = {0.00, 0.70};
        double[] zs = {-0.49, 0.25};
        for (double x : xs) {
            for (double y : ys) {
                for (double z : zs) {
                    DebugRenderer.renderFilledBox(ps, buf, x, y, z, x + 0.24, y + 0.24, z + 0.24, cr, cg, cb, 1.0f);
                }
            }
        }

        // 4. Центральные диски и фирменный акцент (оранжевый / розовое сердечко компаньона / ретро-медь)
        float ar = (kind == 1) ? 0.96f : (kind == 2 ? 0.90f : 0.95f);
        float ag = (kind == 1) ? 0.36f : (kind == 2 ? 0.48f : 0.46f);
        float ab = (kind == 1) ? 0.68f : (kind == 2 ? 0.14f : 0.10f);

        // Передний и задний центральные диски
        DebugRenderer.renderFilledBox(ps, buf, -0.17, 0.30, -0.48, 0.17, 0.64, 0.48, 0.22f, 0.24f, 0.28f, 1.0f);
        DebugRenderer.renderFilledBox(ps, buf, -0.12, 0.35, -0.49, 0.12, 0.59, 0.49, ar, ag, ab, 1.0f);
        // Левый и правый центральные диски
        DebugRenderer.renderFilledBox(ps, buf, -0.48, 0.30, -0.17, 0.48, 0.64, 0.17, 0.22f, 0.24f, 0.28f, 1.0f);
        DebugRenderer.renderFilledBox(ps, buf, -0.49, 0.35, -0.12, 0.49, 0.59, 0.12, ar, ag, ab, 1.0f);

        // Для Куба-компаньона добавляем розовые перемычки на рёбрах и выступ сердечка
        if (kind == 1) {
            DebugRenderer.renderFilledBox(ps, buf, -0.16, 0.42, -0.50, 0.16, 0.56, 0.50, 0.98f, 0.45f, 0.75f, 1.0f);
            DebugRenderer.renderFilledBox(ps, buf, -0.50, 0.42, -0.16, 0.50, 0.56, 0.16, 0.98f, 0.45f, 0.75f, 1.0f);
        }

        ps.popPose();
        super.render(entity, yaw, partialTick, ps, buf, light);
    }

    public ResourceLocation getTextureLocation(ApertureCubeEntity entity) {
        return TEX;
    }
}
