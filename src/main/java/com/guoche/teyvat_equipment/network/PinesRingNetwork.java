package com.guoche.teyvat_equipment.network;

import com.guoche.teyvat_equipment.combat.pines.PinesRing;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;

public final class PinesRingNetwork {
    private static Consumer<PinesRing> playback = ring -> {};
    private record Visual(PinesRing ring) {}

    static void register() {
        EquipmentNetwork.CHANNEL.messageBuilder(Visual.class, 3, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((packet, buffer) -> packet.ring().write(buffer))
                .decoder(buffer -> new Visual(PinesRing.read(buffer)))
                .consumerMainThread((packet, context) -> playback.accept(packet.ring())).add();
    }

    public static void installListener(Consumer<PinesRing> listener) {
        playback = listener;
    }

    public static void send(ServerLevel level, PinesRing ring) {
        if (!ring.valid()) return;
        var packet = new Visual(ring);
        double range = PinesRing.PARTICLE_RANGE + ring.radius() + 2;
        for (var player : level.players()) {
            if (!(player instanceof FakePlayer) && player.blockPosition().closerToCenterThan(ring.center(), range)) {
                EquipmentNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
            }
        }
    }

    private PinesRingNetwork() {}
}
