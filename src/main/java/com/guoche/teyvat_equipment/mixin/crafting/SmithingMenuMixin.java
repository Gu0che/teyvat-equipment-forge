package com.guoche.teyvat_equipment.mixin.crafting;

import com.guoche.teyvat_equipment.combat.feedback.WeaponFeedback;
import com.guoche.teyvat_equipment.crafting.EnhancementRecipe;
import com.guoche.teyvat_equipment.crafting.SmithingInputs;
import com.guoche.teyvat_equipment.crafting.WeaponSmithingRecipe;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {
    @Unique private int teyvatEquipment$enhancementCost;
    @Unique private SoundEvent teyvatEquipment$upgradeSound;

    @Inject(method = "onTake", at = @At("HEAD"))
    private void teyvatEquipment$captureCost(Player player, ItemStack result, CallbackInfo callback) {
        teyvatEquipment$enhancementCost = 0;
        teyvatEquipment$upgradeSound = null;
        SmithingMenu menu = (SmithingMenu) (Object) this;
        var used = ((ResultContainer) menu.getSlot(SmithingMenu.RESULT_SLOT).container).getRecipeUsed();
        if (!(used instanceof WeaponSmithingRecipe recipe)) return;
        var container = menu.getSlot(SmithingMenu.BASE_SLOT).container;
        var input = SmithingInputs.read(container);
        if (recipe instanceof EnhancementRecipe enhancement) {
            teyvatEquipment$enhancementCost = enhancement.materialsUsed(input);
        }
        if (player instanceof ServerPlayer) {
            // Shift pickup has already moved the result. Rebuild the view from the original inputs for sound selection.
            ItemStack taken = result.isEmpty() ? recipe.assemble(container, player.level().registryAccess()) : result;
            teyvatEquipment$upgradeSound = WeaponFeedback.upgradeSound(input.base(), taken);
        }
    }

    @Redirect(method = "shrinkStackInSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void teyvatEquipment$consumeBatch(ItemStack stack, int vanillaCount, int slot) {
        stack.shrink(slot == SmithingMenu.ADDITIONAL_SLOT && teyvatEquipment$enhancementCost > vanillaCount
                ? teyvatEquipment$enhancementCost : vanillaCount);
    }

    @Inject(method = "onTake", at = @At("RETURN"))
    private void teyvatEquipment$notifyUpgrade(Player player, ItemStack result, CallbackInfo callback) {
        SoundEvent sound = teyvatEquipment$upgradeSound;
        teyvatEquipment$enhancementCost = 0;
        teyvatEquipment$upgradeSound = null;
        if (player instanceof ServerPlayer owner) WeaponFeedback.notifyUpgrade(owner, sound);
    }
}
