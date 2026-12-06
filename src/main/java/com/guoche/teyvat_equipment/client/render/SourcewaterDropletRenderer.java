package com.guoche.teyvat_equipment.client.render;

import com.guoche.teyvat_equipment.entity.SourcewaterDroplet;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
public final class SourcewaterDropletRenderer extends EntityRenderer<SourcewaterDroplet> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("teyvat_equipment", "textures/entity/elemental_particle.png");
    private static final RenderType TYPE = RenderType.itemEntityTranslucentCull(TEXTURE);
    public SourcewaterDropletRenderer(EntityRendererProvider.Context context) { super(context); }
    @Override public void render(SourcewaterDroplet entity, float yaw, float partial, PoseStack poses, MultiBufferSource buffers, int light) {
        poses.pushPose(); poses.mulPose(entityRenderDispatcher.cameraOrientation()); poses.mulPose(Axis.YP.rotationDegrees(180.0F)); poses.scale(0.55F, 0.55F, 0.55F);
        int frame = 4 + (entity.tickCount / 4 % 4);
        float u = (frame % 4) * 0.25F, v = (frame / 4) * 0.25F;
        var consumer = buffers.getBuffer(TYPE); var pose = poses.last();
        vertex(consumer, pose, -0.5F, -0.5F, u, v + 0.25F);
        vertex(consumer, pose, 0.5F, -0.5F, u + 0.25F, v + 0.25F);
        vertex(consumer, pose, 0.5F, 0.5F, u + 0.25F, v);
        vertex(consumer, pose, -0.5F, 0.5F, u, v);
        poses.popPose(); super.render(entity, yaw, partial, poses, buffers, light);
    }
    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v) { consumer.vertex(pose.pose(), x, y, 0).color(25, 75, 235, 235).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(pose.normal(), 0, 1, 0).endVertex(); }
    @Override public ResourceLocation getTextureLocation(SourcewaterDroplet entity) { return TEXTURE; }
}
