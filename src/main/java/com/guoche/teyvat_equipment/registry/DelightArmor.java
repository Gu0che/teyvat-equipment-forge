package com.guoche.teyvat_equipment.registry;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

final class DelightArmor {
    private DelightArmor() {}

    static List<RegistryObject<ArmorItem>> registerItems(DeferredRegister<Item> items) {
        if (!ModList.get().isLoaded("teyvatdelight")) return List.of();
        var armor = new ArrayList<RegistryObject<ArmorItem>>();
        registerSet(items, armor, "mora", ArmorMaterials.IRON, false);
        registerSet(items, armor, "primogem", ArmorMaterials.NETHERITE, true);
        registerSet(items, armor, "noctilucous_jade", ArmorMaterials.IRON, false);
        registerSet(items, armor, "cor_lapis", ArmorMaterials.IRON, false);
        return List.copyOf(armor);
    }

    private static void registerSet(DeferredRegister<Item> items, List<RegistryObject<ArmorItem>> armor,
                                    String name, ArmorMaterial base, boolean fireResistant) {
        TagKey<Item> repair = TagKey.create(Registries.ITEM, TeyvatEquipment.id("armor_materials/" + name));
        var material = new Material(name, base, repair);
        for (var type : ArmorItem.Type.values()) {
            armor.add(items.register(name + "_" + type.getName(), () -> {
                var properties = new Item.Properties();
                if (fireResistant) properties.fireResistant();
                return new DelightArmorItem(material, type, properties);
            }));
        }
    }

    private record Material(String name, ArmorMaterial base, TagKey<Item> repair) implements ArmorMaterial {
        @Override public int getDurabilityForType(ArmorItem.Type type) { return base.getDurabilityForType(type); }
        @Override public int getDefenseForType(ArmorItem.Type type) { return base.getDefenseForType(type); }
        @Override public int getEnchantmentValue() { return base.getEnchantmentValue(); }
        @Override public SoundEvent getEquipSound() { return base.getEquipSound(); }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(repair); }
        @Override public String getName() { return TeyvatEquipment.id(name).toString(); }
        @Override public float getToughness() { return base.getToughness(); }
        @Override public float getKnockbackResistance() { return base.getKnockbackResistance(); }
    }

    private static final class DelightArmorItem extends ArmorItem {
        private DelightArmorItem(Material material, Type type, Properties properties) {
            super(material, type, properties);
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String overlay) {
            var material = (Material) getMaterial();
            int layer = slot == EquipmentSlot.LEGS ? 2 : 1;
            return TeyvatEquipment.id("textures/models/armor/" + material.name() + "_layer_" + layer + ".png").toString();
        }
    }
}
