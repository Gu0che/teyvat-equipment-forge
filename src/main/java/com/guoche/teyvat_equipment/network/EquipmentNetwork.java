package com.guoche.teyvat_equipment.network;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class EquipmentNetwork {
    private static final String PROTOCOL = "5";
    static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            TeyvatEquipment.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private EquipmentNetwork() {}

    public static void register() {
        SkillPoseNetwork.register();
        QuickBurstNetwork.register();
        PinesRingNetwork.register();
        BowDrawNetwork.register();
        CatalystNetwork.register();
        TranscendenceNetwork.register();
        TeaChairNetwork.register();
    }
}
