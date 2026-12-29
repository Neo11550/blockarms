package com.blockarms.client;

import com.blockarms.BlockArms;
import com.blockarms.GunItem;
import com.blockarms.ReloadPayload;
import com.blockarms.TriggerPayload;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;

import net.minecraft.client.KeyMapping;

/** Left mouse fires the gun instead of punching or mining; R reloads. */
final class GunInput {
	private static boolean held;
	static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(BlockArms.id("guns"));

	static void initialize() {
		KeyMapping reload = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.blockarms.reload",
				InputConstants.Type.KEYBOARD, InputConstants.KEY_R, CATEGORY));

		ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
			if (!(player.getMainHandItem().getItem() instanceof GunItem)) {
				return false;
			}

			if (!held && !player.isSpectator()) {
				held = true;
				ClientPlayNetworking.send(new TriggerPayload(true));
			}

			return true;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null) {
				held = false;
				return;
			}

			if (held && (!client.options.keyAttack.isDown() || !(client.player.getMainHandItem().getItem() instanceof GunItem))) {
				held = false;
				ClientPlayNetworking.send(new TriggerPayload(false));
			}

			while (reload.consumeClick()) {
				if (client.player.getMainHandItem().getItem() instanceof GunItem) {
					ClientPlayNetworking.send(ReloadPayload.INSTANCE);
				}
			}
		});
	}

	private GunInput() {
	}
}
