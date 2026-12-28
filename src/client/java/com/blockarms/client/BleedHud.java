package com.blockarms.client;

import com.blockarms.BlockArms;
import com.blockarms.ModEffects;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A thin pulsing red edge while you are bleeding. The middle of the screen stays clear. */
final class BleedHud {
	static void initialize() {
		HudElementRegistry.addLast(BlockArms.id("bleeding"), (graphics, delta) -> draw(graphics));
	}

	private static void draw(GuiGraphicsExtractor graphics) {
		var player = Minecraft.getInstance().player;

		if (player == null || !player.hasEffect(ModEffects.BLEEDING)) {
			return;
		}

		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		double pulse = 0.7 + 0.3 * Math.sin(System.currentTimeMillis() / 220.0);

		for (int i = 0; i < 7; i++) {
			int colour = (int) (pulse * (7 - i) * 20) << 24 | 0x8A0000;
			int in = i * 2;
			graphics.fill(in, in, width - in, in + 2, colour);
			graphics.fill(in, height - in - 2, width - in, height - in, colour);
			graphics.fill(in, in + 2, in + 2, height - in - 2, colour);
			graphics.fill(width - in - 2, in + 2, width - in, height - in - 2, colour);
		}
	}

	private BleedHud() {
	}
}
