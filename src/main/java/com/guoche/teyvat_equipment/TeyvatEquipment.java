package com.guoche.teyvat_equipment;

import com.guoche.teyvat_equipment.command.EquipmentCommands;
import com.guoche.teyvat_equipment.config.EquipmentConfig;
import com.guoche.teyvat_equipment.network.EquipmentNetwork;
import com.guoche.teyvat_equipment.platform.forge.CombatEvents;
import com.guoche.teyvat_equipment.registry.EquipmentRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(TeyvatEquipment.MOD_ID)
public final class TeyvatEquipment {
    public static final String MOD_ID = "teyvat_equipment";

    public TeyvatEquipment(FMLJavaModLoadingContext context) {
        var bus = context.getModEventBus();
        EquipmentConfig.register(context);
        bus.addListener(EquipmentConfig::onLoading);
        bus.addListener(EquipmentConfig::onReloading);
        EquipmentRegistries.register(bus);
        EquipmentNetwork.register();
        MinecraftForge.EVENT_BUS.register(CombatEvents.class);
        MinecraftForge.EVENT_BUS.addListener(EquipmentCommands::register);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
