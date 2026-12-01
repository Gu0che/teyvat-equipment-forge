package com.guoche.teyvat_equipment.crafting;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import com.guoche.teyvat_equipment.config.EquipmentConfig;
import com.guoche.teyvat_equipment.item.SkillWeapon;
import com.guoche.teyvat_equipment.registry.EquipmentRegistries;
import com.guoche.teyvat_equipment.recycling.RecyclingValues;
import com.guoche.teyvat_equipment.state.WeaponGrowth;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class EnhancementRecipe extends WeaponSmithingRecipe {
    public static final ResourceLocation ID = TeyvatEquipment.id("enhancement");
    private record Upgrade(int level, int experience, int materialsUsed) {
    }

    public EnhancementRecipe(ResourceLocation id) {
        super(id);
    }

    public static @Nullable EnhancementRecipe find(Level level) {
        var holder = level.getRecipeManager().byKey(ID).orElse(null);
        return holder instanceof EnhancementRecipe recipe ? recipe : null;
    }

    public RecyclingValues recyclingValues() {
        return EquipmentConfig.recyclingValues();
    }

    public int experienceForLevel(int targetLevel) {
        return EquipmentConfig.experienceForLevel(targetLevel);
    }

    public WeaponGrowth addExperience(WeaponGrowth growth, int maxLevel, long gain) {
        int level = growth.enhancement();
        long experience = (long) growth.experience() + gain;
        while (level < maxLevel && experience >= experienceForLevel(level + 1)) {
            experience -= experienceForLevel(++level);
        }
        return new WeaponGrowth(level, growth.refinement(), level == maxLevel ? 0 : (int) experience);
    }

    public int materialExperience(ItemStack stack) {
        return stack.isEmpty() ? 0 : EquipmentConfig.materialExperience(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    @Override
    public boolean matches(Container container, Level level) {
        return plan(SmithingInputs.read(container)) != null;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registries) {
        var input = SmithingInputs.read(container);
        Upgrade upgrade = plan(input);
        return upgrade == null ? ItemStack.EMPTY
                : WeaponGrowth.withEnhancement(input.base(), upgrade.level, upgrade.experience);
    }

    public int materialsUsed(SmithingInputs input) {
        Upgrade upgrade = plan(input);
        return upgrade == null ? 0 : upgrade.materialsUsed;
    }

    private @Nullable Upgrade plan(SmithingInputs input) {
        var definition = SkillWeapon.definition(input.base());
        int perItem = materialExperience(input.addition());
        if (!input.template().isEmpty() || definition == null || perItem <= 0) {
            return null;
        }
        WeaponGrowth growth = WeaponGrowth.read(input.base());
        int maxLevel = definition.maxEnhancement();
        int level = growth.enhancement();
        if (level >= maxLevel) {
            return null;
        }

        long remaining = -(long) growth.experience();
        for (int target = level + 1; target <= maxLevel; target++) {
            remaining += experienceForLevel(target);
        }
        long needed = Math.max(1, (remaining + perItem - 1) / perItem);
        int used = (int) Math.min(input.addition().getCount(), needed);
        var progress = addExperience(growth, maxLevel, (long) used * perItem);
        return new Upgrade(progress.enhancement(), progress.experience(), used);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return materialExperience(stack) > 0;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EquipmentRegistries.ENHANCEMENT_RECIPE.get();
    }
}
