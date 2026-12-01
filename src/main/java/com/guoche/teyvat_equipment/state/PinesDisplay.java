package com.guoche.teyvat_equipment.state;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public record PinesDisplay(int hearts, int light, int skillCooldown) {
    public static final PinesDisplay EMPTY = new PinesDisplay(0, -1, 0);

    public static PinesDisplay read(ItemStack stack) {
        var projection = WeaponStackData.readProjection(stack);
        if (!projection.contains("pines")) return EMPTY;
        var tag = projection.getCompound("pines");
        return new PinesDisplay(tag.getInt("hearts"), tag.getInt("light"), tag.getInt("skill_cooldown"));
    }

    public static void project(ItemStack stack, PinesDisplay view) {
        if (view.equals(read(stack))) return;
        if (view.equals(EMPTY)) {
            WeaponStackData.project(stack, "pines", null);
            return;
        }
        var tag = new CompoundTag();
        tag.putInt("hearts", view.hearts());
        tag.putInt("light", view.light());
        tag.putInt("skill_cooldown", view.skillCooldown());
        WeaponStackData.project(stack, "pines", tag);
    }
}
