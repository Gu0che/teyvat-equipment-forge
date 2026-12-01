package com.guoche.teyvat_equipment.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.guoche.teyvat_equipment.combat.definition.WeaponDefinition;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class WeaponAttributes {
    private static final double PLAYER_BASE_DAMAGE = 1;
    private static final float PLAYER_BASE_ATTACK_SPEED = 4;

    private WeaponAttributes() {}

    static double damageModifier(WeaponDefinition definition) {
        return definition.attackDamage() - PLAYER_BASE_DAMAGE;
    }

    static Multimap<Attribute, AttributeModifier> mainHand(WeaponDefinition definition, UUID damageId, UUID speedId) {
        var attributes = ImmutableMultimap.<Attribute, AttributeModifier>builder().put(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(damageId, "Weapon modifier", damageModifier(definition),
                        AttributeModifier.Operation.ADDITION));
        float speed = definition.attackSpeed() - PLAYER_BASE_ATTACK_SPEED;
        if (speed != 0) {
            attributes.put(Attributes.ATTACK_SPEED, new AttributeModifier(speedId, "Weapon modifier", speed,
                    AttributeModifier.Operation.ADDITION));
        }
        return attributes.build();
    }
}
