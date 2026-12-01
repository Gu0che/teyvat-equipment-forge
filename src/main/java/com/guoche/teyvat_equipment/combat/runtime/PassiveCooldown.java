package com.guoche.teyvat_equipment.combat.runtime;

import com.guoche.teyvat_equipment.state.PlayerCombatState;
import com.guoche.teyvat_equipment.state.WeaponStackData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

enum PassiveCooldown {
    CRITICAL_HEAL("critical_heal_ready_at"),
    SWITCH_BONUS("switch_bonus_ready_at");

    private final String key;

    PassiveCooldown(String key) {
        this.key = key;
    }

    long readyAt(ServerPlayer player, ItemStack weapon) {
        return PlayerCombatState.passiveReadyAt(player, weapon, key);
    }

    void start(ServerPlayer player, ItemStack weapon, long readyAt) {
        PlayerCombatState.setPassiveReadyAt(player, weapon, key, readyAt);
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            var stack = inventory.getItem(slot);
            if (stack.is(weapon.getItem())) project(stack, readyAt, PlayerCombatState.now(player));
        }
    }

    void refresh(ServerPlayer player, ItemStack weapon) {
        project(weapon, readyAt(player, weapon), PlayerCombatState.now(player));
    }

    private void project(ItemStack stack, long readyAt, long now) {
        WeaponStackData.projectLong(stack, key, readyAt <= now ? 0 : readyAt);
    }
}
