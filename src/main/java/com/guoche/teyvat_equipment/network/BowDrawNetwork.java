package com.guoche.teyvat_equipment.network;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import com.guoche.teyvat_equipment.combat.runtime.CombatRuntime;
import com.guoche.teyvat_equipment.combat.runtime.ScheduledEffect;
import com.guoche.teyvat_equipment.state.PlayerCombatState;
import com.guoche.teyvat_equipment.item.EquipmentBow;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class BowDrawNetwork {
    private BowDrawNetwork() {
    }

    public record Draw(int slot, boolean start) {}
    public record Released(int entityId, int slot, Item weapon) {}

    private static Consumer<Released> playback = packet -> {};

    public static void installReleasedListener(Consumer<Released> listener) {
        playback = listener;
    }

    private static final ResourceLocation SHOT_CONFIRMATION = TeyvatEquipment.id("bow_shot");

    public static void confirmShot(ServerPlayer player, ItemStack weapon) {
        // The post-tick sends after vanilla clears the draw flag.
        CombatRuntime.schedule(player.serverLevel(), new ShotConfirmation(player.getUUID(),
                PlayerCombatState.now(player), player.getInventory().selected, weapon));
    }

    private record ShotConfirmation(UUID owner, long dueAt, int slot, ItemStack weapon) implements ScheduledEffect {
        @Override
        public ResourceLocation ability() {
            return SHOT_CONFIRMATION;
        }

        @Override
        public void resolve(ServerPlayer player) {
            if (player.getInventory().selected == slot && player.getMainHandItem() == weapon && !player.isUsingItem()) {
                sendReleased(player, slot, weapon.getItem());
            }
        }
    }

    private static void sendReleased(ServerPlayer player, int slot, Item weapon) {
        if (!(player instanceof FakePlayer)) {
            EquipmentNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                    new Released(player.getId(), slot, weapon));
        }
    }

    static void register() {
        EquipmentNetwork.CHANNEL.messageBuilder(Draw.class, 4, NetworkDirection.PLAY_TO_SERVER)
                .encoder((request, buf) -> buf.writeVarInt(request.slot()).writeBoolean(request.start()))
                .decoder(buf -> new Draw(buf.readVarInt(), buf.readBoolean()))
                .consumerMainThread((request, context) -> {
                    var player = context.get().getSender();
                    if (player != null) handle(player, request);
                }).add();
        EquipmentNetwork.CHANNEL.messageBuilder(Released.class, 5, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((packet, buf) -> {
                    buf.writeVarInt(packet.entityId()).writeVarInt(packet.slot());
                    buf.writeId(BuiltInRegistries.ITEM, packet.weapon());
                })
                .decoder(buf -> new Released(buf.readVarInt(), buf.readVarInt(), buf.readById(BuiltInRegistries.ITEM)))
                .consumerMainThread((packet, context) -> playback.accept(packet)).add();
    }

    public static void send(int slot, boolean start) {
        EquipmentNetwork.CHANNEL.sendToServer(new Draw(slot, start));
    }

    public static void handle(ServerPlayer player, Draw request) {
        if (!request.start()) {
            if (player.getUseItem().getItem() instanceof EquipmentBow) player.stopUsingItem();
            return;
        }
        if (player.getInventory().selected == request.slot() && player.isAlive() && !player.isRemoved()
                && !player.isSpectator() && !player.isSleeping() && !player.isUsingItem()
                && !player.isAutoSpinAttack() && player.containerMenu == player.inventoryMenu
                && player.getMainHandItem().getItem() instanceof EquipmentBow bow) {
            player.resetLastActionTime();
            bow.beginDraw(player);
        }
    }
}
