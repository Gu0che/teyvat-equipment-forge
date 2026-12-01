package com.guoche.teyvat_equipment.network;

import com.guoche.teyvat_equipment.combat.catalyst.CatalystCombat;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;

public final class CatalystNetwork {
    public enum Action { START, HOLD, RELEASE, CANCEL }

    public record Input(int slot, Action action) {}

    public enum Phase { CHARGING, CANCELED, NORMAL_SHOT, CHARGED_SHOT, CHARGE_ADVANCE, CHANNELING }

    public record Pose(int entityId, int slot, Item weapon, Phase phase, int chargeTicks) {}

    private static Consumer<Pose> playback = pose -> {};

    private CatalystNetwork() {}

    public static void installPoseListener(Consumer<Pose> listener) {
        playback = listener;
    }

    public static void pose(ServerPlayer player, int slot, Item weapon, Phase phase, int chargeTicks) {
        if (!(player instanceof FakePlayer)) {
            EquipmentNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                    new Pose(player.getId(), slot, weapon, phase, chargeTicks));
        }
    }

    static void register() {
        EquipmentNetwork.CHANNEL.messageBuilder(Input.class, 6, NetworkDirection.PLAY_TO_SERVER)
                .encoder((input, buf) -> buf.writeVarInt(input.slot()).writeEnum(input.action()))
                .decoder(buf -> new Input(buf.readVarInt(), buf.readEnum(Action.class)))
                .consumerMainThread((input, context) -> {
                    var player = context.get().getSender();
                    if (player != null) CatalystCombat.input(player, input);
                }).add();
        EquipmentNetwork.CHANNEL.messageBuilder(Pose.class, 7, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((pose, buf) -> {
                    buf.writeVarInt(pose.entityId()).writeVarInt(pose.slot());
                    buf.writeId(BuiltInRegistries.ITEM, pose.weapon());
                    buf.writeEnum(pose.phase()).writeVarInt(pose.chargeTicks());
                })
                .decoder(buf -> new Pose(buf.readVarInt(), buf.readVarInt(), buf.readById(BuiltInRegistries.ITEM),
                        buf.readEnum(Phase.class), buf.readVarInt()))
                .consumerMainThread((pose, context) -> playback.accept(pose)).add();
    }

    public static void send(int slot, Action action) {
        EquipmentNetwork.CHANNEL.sendToServer(new Input(slot, action));
    }
}
