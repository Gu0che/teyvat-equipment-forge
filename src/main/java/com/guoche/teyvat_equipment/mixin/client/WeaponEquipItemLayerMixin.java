package com.guoche.teyvat_equipment.mixin.client;

import com.guoche.teyvat_equipment.client.animation.WeaponEquipAnimation;
import com.guoche.teyvat_equipment.client.animation.SwordPresentation;
import com.guoche.teyvat_equipment.client.animation.ClaymorePresentation;
import com.guoche.teyvat_equipment.client.animation.CatalystPresentation;
import com.guoche.teyvat_equipment.combat.runtime.ClaymoreUse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public abstract class WeaponEquipItemLayerMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void teyvatEquipment$drawClaymoreFromLayer(LivingEntity entity, ItemStack stack,
            ItemDisplayContext context, HumanoidArm arm, PoseStack pose, MultiBufferSource buffers,
            int light, CallbackInfo callback) {
        var layer = (ItemInHandLayer<?, ?>) (Object) this;
        if (stack.isEmpty() || !(entity instanceof Player player) || arm != player.getMainArm()
                || !ClaymoreUse.holds(player) || !(layer.getParentModel() instanceof PlayerModel<?> model)) return;

        pose.pushPose();
        try {
            if (ClaymorePresentation.applyBetterCombatDraw(pose, model, player)) {
                Minecraft.getInstance().gameRenderer.itemInHandRenderer.renderItem(
                        player, stack, ItemDisplayContext.NONE, false, pose, buffers, light);
                callback.cancel();
            }
        } finally {
            pose.popPose();
        }
    }

    @Redirect(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void teyvatEquipment$equipPose(ItemInHandRenderer renderer, LivingEntity entity, ItemStack stack,
                                          ItemDisplayContext context, boolean left, PoseStack pose,
                                          MultiBufferSource buffers, int light) {
        var model = ((ItemInHandLayer<?, ?>) (Object) this).getParentModel();
        if (entity instanceof Player player) {
            var arm = left ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
            if (arm != player.getMainArm() && ClaymoreUse.holds(player)) return;
            if (arm == player.getMainArm() && model instanceof PlayerModel<?> playerModel
                    && (ClaymorePresentation.applyThirdPerson(pose, playerModel, player, left)
                        || SwordPresentation.applyThirdPerson(pose, playerModel, player, left))) {
                renderer.renderItem(entity, stack, ItemDisplayContext.NONE, false, pose, buffers, light);
                return;
            }
            WeaponEquipAnimation.applyThirdPerson(player, arm, stack, pose);
            if (model instanceof PlayerModel<?> playerModel) CatalystPresentation.uprightMoonglow(pose, playerModel, arm, stack);
        }
        renderer.renderItem(entity, stack, context, left, pose, buffers, light);
    }
}
