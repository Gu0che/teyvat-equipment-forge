package com.guoche.teyvat_equipment.state;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public final class WeaponStackData {
    static final String DISPLAY_KEY = "teyvat_equipment:stack_display";
    private static final String NAMESPACE = "teyvat_equipment";

    private WeaponStackData() {}

    public static int integer(ItemStack stack, String key, int fallback) {
        CompoundTag root = stack.getTagElement(NAMESPACE);
        return root != null && root.contains(key, Tag.TAG_INT) ? root.getInt(key) : fallback;
    }

    public static void writeInt(ItemStack stack, String key, int value) {
        stack.getOrCreateTagElement(NAMESPACE).putInt(key, value);
    }

    public static void remove(ItemStack stack, String key) {
        CompoundTag root = stack.getTagElement(NAMESPACE);
        if (root == null) return;
        root.remove(key);
        if (root.isEmpty()) stack.removeTagKey(NAMESPACE);
    }

    public static <T> T read(ItemStack stack, String key, Codec<T> codec, T fallback) {
        var data = stack.getTagElement(NAMESPACE);
        return decode(data == null ? null : data.get(key), codec, fallback);
    }

    public static <T> void write(ItemStack stack, String key, Codec<T> codec, T value) {
        stack.getOrCreateTagElement(NAMESPACE).put(key, codec.encodeStart(NbtOps.INSTANCE, value).result().orElseThrow());
    }

    public static <T> T readProjected(ItemStack stack, String key, Codec<T> codec, T fallback) {
        var data = stack.getTagElement(DISPLAY_KEY);
        return decode(data == null ? null : data.get(key), codec, fallback);
    }

    public static <T> void writeProjected(ItemStack stack, String key, Codec<T> codec, T value) {
        project(stack, key, value == null ? null : codec.encodeStart(NbtOps.INSTANCE, value).result().orElseThrow());
    }

    private static <T> T decode(Tag value, Codec<T> codec, T fallback) {
        return value == null ? fallback : codec.parse(NbtOps.INSTANCE, value).result().orElse(fallback);
    }

    static CompoundTag readProjection(ItemStack stack) {
        var display = stack.getTagElement(DISPLAY_KEY);
        return display == null ? new CompoundTag() : display;
    }

    static void project(ItemStack stack, String key, Tag value) {
        if (value == null) {
            var display = stack.getTagElement(DISPLAY_KEY);
            if (display == null) return;
            display.remove(key);
            if (display.isEmpty()) stack.removeTagKey(DISPLAY_KEY);
        } else {
            stack.getOrCreateTagElement(DISPLAY_KEY).put(key, value);
        }
    }

    public static long projectedLong(ItemStack stack, String key) {
        return readProjection(stack).getLong(key);
    }

    public static void projectLong(ItemStack stack, String key, long value) {
        if (value != projectedLong(stack, key)) {
            project(stack, key, value == 0 ? null : LongTag.valueOf(value));
        }
    }

    public static void removeProjectionFromSave(CompoundTag serialized) {
        CompoundTag tag = serialized.getCompound("tag");
        if (!tag.contains(DISPLAY_KEY)) return;
        // ItemStack.save can place the live tag directly in its result.
        CompoundTag persistent = tag.copy();
        persistent.remove(DISPLAY_KEY);
        if (persistent.isEmpty()) serialized.remove("tag");
        else serialized.put("tag", persistent);
    }
}
