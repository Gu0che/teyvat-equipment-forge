package com.guoche.teyvat_equipment.client.input;

import com.guoche.teyvat_equipment.entity.TeaChair;
import com.guoche.teyvat_equipment.network.TeaChairNetwork;
import net.minecraft.client.Minecraft;

public final class TeaChairClientInput {
    private static boolean sprint, dismount;
    private static TeaChair previousChair;

    private TeaChairClientInput() {}

    public static void tick(Minecraft client) {
        boolean sprintDown = client.options.keySprint.isDown();
        boolean shiftDown = client.options.keyShift.isDown();
        var chair = client.player != null && client.player.getVehicle() instanceof TeaChair vehicle ? vehicle : null;
        if (chair != null && client.screen == null && client.isWindowActive()
                && client.getConnection() != null) {
            boolean justMounted = chair != previousChair;
            if (shiftDown && (!dismount || justMounted)) TeaChairNetwork.send(false);
            else if (sprintDown && (!sprint || justMounted)) TeaChairNetwork.send(true);
        }
        previousChair = chair;
        sprint = sprintDown;
        dismount = shiftDown;
    }
}
