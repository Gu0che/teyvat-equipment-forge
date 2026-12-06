package com.guoche.teyvat_equipment.platform.forge;

import com.guoche.teyvat_equipment.combat.runtime.CombatDamage;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Separates nested hits and reports damage after Forge has settled health and absorption. */
public final class DamageSettlement {
    private static final ThreadLocal<Deque<DamageSettlement>> HITS = ThreadLocal.withInitial(ArrayDeque::new);
    private float absorbed;
    private float damage;

    private DamageSettlement() {}

    public static void begin() {
        HITS.get().push(new DamageSettlement());
    }

    public static void absorb(LivingEntity victim, float remaining) {
        float before = victim.getAbsorptionAmount();
        victim.setAbsorptionAmount(remaining);
        HITS.get().element().absorbed = before - victim.getAbsorptionAmount();
    }

    public static float recordHealthDamage(float amount) {
        // Read the committed amount from vanilla's combat tracker call. Other mods can move the Forge damage event.
        HITS.get().element().damage = amount;
        return amount;
    }

    public static void finish(LivingEntity victim, DamageSource source) {
        var hits = HITS.get();
        var hit = hits.pop();
        if (hits.isEmpty()) HITS.remove();
        CombatDamage.confirm(victim, source, hit.damage, hit.absorbed);
    }
}
