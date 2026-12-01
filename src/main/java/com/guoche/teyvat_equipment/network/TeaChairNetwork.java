package com.guoche.teyvat_equipment.network;

import com.guoche.teyvat_equipment.entity.TeaChair;
import net.minecraftforge.network.NetworkDirection;

public final class TeaChairNetwork {
    private record Input(boolean sprint) {}

    private TeaChairNetwork() {}

    static void register() {
        EquipmentNetwork.CHANNEL.messageBuilder(Input.class, 9, NetworkDirection.PLAY_TO_SERVER)
                .encoder((input, buf) -> buf.writeBoolean(input.sprint()))
                .decoder(buf -> new Input(buf.readBoolean()))
                .consumerMainThread((input, context) -> {
                    var player = context.get().getSender();
                    if (player != null && player.getVehicle() instanceof TeaChair chair && chair.ownedBy(player)) {
                        if (input.sprint()) chair.sprint(player);
                        else TeaChair.detach(player);
                    }
                }).add();
    }

    public static void send(boolean sprint) {
        EquipmentNetwork.CHANNEL.sendToServer(new Input(sprint));
    }
}
