package com.guoche.teyvat_equipment.state;

import com.guoche.teyvat_equipment.item.SkillWeapon;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public record WeaponGrowth(int enhancement, int refinement, int experience) {
    private static final WeaponGrowth INITIAL = new WeaponGrowth(0, 1, 0);

    public static WeaponGrowth read(ItemStack stack) {
        var definition = SkillWeapon.definition(stack);
        if (definition == null) {
            return INITIAL;
        }
        int level = Mth.clamp(WeaponStackData.integer(stack, "enhancement", 0), 0, definition.maxEnhancement());
        return new WeaponGrowth(level,
                Mth.clamp(WeaponStackData.integer(stack, "refinement", 1), 1, definition.maxRefinement()),
                level == definition.maxEnhancement() ? 0 : Math.max(0, WeaponStackData.integer(stack, "weapon_experience", 0)));
    }

    public static ItemStack withEnhancement(ItemStack base, int level, int experience) {
        ItemStack output = base.copyWithCount(1);
        setEnhancement(output, level, experience);
        return output;
    }

    public static void setEnhancement(ItemStack stack, int level, int experience) {
        if (level != read(stack).enhancement()) {
            WeaponStackData.writeInt(stack, "enhancement", level);
        }
        if (experience == 0) {
            WeaponStackData.remove(stack, "weapon_experience");
        } else {
            WeaponStackData.writeInt(stack, "weapon_experience", experience);
        }
        var definition = SkillWeapon.definition(stack);
        if (definition != null && level >= definition.maxEnhancement()) {
            setPickupRemainder(stack, 0);
        }
    }

    public static ItemStack withRefinement(ItemStack base, int rank) {
        ItemStack output = base.copyWithCount(1);
        WeaponStackData.writeInt(output, "refinement", rank);
        return output;
    }

    public static int pickupRemainder(ItemStack stack) {
        return Mth.clamp(WeaponStackData.integer(stack, "weapon_xp_pickup_remainder", 0), 0, 99);
    }

    public static void setPickupRemainder(ItemStack stack, int fraction) {
        if (fraction <= 0) WeaponStackData.remove(stack, "weapon_xp_pickup_remainder");
        else WeaponStackData.writeInt(stack, "weapon_xp_pickup_remainder", Math.min(99, fraction));
    }

    public static boolean fullyUpgraded(ItemStack stack) {
        var definition = SkillWeapon.definition(stack);
        if (definition == null) {
            return false;
        }
        WeaponGrowth growth = read(stack);
        return growth.enhancement == definition.maxEnhancement() && growth.refinement == definition.maxRefinement();
    }
}
