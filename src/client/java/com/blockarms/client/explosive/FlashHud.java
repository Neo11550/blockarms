package com.blockarms.client.explosive;

import com.blockarms.BlockArms;
import com.blockarms.ModEffects;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.Minecraft;

/** The white-out after a flashbang, fading as it wears off. */
public final class FlashHud {
	public static void initialize() {
		HudElementRegistry.addLast(BlockArms.id("flashed"), (graphics, delta) -> {
			var player = Minecraft.getInstance().player;
			var flash = player == null ? null : player.getEffect(ModEffects.FLASHED);

			if (flash == null) {
				return;
			}

			// Solid white at first, clearing over the last two seconds.
			int alpha = (int) (Math.min(1.0F, flash.getDuration() / 40.0F) * 250);
			graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), alpha << 24 | 0xFFFFFF);
		});
	}

	private FlashHud() {
	}
}
