package com.blockarms.client;

import com.blockarms.GunItem;
import com.blockarms.ModEffects;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.player.LocalPlayer;

/** With a wounded arm the aim wanders while you hold a gun. */
final class WoundSway {
	private static int time;
	private static float lastYaw;
	private static float lastPitch;

	static void initialize() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			LocalPlayer player = client.player;

			if (player == null || !player.hasEffect(ModEffects.ARM_WOUND) || !(player.getMainHandItem().getItem() instanceof GunItem)) {
				lastYaw = 0;
				lastPitch = 0;
				return;
			}

			time++;
			// Apply only the change since last tick, so the view sways without drifting away.
			float yaw = (float) (Math.sin(time * 0.42) * 2.2 + Math.sin(time * 1.3) * 0.8);
			float pitch = (float) (Math.sin(time * 0.31 + 1.0) * 1.6 + Math.sin(time * 1.7) * 0.6);
			player.setYRot(player.getYRot() + yaw - lastYaw);
			player.setXRot(Math.clamp(player.getXRot() + pitch - lastPitch, -90.0F, 90.0F));
			lastYaw = yaw;
			lastPitch = pitch;
		});
	}

	private WoundSway() {
	}
}
