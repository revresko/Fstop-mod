package com.fstop.client.render.entity;

import com.fstop.entity.ApertureMannequinEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class ApertureMannequinRenderer extends LivingEntityRenderer<ApertureMannequinEntity, HumanoidModel<ApertureMannequinEntity>> {
    private static final ResourceLocation TEX = new ResourceLocation("fstop", "textures/entity/aperture_mannequin.png");

    public static class MannequinModel extends HumanoidModel<ApertureMannequinEntity> {
        public MannequinModel(ModelPart root) {
            super(root);
        }

        public void setupAnim(ApertureMannequinEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.head.xRot = 0.0f; this.head.yRot = 0.0f; this.head.zRot = 0.0f;
            this.rightArm.xRot = 0.0f; this.rightArm.yRot = 0.0f; this.rightArm.zRot = 0.06f;
            this.leftArm.xRot = 0.0f; this.leftArm.yRot = 0.0f; this.leftArm.zRot = -0.06f;
            this.rightLeg.xRot = 0.0f; this.rightLeg.zRot = 0.0f;
            this.leftLeg.xRot = 0.0f; this.leftLeg.zRot = 0.0f;

            int pose = entity.getMannequinPose();
            if (pose == 1) { // Приветствие
                this.rightArm.xRot = -2.65f; this.rightArm.zRot = 0.28f; this.head.zRot = 0.14f;
            } else if (pose == 2) { // Указатель вперёд
                this.rightArm.xRot = -1.55f; this.leftArm.xRot = 0.25f; this.head.xRot = -0.08f;
            } else if (pose == 3) { // Тестовый бег
                this.rightArm.xRot = -0.95f; this.leftArm.xRot = 0.85f;
                this.rightLeg.xRot = 0.72f; this.leftLeg.xRot = -0.72f;
            } else if (pose == 4) { // Мыслитель
                this.rightArm.xRot = -1.85f; this.rightArm.yRot = -0.45f;
                this.leftArm.xRot = -0.65f; this.leftArm.yRot = 0.45f; this.head.xRot = 0.22f;
            } else if (pose == 5) { // Победа (обе руки вверх)
                this.rightArm.xRot = -2.85f; this.rightArm.zRot = 0.22f;
                this.leftArm.xRot = -2.85f; this.leftArm.zRot = -0.22f; this.head.xRot = -0.18f;
            } else if (pose == 6) { // Защита / Упор
                this.rightArm.xRot = -1.25f; this.rightArm.yRot = -0.55f;
                this.leftArm.xRot = -1.25f; this.leftArm.yRot = 0.55f;
                this.rightLeg.zRot = 0.14f; this.leftLeg.zRot = -0.14f;
            } else if (pose == 7) { // Поклон / Осмотр пола
                this.head.xRot = 0.45f; this.rightArm.xRot = 0.35f; this.leftArm.xRot = 0.35f;
            }
            this.hat.copyFrom(this.head);
        }
    }

    public ApertureMannequinRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new MannequinModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.45f);
        this.addLayer(new HumanoidArmorLayer<>(
            this,
            new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
            ctx.getModelManager()
        ));
    }

    public ResourceLocation getTextureLocation(ApertureMannequinEntity entity) { return TEX; }
    protected boolean shouldShowName(ApertureMannequinEntity entity) { return false; }
}
