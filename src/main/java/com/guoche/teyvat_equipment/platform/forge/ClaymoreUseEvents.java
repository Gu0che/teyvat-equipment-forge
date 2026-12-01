package com.guoche.teyvat_equipment.platform.forge;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import com.guoche.teyvat_equipment.combat.runtime.ClaymoreUse;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;

@EventBusSubscriber(modid = TeyvatEquipment.MOD_ID)
public final class ClaymoreUseEvents {
    private ClaymoreUseEvents() {}

    private static boolean blocksOffHand(PlayerInteractEvent event) {
        return event.getHand() == InteractionHand.OFF_HAND && ClaymoreUse.holds(event.getEntity());
    }

    @SubscribeEvent
    public static void item(PlayerInteractEvent.RightClickItem event) {
        if (blocksOffHand(event)) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void block(PlayerInteractEvent.RightClickBlock event) {
        if (blocksOffHand(event)) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void entity(PlayerInteractEvent.EntityInteract event) {
        if (blocksOffHand(event)) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void preciseEntity(PlayerInteractEvent.EntityInteractSpecific event) {
        if (blocksOffHand(event)) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.isUsingItem() && player.getUsedItemHand() == InteractionHand.OFF_HAND && ClaymoreUse.holds(player)) {
            player.stopUsingItem();
        }
    }
}
