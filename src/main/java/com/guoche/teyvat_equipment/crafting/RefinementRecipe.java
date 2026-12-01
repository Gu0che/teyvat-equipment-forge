package com.guoche.teyvat_equipment.crafting;

import com.guoche.teyvat_equipment.item.SkillWeapon;
import com.guoche.teyvat_equipment.registry.EquipmentRegistries;
import com.guoche.teyvat_equipment.state.WeaponGrowth;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public final class RefinementRecipe extends WeaponSmithingRecipe {
    public RefinementRecipe(ResourceLocation id) {
        super(id);
    }

    @Override
    public boolean matches(Container container, Level level) {
        return resultingRank(SmithingInputs.read(container)) > 0;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registries) {
        var input = SmithingInputs.read(container);
        int rank = resultingRank(input);
        return rank == 0 ? ItemStack.EMPTY : WeaponGrowth.withRefinement(input.base(), rank);
    }

    private int resultingRank(SmithingInputs input) {
        var definition = SkillWeapon.definition(input.base());
        if (!input.template().isEmpty() || definition == null || !input.addition().is(input.base().getItem())) {
            return 0;
        }
        int rank = WeaponGrowth.read(input.base()).refinement() + WeaponGrowth.read(input.addition()).refinement();
        return rank <= definition.maxRefinement() ? rank : 0;
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return SkillWeapon.definition(stack) != null;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EquipmentRegistries.REFINEMENT_RECIPE.get();
    }
}
