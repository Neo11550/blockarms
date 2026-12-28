package com.blockarms.client;

import com.blockarms.ModEntities;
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
		GunInput.initialize();
		ThreatHud.initialize();
		WoundSway.initialize();
		BleedHud.initialize();
		ParticleProviderRegistry.getInstance().register(ModParticles.BLOOD, BloodParticle.Provider::new);
		EntityRendererRegistry.register(ModEntities.BULLET, ThrownItemRenderer::new);
		ArmorRenderer.register(new ScrambleHelmetRenderer(), ModItems.SCRAMBLE_HELMET);

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString().equals("minecraft:enderman")) {
				registrationHelper.register(new EnderCensorLayer((RenderLayerParent) entityRenderer));
			}
		});
	}
}
