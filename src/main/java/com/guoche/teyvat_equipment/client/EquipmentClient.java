package com.guoche.teyvat_equipment.client;

import com.guoche.teyvat_equipment.TeyvatEquipment;
import com.guoche.teyvat_equipment.client.animation.BetterCombatPose;
import com.guoche.teyvat_equipment.client.animation.BowPresentation;
import com.guoche.teyvat_equipment.client.animation.CatalystPresentation;
import com.guoche.teyvat_equipment.client.render.BakeKurageRenderer;
import com.guoche.teyvat_equipment.client.render.SandroneAttackEffectRenderer;
import com.guoche.teyvat_equipment.client.render.TeaChairRenderer;
import com.guoche.teyvat_equipment.client.render.SourcewaterDropletRenderer;
import com.guoche.teyvat_equipment.client.particle.TomeSonicBoomParticle;
import com.guoche.teyvat_equipment.network.CatalystNetwork;
import com.guoche.teyvat_equipment.client.render.IcePearlRenderer;
import com.guoche.teyvat_equipment.item.EquipmentBow;
import com.guoche.teyvat_equipment.network.BowDrawNetwork;
import com.guoche.teyvat_equipment.client.animation.ClaymorePresentation;
import com.guoche.teyvat_equipment.client.particle.JadeDashCue;
import com.guoche.teyvat_equipment.client.particle.PinesRingParticles;
import com.guoche.teyvat_equipment.client.particle.WindGustParticle;
import com.guoche.teyvat_equipment.client.render.PinesSwordRenderer;
import com.guoche.teyvat_equipment.client.render.RaidenEffectRenderer;
import com.guoche.teyvat_equipment.combat.definition.WeaponDefinitions;
import com.guoche.teyvat_equipment.combat.raiden.RaidenAbility;
import com.guoche.teyvat_equipment.network.PinesRingNetwork;
import net.minecraft.client.renderer.entity.NoopRenderer;
import com.guoche.teyvat_equipment.client.particle.JadeSonicBoomParticle;
import com.guoche.teyvat_equipment.client.render.EnergyParticleRenderer;
import com.guoche.teyvat_equipment.network.SkillPoseNetwork;
import com.guoche.teyvat_equipment.network.QuickBurstNetwork;
import com.guoche.teyvat_equipment.client.input.QuickBurstInput;
import com.guoche.teyvat_equipment.crafting.EnhancementRecipe;
import com.guoche.teyvat_equipment.item.SkillWeapon;
import com.guoche.teyvat_equipment.item.WeaponTooltipLayout;
import com.guoche.teyvat_equipment.item.display.EnergyBarContext;
import com.guoche.teyvat_equipment.registry.EquipmentRegistries;
import com.guoche.teyvat_equipment.state.WeaponGrowth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.locale.Language;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = TeyvatEquipment.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class EquipmentClient {
    private EquipmentClient() {}

    @SubscribeEvent
    public static void models(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CatalystNetwork.installPoseListener(CatalystPresentation::receivePose);
            BowDrawNetwork.installReleasedListener(packet -> BowPresentation.released(packet.entityId(), packet.slot(), packet.weapon()));
            PinesRingNetwork.installListener(PinesRingParticles::show);
            QuickBurstNetwork.installAcceptedListener(QuickBurstInput::accepted);
            SkillPoseNetwork.installMeleePlayback(pose -> {
                if (pose.pose() == SkillPoseNetwork.SkillPose.CLAYMORE_SKILL || pose.pose() == SkillPoseNetwork.SkillPose.CLAYMORE_BURST) {
                    ClaymorePresentation.skillPose(pose.entityId(), pose.pose() == SkillPoseNetwork.SkillPose.CLAYMORE_BURST);
                    return;
                }
                if (pose.pose() == SkillPoseNetwork.SkillPose.JADE_DASH) JadeDashCue.play(pose.entityId());
                BetterCombatPose.skillAttack(pose.entityId());
            });
            EnergyBarContext.setLevelSupplier(() -> Minecraft.getInstance().level);
            EquipmentRegistries.WEAPONS.values().forEach(weapon -> ItemProperties.register(weapon.get(),
                    TeyvatEquipment.id("fully_upgraded"), (stack, level, entity, seed) ->
                            WeaponGrowth.fullyUpgraded(stack) ? 1 : 0));
            for (var weapon : EquipmentRegistries.WEAPONS.values()) {
                if (!(weapon.get() instanceof EquipmentBow bow)) continue;
                ItemProperties.register(bow, TeyvatEquipment.id("pull"), (stack, level, entity, seed) -> BowPresentation.pull(stack, entity));
                ItemProperties.register(bow, TeyvatEquipment.id("pulling"), (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1 : 0);
                ItemProperties.register(bow, TeyvatEquipment.id("special_charge"), (stack, level, entity, seed) -> BowPresentation.specialCharge(stack, entity));
            }
            ItemProperties.register(EquipmentRegistries.WEAPONS.get(WeaponDefinitions.RAIDEN).get(),
                    TeyvatEquipment.id("raiden_burst"), (stack, level, entity, seed) ->
                            level != null && RaidenAbility.dreamsword(stack, level.getGameTime()) ? 1 : 0);
        });
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(EquipmentRegistries.TOME_SONIC_BOOM.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new TomeSonicBoomParticle(level, x, y, z, sprites));
        event.registerSpriteSet(EquipmentRegistries.WIND_GUST.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new WindGustParticle(level, x, y, z, sprites));
        event.registerSpriteSet(EquipmentRegistries.JADE_SONIC_BOOM.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new JadeSonicBoomParticle(level, x, y, z, sprites));
    }

    @SubscribeEvent
    public static void entities(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EquipmentRegistries.TEA_CHAIR.get(), TeaChairRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.SANDRONE_ATTACK.get(), SandroneAttackEffectRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.BAKE_KURAGE.get(), BakeKurageRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.SOURCEWATER_DROPLET.get(), SourcewaterDropletRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.ICE_LOTUS.get(), NoopRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.ICE_PEARL.get(), IcePearlRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.ELEMENTAL_PARTICLE.get(), EnergyParticleRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.FROSTFLAKE_STORM.get(), NoopRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.FROST_BLOOM.get(), NoopRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.WIND_UPDRAFT.get(), NoopRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.AUTUMN_FIELD.get(), NoopRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.PINES_SWORD.get(), PinesSwordRenderer::new);
        event.registerEntityRenderer(EquipmentRegistries.RAIDEN_EFFECT.get(), RaidenEffectRenderer::new);
    }

    @EventBusSubscriber(modid = TeyvatEquipment.MOD_ID, value = Dist.CLIENT)
    public static final class Tooltips {
        private Tooltips() {}

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void append(ItemTooltipEvent event) {
            var stack = event.getItemStack();
            if (SkillWeapon.definition(stack) == null) return;
            String key = stack.getDescriptionId() + ".desc";
            var language = Language.getInstance();
            var level = event.getEntity() == null ? Minecraft.getInstance().level : event.getEntity().level();
            WeaponTooltipLayout.append(stack, event.getToolTip(),
                    language.has(key) ? language.getOrDefault(key) : null, Screen.hasShiftDown(),
                    level == null ? null : EnhancementRecipe.find(level));
        }
    }
}
