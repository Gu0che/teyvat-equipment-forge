package com.guoche.teyvat_equipment.mixin.client;

import com.guoche.teyvat_equipment.client.input.QuickBurstInput;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Minecraft.class)
public abstract class QuickBurstHotbarMixin {
    @Redirect(method = "handleKeybinds", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/world/entity/player/Inventory;selected:I", ordinal = 0))
    private void teyvatEquipment$quickBurst(Inventory inventory, int slot) {
        inventory.selected = slot;
        QuickBurstInput.selectedHotbarKey(slot);
    }
}
