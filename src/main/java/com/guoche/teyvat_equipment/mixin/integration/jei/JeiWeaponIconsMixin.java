package com.guoche.teyvat_equipment.mixin.integration.jei;

import com.guoche.teyvat_equipment.item.display.WeaponCatalogDisplay;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "mezz.jei.library.render.ItemStackRenderer", remap = false)
public abstract class JeiWeaponIconsMixin {
    // JEI can reuse the receiver slot later in this render method. Transform its render-only argument at entry.
    @ModifyVariable(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0, remap = false)
    private ItemStack teyvatEquipment$catalogIcon(ItemStack stack) {
        return stack == null ? null : WeaponCatalogDisplay.icon(stack);
    }
}
