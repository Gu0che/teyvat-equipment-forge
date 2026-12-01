package com.guoche.teyvat_equipment.network;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;

public final class SkillPoseNetwork {
    public record SkillPose(int entityId, byte pose) {
        public static final byte MELEE_ATTACK = 0;
        public static final byte JADE_DASH = 1;
        public static final byte CLAYMORE_SKILL = 2;
        public static final byte CLAYMORE_BURST = 3;
    }

    private static Consumer<SkillPose> meleePlayback = pose -> {};

    private SkillPoseNetwork() {
    }

    static void register() {
        EquipmentNetwork.CHANNEL.messageBuilder(SkillPose.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((pose, buffer) -> buffer.writeVarInt(pose.entityId()).writeByte(pose.pose()))
                .decoder(buffer -> new SkillPose(buffer.readVarInt(), buffer.readByte()))
                .consumerMainThread((pose, context) -> {
                    if (pose.pose() >= SkillPose.MELEE_ATTACK && pose.pose() <= SkillPose.CLAYMORE_BURST) {
                        meleePlayback.accept(pose);
                    }
                }).add();
    }

    public static void installMeleePlayback(Consumer<SkillPose> playback) {
        meleePlayback = playback;
    }

    public static void meleeAttack(ServerPlayer player) {
        send(player, SkillPose.MELEE_ATTACK);
    }

    public static void jadeDash(ServerPlayer player) {
        send(player, SkillPose.JADE_DASH);
    }

    public static void claymoreSkill(ServerPlayer player, boolean burst) {
        send(player, burst ? SkillPose.CLAYMORE_BURST : SkillPose.CLAYMORE_SKILL);
    }

    private static void send(ServerPlayer player, byte pose) {
        // Playback depends on each recipient's client, regardless of the server's installed mods.
        if (!(player instanceof FakePlayer)) {
            EquipmentNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                    new SkillPose(player.getId(), pose));
        }
    }
}
