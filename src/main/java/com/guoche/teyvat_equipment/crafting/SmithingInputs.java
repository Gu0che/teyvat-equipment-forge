package com.guoche.teyvat_equipment.crafting;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;

public record SmithingInputs(ItemStack template, ItemStack base, ItemStack addition) {
    public static SmithingInputs read(Container inputs) {
        return new SmithingInputs(inputs.getItem(SmithingMenu.TEMPLATE_SLOT),
                inputs.getItem(SmithingMenu.BASE_SLOT), inputs.getItem(SmithingMenu.ADDITIONAL_SLOT));
    }
}
