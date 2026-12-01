package com.guoche.teyvat_equipment.item;

import com.google.common.collect.Multimap;
import com.guoche.teyvat_equipment.client.animation.WeaponEquipAnimation;
import com.guoche.teyvat_equipment.client.model.TranscendenceModels;
import com.guoche.teyvat_equipment.combat.definition.WeaponDefinition;
import com.guoche.teyvat_equipment.combat.feedback.WeaponFeedback;
import com.guoche.teyvat_equipment.combat.runtime.CombatRuntime;
import com.guoche.teyvat_equipment.combat.runtime.WeaponAbility;
import com.guoche.teyvat_equipment.item.display.WeaponSlotDisplay;
import com.guoche.teyvat_equipment.state.StackDisplay;
import com.guoche.teyvat_equipment.state.PlayerCombatState;
import com.guoche.teyvat_equipment.state.WeaponGrowth;
import java.util.List;
import java.util.function.Consumer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public sealed class EquipmentSword extends SwordItem implements SkillWeapon permits EquipmentSword.Transcendence {
    private static final int HELD_USE_DURATION = 72000;
    private final WeaponDefinition definition;
    private final Multimap<Attribute, AttributeModifier> attributes;

    public EquipmentSword(WeaponDefinition definition) {
        super(definition.tier(), 0, definition.attackSpeed() - 4, new UndamageableProperties().fireResistant());
        this.definition = definition;
        this.attributes = WeaponAttributes.mainHand(definition, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? attributes : super.getDefaultAttributeModifiers(slot);
    }

    public static boolean isBaseAttackModifier(Attribute attribute, AttributeModifier modifier) {
        return modifier.getOperation() == AttributeModifier.Operation.ADDITION
                && (attribute == Attributes.ATTACK_DAMAGE && BASE_ATTACK_DAMAGE_UUID.equals(modifier.getId())
                || attribute == Attributes.ATTACK_SPEED && BASE_ATTACK_SPEED_UUID.equals(modifier.getId()));
    }

    @Override
    public float getDamage() {
        return (float) WeaponAttributes.damageModifier(definition);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // Forge calls this from Item's constructor before the weapon definition is assigned.
        consumer.accept(WeaponEquipAnimation.FIRST_PERSON);
    }

    @Override
    public WeaponDefinition definition() {
        return definition;
    }

    @Override
    public boolean isValidRepairItem(ItemStack weapon, ItemStack material) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getMaxStackSize() == 1;
    }


    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!definition.hasSkills() || hand != InteractionHand.MAIN_HAND || player.isSpectator() || !player.isAlive()) {
            return InteractionResultHolder.pass(stack);
        }
        var ability = CombatRuntime.ability(stack);
        if (!player.isShiftKeyDown() && ability != null && ability.holdTicks() > 0) {
            if (player.isUsingItem()) return InteractionResultHolder.consume(stack);
            if (player instanceof ServerPlayer server) {
                var result = ability.heldUseInput(server, stack);
                if (result != WeaponAbility.SecondaryInput.PASS) {
                    return result == WeaponAbility.SecondaryInput.ACCEPTED
                            ? InteractionResultHolder.consume(stack) : InteractionResultHolder.fail(stack);
                }
                if (!ability.canStart(server, false)) return InteractionResultHolder.fail(stack);
            }
            long readyAt = player instanceof ServerPlayer server ? PlayerCombatState.read(server, stack).skillReadyAt()
                    : StackDisplay.read(stack).skillReadyAt();
            long now = player instanceof ServerPlayer server ? PlayerCombatState.now(server) : level.getGameTime();
            if (readyAt > now || player.isPassenger() || !ability.canBeginHeldUse(player)) {
                return level.isClientSide && !player.isPassenger() && !player.onGround() && readyAt > now
                        && ability.predictsAirborneHeldAction()
                        ? InteractionResultHolder.consume(stack) : InteractionResultHolder.fail(stack);
            }
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            return CombatRuntime.use(serverPlayer, stack, player.isShiftKeyDown())
                    ? InteractionResultHolder.consume(stack) : InteractionResultHolder.fail(stack);
        }
        boolean burst = player.isShiftKeyDown();
        StackDisplay display = StackDisplay.read(stack);
        long readyAt = burst ? display.burstReadyAt() : display.skillReadyAt();
        if (!definition.timing().canCast(display.energy(), readyAt, level.getGameTime(), burst)) {
            return InteractionResultHolder.fail(stack);
        }
        return ability == null || ability.predictsUseSwing(burst, player.onGround())
                ? InteractionResultHolder.success(stack) : InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        var ability = CombatRuntime.ability(stack);
        return ability != null && ability.holdTicks() > 0 ? HELD_USE_DURATION : super.getUseDuration(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(entity instanceof Player player) || player.getUsedItemHand() != InteractionHand.MAIN_HAND) return;
        var ability = CombatRuntime.ability(stack);
        if (ability != null && ability.holdTicks() > 0
                && ability.onHeldUseTick(player, stack, HELD_USE_DURATION - remaining)
                && player instanceof ServerPlayer server) {
            CombatRuntime.castHeld(server, stack);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if (entity instanceof ServerPlayer player && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
            var ability = CombatRuntime.ability(stack);
            if (ability != null && ability.holdTicks() > 0) {
                int elapsed = HELD_USE_DURATION - remaining;
                if (elapsed == ability.holdTicks()) CombatRuntime.castHeld(player, stack);
                else if (elapsed < ability.holdTicks()) CombatRuntime.cast(player, stack, false);
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (holder instanceof ServerPlayer player) {
            WeaponFeedback.inventoryTick(player, stack);
            var ability = CombatRuntime.ability(stack);
            if (ability != null) ability.inventoryTick(player, stack);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return definition.hasSkills() && StackDisplay.read(stack).energy() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        var timing = definition.timing();
        return timing == null ? 0 : (int) Math.round(13 * StackDisplay.read(stack).energy() / timing.capacity());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        var timing = definition.timing();
        return timing == null ? super.getBarColor(stack) : WeaponSlotDisplay.energyBarColor(stack, timing.capacity());
    }

    @Override
    public Component getName(ItemStack stack) {
        return WeaponText.name(super.getName(stack), definition);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flags) {
        WeaponGrowth growth = WeaponGrowth.read(stack);
        lines.add(WeaponText.stars(definition));
        lines.add(WeaponText.refinement(definition, growth));
        lines.add(WeaponText.enhancement(definition, growth));
        if (definition.hasSkills()) {
            lines.add(Component.translatable("tooltip.teyvat_equipment.energy",
                    WeaponText.number(StackDisplay.read(stack).energy()), definition.timing().capacity())
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    public static final class Transcendence extends EquipmentSword {
        public Transcendence(WeaponDefinition definition) {
            super(definition);
        }

        @Override
        public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(TranscendenceModels.ITEM);
        }
    }

    private static final class UndamageableProperties extends Properties {
        @Override
        public Properties durability(int ignored) {
            return stacksTo(1);
        }
    }
}
