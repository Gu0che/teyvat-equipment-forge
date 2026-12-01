package com.guoche.teyvat_equipment.crafting;

import com.google.gson.JsonObject;
import com.guoche.teyvat_equipment.item.SkillWeapon;
import java.util.function.Function;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;

public abstract class WeaponSmithingRecipe implements SmithingRecipe {
    private final ResourceLocation id;

    protected WeaponSmithingRecipe(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public final ResourceLocation getId() {
        return id;
    }

    @Override
    public final boolean isTemplateIngredient(ItemStack stack) {
        return false;
    }

    @Override
    public final boolean isBaseIngredient(ItemStack stack) {
        return SkillWeapon.definition(stack) != null;
    }

    @Override
    public final ItemStack getResultItem(RegistryAccess registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public final boolean isSpecial() {
        return true;
    }

    @Override
    public final boolean isIncomplete() {
        return false;
    }

    public static <T extends WeaponSmithingRecipe> RecipeSerializer<T> serializer(Function<ResourceLocation, T> factory) {
        return new RecipeSerializer<>() {
            @Override
            public T fromJson(ResourceLocation id, JsonObject json) {
                return factory.apply(id);
            }

            @Override
            public T fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
                return factory.apply(id);
            }

            @Override
            public void toNetwork(FriendlyByteBuf buffer, T recipe) {
                // The server's Forge config is synchronized separately; the recipe has only its ID.
            }
        };
    }
}
