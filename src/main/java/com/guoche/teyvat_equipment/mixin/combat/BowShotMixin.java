package com.guoche.teyvat_equipment.mixin.combat;

import com.guoche.teyvat_equipment.item.EquipmentBow;
import com.guoche.teyvat_equipment.network.BowDrawNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BowItem.class)
public abstract class BowShotMixin {
    @Redirect(method = "releaseUsing", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean teyvatEquipment$confirmBowShot(Level level, Entity arrow, ItemStack weapon, Level useLevel,
            LivingEntity shooter, int remaining) {
        boolean spawned = level.addFreshEntity(arrow);
        if (spawned && weapon.getItem() instanceof EquipmentBow && shooter instanceof ServerPlayer player
                && player.getUseItem() == weapon && player.getMainHandItem() == weapon) {
            BowDrawNetwork.confirmShot(player, weapon);
        }
        return spawned;
    }
}
