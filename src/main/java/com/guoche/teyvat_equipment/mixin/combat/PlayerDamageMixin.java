package com.guoche.teyvat_equipment.mixin.combat;

import com.guoche.teyvat_equipment.platform.forge.DamageSettlement;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerDamageMixin {
    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void teyvatEquipment$begin(DamageSource source, float amount, CallbackInfo callback) {
        DamageSettlement.begin();
    }

    @Redirect(method = "actuallyHurt", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V"))
    private void teyvatEquipment$absorption(Player victim, float remaining) {
        DamageSettlement.absorb(victim, remaining);
    }

    @ModifyArg(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/CombatTracker;recordDamage(Lnet/minecraft/world/damagesource/DamageSource;F)V"),
            index = 1)
    private float teyvatEquipment$recordHealthDamage(float amount) {
        return DamageSettlement.recordHealthDamage(amount);
    }

    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void teyvatEquipment$confirm(DamageSource source, float amount, CallbackInfo callback) {
        DamageSettlement.finish((LivingEntity) (Object) this, source);
    }
}
