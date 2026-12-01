package com.guoche.teyvat_equipment.platform.forge;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import com.guoche.teyvat_equipment.combat.definition.WeaponAnimationFamily;
import com.guoche.teyvat_equipment.combat.runtime.BetterCombatWeapons;
import com.guoche.teyvat_equipment.combat.runtime.CombatDamage;
import com.guoche.teyvat_equipment.combat.runtime.CombatLifecycle;
import com.guoche.teyvat_equipment.combat.runtime.CombatRuntime;
import com.guoche.teyvat_equipment.item.EquipmentSword;
import com.guoche.teyvat_equipment.item.SkillWeapon;
import com.guoche.teyvat_equipment.state.WeaponGrowth;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class CombatEvents {
    private static final UUID POLEARM_REACH = UUID.nameUUIDFromBytes(
            TeyvatEquipment.id("polearm_reach").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));

    private static final UUID CLAYMORE_REACH = UUID.nameUUIDFromBytes(
            TeyvatEquipment.id("claymore_reach").toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));

    private CombatEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attack(AttackEntityEvent event) {
        if (CombatRuntime.usesCustomMelee(event.getEntity().getMainHandItem())) {
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) CombatDamage.beginMelee(player, event.getTarget());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void critical(CriticalHitEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            boolean critical = event.getResult() == Event.Result.ALLOW
                    || event.getResult() == Event.Result.DEFAULT && event.isVanillaCritical();
            CombatDamage.updateCritical(player, event.getTarget(), critical);
        }
    }

    @SubscribeEvent
    public static void incomingDamage(LivingHurtEvent event) {
        event.setAmount(CombatDamage.incoming(event.getEntity(), event.getSource(), event.getAmount()));
    }

    @SubscribeEvent
    public static void arrowImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof AbstractArrow arrow && arrow.level() instanceof ServerLevel
                && CombatRuntime.arrowImpact(arrow, event.getRayTraceResult())) {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
        }
    }

    @SubscribeEvent
    public static void weaponAttributes(ItemAttributeModifierEvent event) {
        if (event.getSlotType() != EquipmentSlot.MAINHAND) return;
        var definition = SkillWeapon.definition(event.getItemStack());
        if (definition == null) return;
        if (definition.animationFamily() == WeaponAnimationFamily.POLEARM
                && !BetterCombatWeapons.hasAttacks(event.getItemStack())) {
            event.addModifier(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(POLEARM_REACH, "Polearm reach",
                    definition.stars() == 5 ? 2 : 1.5, AttributeModifier.Operation.ADDITION));
        }
        if (definition.animationFamily() == WeaponAnimationFamily.CLAYMORE && definition.stars() == 5
                && !BetterCombatWeapons.hasAttacks(event.getItemStack())) {
            event.addModifier(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(CLAYMORE_REACH, "Claymore reach",
                    1, AttributeModifier.Operation.ADDITION));
        }
        var growth = WeaponGrowth.read(event.getItemStack());
        double refinement = (growth.refinement() - 1.0) / Math.max(1, definition.maxRefinement() - 1);
        if (growth.enhancement() == 0 && refinement == 0) return;
        var original = event.getOriginalModifiers();
        for (var entry : List.copyOf(original.entries())) {
            var attribute = entry.getKey();
            var modifier = entry.getValue();
            if (!EquipmentSword.isBaseAttackModifier(attribute, modifier)) continue;
            double bonus = attribute == Attributes.ATTACK_DAMAGE
                    ? 0.5 * growth.enhancement() + 2 * refinement
                    : definition.enhancementAttackSpeed() * growth.enhancement() + .2 * refinement;
            if (event.removeModifier(attribute, modifier)) {
                event.addModifier(attribute, new AttributeModifier(modifier.getId(), modifier.getName(),
                        modifier.getAmount() + bonus, modifier.getOperation()));
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) CombatRuntime.tick(level);
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) CombatLifecycle.tickPlayer(player);
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && CombatRuntime.protectFall(player)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) CombatLifecycle.leave(player);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) CombatLifecycle.leave(player);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) CombatLifecycle.leave(player);
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) CombatLifecycle.unload(level);
    }
}
