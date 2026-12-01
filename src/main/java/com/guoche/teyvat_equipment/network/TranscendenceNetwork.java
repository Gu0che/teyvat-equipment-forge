package com.guoche.teyvat_equipment.network;

import com.guoche.teyvat_equipment.combat.transcendence.TranscendenceAbility;
import net.minecraftforge.network.NetworkDirection;

public final class TranscendenceNetwork {
    private record Attack(TranscendenceAbility.Input action, int slot, int sequence) {}

    private TranscendenceNetwork() {}

    static void register() {
        EquipmentNetwork.CHANNEL.messageBuilder(Attack.class, 8, NetworkDirection.PLAY_TO_SERVER)
                .encoder((input, buf) -> {
                    buf.writeEnum(input.action());
                    buf.writeByte(input.slot());
                    buf.writeVarInt(input.sequence());
                })
                .decoder(buf -> new Attack(buf.readEnum(TranscendenceAbility.Input.class), buf.readUnsignedByte(), buf.readVarInt()))
                .consumerMainThread((input, context) -> {
                    var player = context.get().getSender();
                    if (player != null && input.slot() < 9 && input.sequence() >= 0) {
                        TranscendenceAbility.input(player, input.action(), input.slot(), input.sequence());
                    }
                }).add();
    }

    public static void send(TranscendenceAbility.Input action, int slot, int sequence) {
        EquipmentNetwork.CHANNEL.sendToServer(new Attack(action, slot, sequence));
    }
}
