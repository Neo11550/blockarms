package com.blockarms.client;

import com.blockarms.ModItems;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;

import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.core.registries.BuiltInRegistries;

public class BlockArmsClient implements ClientModInitializer {
	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void onInitializeClient() {
		ArmorRenderer.register(new ScrambleHelmetRenderer(), ModItems.SCRAMBLE_HELMET);

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString().equals("minecraft:enderman")) {
				registrationHelper.register(new EnderCensorLayer((RenderLayerParent) entityRenderer));
			}
		});
	}
}
