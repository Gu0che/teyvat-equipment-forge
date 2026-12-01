package com.guoche.teyvat_equipment.registry;

import com.guoche.teyvat_equipment.entity.SandroneAttackEffect;

import com.guoche.teyvat_equipment.entity.TeaChair;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import com.guoche.teyvat_equipment.combat.definition.WeaponAnimationFamily;
import com.guoche.teyvat_equipment.combat.definition.WeaponDefinitions;
import com.guoche.teyvat_equipment.crafting.EnhancementRecipe;
import com.guoche.teyvat_equipment.crafting.RefinementRecipe;
import com.guoche.teyvat_equipment.crafting.WeaponSmithingRecipe;
import com.guoche.teyvat_equipment.entity.ElementalParticle;
import com.guoche.teyvat_equipment.entity.RaidenEffect;
import com.guoche.teyvat_equipment.entity.PinesSword;
import com.guoche.teyvat_equipment.entity.MistsplitterFrost;
import com.guoche.teyvat_equipment.entity.FreedomWind;
import com.guoche.teyvat_equipment.item.EquipmentSword;
import com.guoche.teyvat_equipment.item.display.WeaponCatalogDisplay;
import com.guoche.teyvat_equipment.item.EquipmentBow;
import com.guoche.teyvat_equipment.entity.IceLotus;
import com.guoche.teyvat_equipment.entity.IcePearl;
import com.guoche.teyvat_equipment.entity.BakeKurage;
import com.guoche.teyvat_equipment.entity.SourcewaterDroplet;
import com.guoche.teyvat_equipment.item.EquipmentCatalyst;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class EquipmentRegistries {
    private static final String MOD_ID = TeyvatEquipment.MOD_ID;
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MOD_ID);

    private static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MOD_ID);
    public static final RegistryObject<SimpleParticleType> JADE_SONIC_BOOM =
            PARTICLES.register("jade_sonic_boom", () -> new SimpleParticleType(false));

    private static final DeferredRegister<RecipeSerializer<?>> RECIPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MOD_ID);
    public static final RegistryObject<RecipeSerializer<EnhancementRecipe>> ENHANCEMENT_RECIPE =
            RECIPES.register("enhancement", () -> WeaponSmithingRecipe.serializer(EnhancementRecipe::new));
    public static final RegistryObject<RecipeSerializer<RefinementRecipe>> REFINEMENT_RECIPE =
            RECIPES.register("refinement", () -> WeaponSmithingRecipe.serializer(RefinementRecipe::new));

    private static final List<WeaponAnimationFamily> CREATIVE_FAMILY_ORDER = List.of(
            WeaponAnimationFamily.SWORD, WeaponAnimationFamily.CLAYMORE, WeaponAnimationFamily.POLEARM,
            WeaponAnimationFamily.CATALYST, WeaponAnimationFamily.BOW);
    public static final Map<ResourceLocation, RegistryObject<Item>> WEAPONS = registerWeapons();
    public static final RegistryObject<Item> SKYWARD_BLADE = WEAPONS.get(WeaponDefinitions.SKYWARD_BLADE);
    public static final RegistryObject<Item> AMOS_BOW = WEAPONS.get(WeaponDefinitions.AMOS_BOW);
    public static final RegistryObject<Item> JADE_SPEAR = WEAPONS.get(WeaponDefinitions.JADE_SPEAR);
    public static final RegistryObject<Item> DULL_BLADE = WEAPONS.get(WeaponDefinitions.DULL_BLADE);
    private static final List<RegistryObject<ArmorItem>> DELIGHT_ARMOR = DelightArmor.registerItems(ITEMS);
    public static final RegistryObject<CreativeModeTab> EQUIPMENT_TAB = TABS.register(MOD_ID,
            () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.teyvat_equipment"))
                    .icon(() -> WeaponCatalogDisplay.icon(WEAPONS.get(WeaponDefinitions.MISTSPLITTER).get().getDefaultInstance()))
                    .displayItems((parameters, output) -> {
                        WeaponDefinitions.entries().stream()
                                .sorted(Comparator.comparingInt((WeaponDefinitions.Entry entry) ->
                                                CREATIVE_FAMILY_ORDER.indexOf(entry.definition().animationFamily()))
                                        .thenComparingInt(entry -> entry.definition().stars()))
                                .forEachOrdered(entry -> output.accept(WEAPONS.get(entry.id()).get()));
                        DELIGHT_ARMOR.forEach(armor -> output.accept(armor.get()));
                    })
                    .build());

    public static final RegistryObject<EntityType<TeaChair>> TEA_CHAIR =
            ENTITIES.register("tea_chair", () -> EntityType.Builder.of(TeaChair::new, MobCategory.MISC)
                    .sized(.8F, .7F).clientTrackingRange(10).updateInterval(1).noSave()
                    .build(TeyvatEquipment.id("tea_chair").toString()));
    public static final RegistryObject<EntityType<SandroneAttackEffect>> SANDRONE_ATTACK =
            ENTITIES.register("sandrone_attack", () -> EntityType.Builder.of(SandroneAttackEffect::new, MobCategory.MISC)
                    .sized(1, 1).clientTrackingRange(64).updateInterval(1).noSave()
                    .build(TeyvatEquipment.id("sandrone_attack").toString()));

    public static final RegistryObject<EntityType<ElementalParticle>> ELEMENTAL_PARTICLE =
            ENTITIES.register("elemental_particle", () -> EntityType.Builder
                    .<ElementalParticle>of(ElementalParticle::new, MobCategory.MISC)
                    .sized(.25F, .25F).clientTrackingRange(8).updateInterval(1).noSave()
                    .build(TeyvatEquipment.id("elemental_particle").toString()));

    public static final RegistryObject<EntityType<IceLotus>> ICE_LOTUS =
            ENTITIES.register("ice_lotus", () -> EntityType.Builder
                    .of(IceLotus::new, MobCategory.MISC).sized(.85F, .65F).noSave()
                    .build(TeyvatEquipment.id("ice_lotus").toString()));

    public static final RegistryObject<EntityType<IcePearl>> ICE_PEARL =
            ENTITIES.register("ice_pearl", () -> EntityType.Builder
                    .of(IcePearl::new, MobCategory.MISC).sized(1.5F, 1.5F).updateInterval(1).noSave()
                    .build(TeyvatEquipment.id("ice_pearl").toString()));
    public static final RegistryObject<EntityType<SourcewaterDroplet>> SOURCEWATER_DROPLET =
            ENTITIES.register("sourcewater_droplet", () -> EntityType.Builder
                    .of(SourcewaterDroplet::new, MobCategory.MISC).sized(.25F, .25F).updateInterval(1).noSave()
                    .build(TeyvatEquipment.id("sourcewater_droplet").toString()));
    public static final RegistryObject<SimpleParticleType> TOME_SONIC_BOOM =
            PARTICLES.register("tome_sonic_boom", () -> new SimpleParticleType(false));
    public static final RegistryObject<EntityType<BakeKurage>> BAKE_KURAGE =
            ENTITIES.register("bake_kurage", () -> EntityType.Builder
                    .of(BakeKurage::new, MobCategory.MISC).sized(.5F, .7F).noSave()
                    .build(TeyvatEquipment.id("bake_kurage").toString()));
    public static final RegistryObject<EntityType<RaidenEffect>> RAIDEN_EFFECT =
            ENTITIES.register("raiden_effect", () -> EntityType.Builder
                    .of(RaidenEffect::new, MobCategory.MISC).sized(1F, 2F).clientTrackingRange(10).updateInterval(2).noSave()
                    .build(TeyvatEquipment.id("raiden_effect").toString()));
    public static final RegistryObject<EntityType<MistsplitterFrost>> FROSTFLAKE_STORM =
            ENTITIES.register("frostflake_storm", () -> EntityType.Builder.of(MistsplitterFrost::new, MobCategory.MISC)
                    .sized(5F, 4F).clientTrackingRange(10).updateInterval(1).noSave()
                    .build(TeyvatEquipment.id("frostflake_storm").toString()));
    public static final RegistryObject<EntityType<MistsplitterFrost>> FROST_BLOOM =
            ENTITIES.register("frost_bloom", () -> EntityType.Builder.of(MistsplitterFrost::new, MobCategory.MISC)
                    .sized(6F, 3F).clientTrackingRange(8).updateInterval(20).noSave()
                    .build(TeyvatEquipment.id("frost_bloom").toString()));
    public static final RegistryObject<EntityType<FreedomWind>> WIND_UPDRAFT = wind("wind_updraft", 1, 1);
    public static final RegistryObject<EntityType<FreedomWind>> AUTUMN_FIELD = wind("autumn_field", 10, 3);
    public static final RegistryObject<EntityType<PinesSword>> PINES_SWORD =
            ENTITIES.register("pines_sword", () -> EntityType.Builder
                    .of(PinesSword::new, MobCategory.MISC).sized(.8F, 2F).clientTrackingRange(8).updateInterval(1).noSave()
                    .build(TeyvatEquipment.id("pines_sword").toString()));

    public static final RegistryObject<Item> ICE_VORTEX_BLADE = ITEMS.register("ice_vortex_blade",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> LIGHTFALL_BLADE = ITEMS.register("lightfall_blade",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DREAM_ONE_VISUAL = ITEMS.register("dream_one_visual",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<SimpleParticleType> WIND_GUST =
            PARTICLES.register("wind_gust", () -> new SimpleParticleType(false));
    public static final RegistryObject<Attribute> ENERGY_RECHARGE = ATTRIBUTES.register("energy_recharge",
            () -> new RangedAttribute("attribute.teyvat_equipment.energy_recharge", 1, 0, 1024).setSyncable(true));

    public static final RegistryObject<SoundEvent> PARTICLE_SPAWN = sound("elemental_particle_spawn");
    public static final RegistryObject<SoundEvent> PARTICLE_ABSORB = sound("elemental_particle_absorb");
    public static final RegistryObject<SoundEvent> WIND_BURST = sound("wind_burst");
    public static final RegistryObject<SoundEvent> WIND_SMASH = sound("wind_smash");
    public static final RegistryObject<SoundEvent> FROST_WIND = sound("frost_wind");
    public static final RegistryObject<SoundEvent> FROST_WIND_LOOP = sound("frost_wind_loop");
    public static final RegistryObject<SoundEvent> UPGRADE = sound("weapon_upgrade");
    public static final RegistryObject<SoundEvent> TRANSFORM = sound("weapon_transform");
    public static final RegistryObject<SoundEvent> BURST_READY = sound("burst_ready");

    private EquipmentRegistries() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
        ATTRIBUTES.register(bus);
        SOUNDS.register(bus);
        PARTICLES.register(bus);
        RECIPES.register(bus);
        bus.addListener(EquipmentRegistries::addPlayerAttributes);
        bus.addListener((EntityAttributeCreationEvent event) -> {
            event.put(ICE_LOTUS.get(), IceLotus.createMobAttributes().build());
            event.put(BAKE_KURAGE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 1)
                    .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.MOVEMENT_SPEED, 0).build());
        });
    }

    private static Map<ResourceLocation, RegistryObject<Item>> registerWeapons() {
        var weapons = new LinkedHashMap<ResourceLocation, RegistryObject<Item>>();
        for (var entry : WeaponDefinitions.entries()) {
            var definition = entry.definition();
            RegistryObject<Item> item = switch (definition.animationFamily()) {
                case SWORD, POLEARM, CLAYMORE -> ITEMS.register(entry.id().getPath(),
                        () -> WeaponDefinitions.TRANSCENDENCE.equals(definition.ability())
                                ? new EquipmentSword.Transcendence(definition) : new EquipmentSword(definition));
                case BOW -> ITEMS.register(entry.id().getPath(), () -> new EquipmentBow(definition));
                case CATALYST -> ITEMS.register(entry.id().getPath(), () -> new EquipmentCatalyst(definition));
                default -> throw new IllegalStateException("Missing item class for family " + definition.animationFamily() + " (" + entry.id() + ")");
            };
            weapons.put(entry.id(), item);
        }
        return Collections.unmodifiableMap(weapons);
    }

    private static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, ENERGY_RECHARGE.get());
    }

    private static RegistryObject<EntityType<FreedomWind>> wind(String name, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(FreedomWind::new, MobCategory.MISC)
                .sized(width, height).clientTrackingRange(10).updateInterval(1).noSave()
                .build(TeyvatEquipment.id(name).toString()));
    }

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(TeyvatEquipment.id(name)));
    }
}
