package com.guoche.teyvat_equipment.mixin.crafting;

import com.guoche.teyvat_equipment.crafting.WeaponExperiencePickup;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
public abstract class WeaponExperienceOrbMixin {
    private record Pickup(ItemStack weapon, int value) {}

    @Unique private Deque<Pickup> teyvatEquipment$pickups;

    @Inject(method = "playerTouch", at = @At("HEAD"))
    private void teyvatEquipment$beginPickup(Player player, CallbackInfo callback) {
        if (!(player instanceof ServerPlayer)) return;
        if (teyvatEquipment$pickups == null) teyvatEquipment$pickups = new ArrayDeque<>();
        teyvatEquipment$pickups.push(new Pickup(player.getMainHandItem(), ((ExperienceOrb) (Object) this).getValue()));
    }

    @Inject(method = "playerTouch", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/world/entity/ExperienceOrb;count:I", shift = At.Shift.AFTER))
    private void teyvatEquipment$awardConsumedUnit(Player player, CallbackInfo callback) {
        if (player instanceof ServerPlayer owner) {
            Pickup pickup = teyvatEquipment$pickups.element();
            WeaponExperiencePickup.completed(owner, pickup.weapon(), pickup.value());
        }
    }

    @Inject(method = "playerTouch", at = @At("RETURN"))
    private void teyvatEquipment$endPickup(Player player, CallbackInfo callback) {
        if (player instanceof ServerPlayer) {
            teyvatEquipment$pickups.pop();
            if (teyvatEquipment$pickups.isEmpty()) teyvatEquipment$pickups = null;
        }
    }
}
