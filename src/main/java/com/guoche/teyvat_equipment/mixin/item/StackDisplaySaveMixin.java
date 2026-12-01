package com.guoche.teyvat_equipment.mixin.item;

import com.guoche.teyvat_equipment.state.WeaponStackData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class StackDisplaySaveMixin {
    @Inject(method = "save", at = @At("RETURN"))
    private void teyvatEquipment$stripDisplay(CompoundTag tag, CallbackInfoReturnable<CompoundTag> callback) {
        WeaponStackData.removeProjectionFromSave(callback.getReturnValue());
    }
}
