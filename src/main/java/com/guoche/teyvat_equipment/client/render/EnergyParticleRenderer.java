package com.guoche.teyvat_equipment.client.render;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import com.guoche.teyvat_equipment.entity.ElementalParticle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class EnergyParticleRenderer extends EntityRenderer<ElementalParticle> {
    private static final ResourceLocation TEXTURE = TeyvatEquipment.id("textures/entity/elemental_particle.png");
    private static final RenderType TYPE = RenderType.itemEntityTranslucentCull(TEXTURE);
    private static final float FRAME = 0.25F;

    public EnergyParticleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(ElementalParticle particle, float yaw, float partialTick, PoseStack poses,
                       MultiBufferSource buffers, int light) {
        poses.pushPose();
        poses.mulPose(entityRenderDispatcher.cameraOrientation());
        poses.mulPose(Axis.YP.rotationDegrees(180.0F));
        poses.scale(0.45F, 0.45F, 0.45F);
        float u = (particle.tickCount / 4 % 4) * FRAME;
        float v = FRAME;
        VertexConsumer vertices = buffers.getBuffer(TYPE);
        PoseStack.Pose pose = poses.last();
        vertex(vertices, pose, -0.5F, -0.5F, u, v + FRAME);
        vertex(vertices, pose, 0.5F, -0.5F, u + FRAME, v + FRAME);
        vertex(vertices, pose, 0.5F, 0.5F, u + FRAME, v);
        vertex(vertices, pose, -0.5F, 0.5F, u, v);
        poses.popPose();
        super.render(particle, yaw, partialTick, poses, buffers, light);
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, float x, float y, float u, float v) {
        vertices.vertex(pose.pose(), x, y, 0).color(150, 220, 255, 210).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(pose.normal(), 0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(ElementalParticle particle) {
        return TEXTURE;
    }
}
