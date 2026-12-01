package com.guoche.teyvat_equipment.mixin.combat;

import com.guoche.teyvat_equipment.combat.effect.ChargedMeleeDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class MeleeAttackDamageMixin {
    @Redirect(method = "attack", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/damagesource/DamageSources;playerAttack(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/damagesource/DamageSource;"))
    private DamageSource teyvatEquipment$chargedMelee(DamageSources sources, Player player) {
        return ChargedMeleeDamage.forAttack(sources.playerAttack(player), player);
    }
}
