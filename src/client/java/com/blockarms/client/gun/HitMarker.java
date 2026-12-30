package com.blockarms.client.gun;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Little diagonal ticks around the crosshair when your bullet lands. Red means a kill. */
public final class HitMarker {
	private static int ticks;
	private static boolean kill;

	static void show(boolean killed) {
		kill = killed || (ticks > 0 && kill);
		ticks = killed ? 10 : 6;
	}

	static void tick() {
		if (ticks > 0) {
			ticks--;
		}
	}

	public static void draw(GuiGraphicsExtractor graphics) {
		if (ticks <= 0) {
			return;
		}

		int x = graphics.guiWidth() / 2;
		int y = graphics.guiHeight() / 2;
		int colour = kill ? 0xFFFF3030 : 0xFFFFFFFF;

		for (int i = 4; i < 8; i++) {
			graphics.fill(x - i - 1, y - i - 1, x - i, y - i, colour);
			graphics.fill(x + i, y - i - 1, x + i + 1, y - i, colour);
			graphics.fill(x - i - 1, y + i, x - i, y + i + 1, colour);
			graphics.fill(x + i, y + i, x + i + 1, y + i + 1, colour);
		}
	}
}
