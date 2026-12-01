package com.guoche.teyvat_equipment.state;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public record StackDisplay(double energy, long skillReadyAt, long burstReadyAt) {
    public static final StackDisplay EMPTY = new StackDisplay(0, 0, 0);
    public static StackDisplay read(ItemStack stack) {
        CompoundTag tag = WeaponStackData.readProjection(stack).getCompound("meters");
        double energy = tag.getDouble("energy");
        return new StackDisplay(Double.isFinite(energy) && energy > 0 ? energy : 0,
                tag.getLong("skill_ready_at"), tag.getLong("burst_ready_at"));
    }

    static void project(ItemStack stack, StackDisplay display) {
        if (display.equals(read(stack))) return;
        if (display.equals(EMPTY)) {
            WeaponStackData.project(stack, "meters", null);
        } else {
            CompoundTag tag = new CompoundTag();
            tag.putDouble("energy", display.energy);
            tag.putLong("skill_ready_at", display.skillReadyAt);
            tag.putLong("burst_ready_at", display.burstReadyAt);
            WeaponStackData.project(stack, "meters", tag);
        }
    }

    public long remaining(boolean burst, long now) {
        return Math.max(0, (burst ? burstReadyAt : skillReadyAt) - now);
    }
}
