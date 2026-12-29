package com.blockarms.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;
import com.blockarms.ModEntities;
import com.blockarms.ModMenus;
import com.blockarms.client.gun.AmmoHud;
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
		ThreatHud.initialize();
		WoundSway.initialize();
		BleedHud.initialize();
		ParticleProviderRegistry.getInstance().register(ModParticles.BLOOD, BloodParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.CASING, CasingParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(ModParticles.SHELL_CASING, CasingParticle.Provider::new);
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN,
				ModMenus.BULLET_HOLDER, BulletHolderScreen::new);
		EntityRendererRegistry.register(ModEntities.BULLET, ThrownItemRenderer::new);
		EntityRendererRegistry.register(ModEntities.BARRIER, BarrierRenderer::new);
		ArmorRenderer.register(new ScrambleHelmetRenderer(), ModItems.SCRAMBLE_HELMET);

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString().equals("minecraft:enderman")) {
				registrationHelper.register(new EnderCensorLayer((RenderLayerParent) entityRenderer));
			}
		});
	}
}
