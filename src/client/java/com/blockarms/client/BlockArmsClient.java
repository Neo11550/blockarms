package com.blockarms.client;

import net.minecraft.client.gui.screens.MenuScreens;
import com.blockarms.ModEntities;
import com.blockarms.ModMenus;
import com.blockarms.client.gear.GearClient;
import com.blockarms.client.gun.AmmoHud;
import com.blockarms.client.mob.GunnerRenderer;
import com.blockarms.mob.ModMobs;
import com.blockarms.client.radio.RadioClient;
import com.blockarms.client.wall.BarrierRenderer;
import com.blockarms.client.gun.CasingParticle;
import com.blockarms.client.gun.GunAnim;
import com.blockarms.ModItems;

import com.blockarms.ModParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;

import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;

public class BlockArmsClient implements ClientModInitializer {
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void onInitializeClient() {
		GunAnim.initialize();
		GunInput.initialize();
		AmmoHud.initialize();
		RadioClient.initialize(GunInput.CATEGORY);
		GearClient.initialize(GunInput.CATEGORY);
		ThreatHud.initialize();
		WoundSway.initialize();
		BleedHud.initialize();
		ParticleProviderRegistry.getInstance().register(ModParticles.BLOOD, BloodParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.CASING, CasingParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.SHELL_CASING, CasingParticle.Provider::new);
		MenuScreens.register(ModMenus.BULLET_HOLDER, BulletHolderScreen::new);
		EntityRendererRegistry.register(ModEntities.BULLET, ThrownItemRenderer::new);
		EntityRendererRegistry.register(ModEntities.BARRIER, BarrierRenderer::new);

		for (com.blockarms.defense.TurretType kind : com.blockarms.defense.TurretType.values()) {
			EntityRendererRegistry.register(com.blockarms.defense.Defenses.entity(kind), com.blockarms.client.defense.DefenseRenderer::new);
		}

		EntityRendererRegistry.register(com.blockarms.defense.Defenses.CANNON_ENTITY, com.blockarms.client.defense.DefenseRenderer::new);
		EntityRendererRegistry.register(com.blockarms.defense.Defenses.CANNONBALL_ENTITY, net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
		EntityRendererRegistry.register(com.blockarms.play.PlayItems.TARGET_ENTITY, com.blockarms.client.play.TargetRenderer::new);
		EntityRendererRegistry.register(ModMobs.THUG, context -> new GunnerRenderer<>(context, "thug"));
		EntityRendererRegistry.register(ModMobs.RAIDER, context -> new GunnerRenderer<>(context, "raider"));
		EntityRendererRegistry.register(ModMobs.MERCENARY, context -> new GunnerRenderer<>(context, "mercenary"));
		EntityRendererRegistry.register(ModMobs.JUGGERNAUT, context -> new GunnerRenderer<>(context, "juggernaut"));
		EntityRendererRegistry.register(ModMobs.WARLORD, context -> new GunnerRenderer<>(context, "warlord"));
		EntityRendererRegistry.register(ModMobs.BODYGUARD, context -> new GunnerRenderer<>(context, "bodyguard"));
		ArmorRenderer.register(new ScrambleHelmetRenderer(), ModItems.SCRAMBLE_HELMET);
		EntityRendererRegistry.register(com.blockarms.explosive.Explosives.GRENADE_ENTITY, ThrownItemRenderer::new);
		EntityRendererRegistry.register(com.blockarms.explosive.Explosives.FLASHBANG_ENTITY, ThrownItemRenderer::new);
		EntityRendererRegistry.register(com.blockarms.explosive.Explosives.LANDMINE_ENTITY, com.blockarms.client.explosive.LandmineRenderer::new);
		com.blockarms.client.explosive.FlashHud.initialize();

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString().equals("minecraft:enderman")) {
				registrationHelper.register(new EnderCensorLayer((RenderLayerParent) entityRenderer));
			}
		});
	}
}
