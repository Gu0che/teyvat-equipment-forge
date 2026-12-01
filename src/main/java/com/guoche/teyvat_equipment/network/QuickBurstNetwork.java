package com.guoche.teyvat_equipment.network;

import com.guoche.teyvat_equipment.combat.runtime.CombatRuntime;
import java.util.function.IntConsumer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;

public final class QuickBurstNetwork {
    public record Request(int slot, int pressId) {}
    private record Accepted(int pressId) {}
    private static IntConsumer accepted = pressId -> {};

    private QuickBurstNetwork() {}

    static void register() {
        EquipmentNetwork.CHANNEL.messageBuilder(Request.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder((request, buffer) -> buffer.writeVarInt(request.slot()).writeVarInt(request.pressId()))
                .decoder(buffer -> new Request(buffer.readVarInt(), buffer.readVarInt()))
                .consumerMainThread((request, context) -> {
                    var player = context.get().getSender();
                    if (player != null && CombatRuntime.quickBurst(player, request.slot())) {
                        EquipmentNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                                new Accepted(request.pressId()));
                    }
                }).add();
        EquipmentNetwork.CHANNEL.messageBuilder(Accepted.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((reply, buffer) -> buffer.writeVarInt(reply.pressId()))
                .decoder(buffer -> new Accepted(buffer.readVarInt()))
                .consumerMainThread((reply, context) -> accepted.accept(reply.pressId())).add();
    }

    public static void send(int slot, int pressId) {
        EquipmentNetwork.CHANNEL.sendToServer(new Request(slot, pressId));
    }

    public static void installAcceptedListener(IntConsumer listener) {
        accepted = listener;
    }
}
