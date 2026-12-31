package com.blockarms.client.gun;

import com.blockarms.Ammo;
import com.blockarms.BlockArms;
import com.blockarms.GunItem;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Rounds in the gun and spare rounds, bottom right, plus the reload bar and hit marker. */
public final class AmmoHud {
	public static void initialize() {
		HudElementRegistry.addLast(BlockArms.id("ammo"), (graphics, delta) -> draw(graphics, delta.getGameTimeDeltaPartialTick(false)));
	}

	private static void draw(GuiGraphicsExtractor graphics, float partial) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		HitMarker.draw(graphics);

		if (player == null || player.isSpectator()) {
			return;
		}

		ItemStack stack = player.getMainHandItem();

		if (!(stack.getItem() instanceof GunItem gun)) {
			return;
		}

		Font font = client.font;
		int right = graphics.guiWidth() - 8;
		int bottom = graphics.guiHeight() - 8;
		int loaded = GunItem.loaded(stack);
		String big = gun.endless() ? "∞" : String.valueOf(loaded);
		String small = gun.endless() ? "" : " / " + (player.hasInfiniteMaterials() ? "∞" : String.valueOf(Ammo.count(player, gun.spec().ammo())));
		int width = Math.max(92, font.width(stack.getHoverName()) + 12);

		// On a narrow screen a long gun name would cover the hunger bar, so the panel moves up above it.
		if (right - width < graphics.guiWidth() / 2 + 94) {
			bottom -= 46;
		}


		graphics.fill(right - width, bottom - 30, right, bottom, 0x90000000);
		graphics.fill(right - width, bottom - 30, right - width + 2, bottom, 0xFFF2C230);
		graphics.text(font, stack.getHoverName(), right - width + 7, bottom - 25, 0xFFB8BCC4);
		int x = right - width + 7;
		graphics.text(font, big, x, bottom - 12, loaded == 0 ? 0xFFFF4040 : loaded * 4 <= gun.spec().magazine() ? 0xFFFFB030 : 0xFFFFFFFF);
		graphics.text(font, small, x + font.width(big), bottom - 12, 0xFF8A8F99);

		float reload = GunAnim.reloadProgress(player.getId(), partial);

		if (reload >= 0) {
			int centre = graphics.guiWidth() / 2;
			int y = graphics.guiHeight() / 2 + 18;
			graphics.fill(centre - 31, y - 1, centre + 31, y + 4, 0xA0000000);
			graphics.fill(centre - 30, y, centre - 30 + (int) (60 * reload), y + 3, 0xFFF2C230);
			graphics.centeredText(font, Component.translatable("hud.blockarms.reloading"), centre, y + 7, 0xFFE0E0E0);
		} else if (loaded == 0) {
			graphics.centeredText(font, Component.translatable("hud.blockarms.empty"), graphics.guiWidth() / 2,
					graphics.guiHeight() / 2 + 16, 0xFFFF5050);
		}
	}

	private AmmoHud() {
	}
}
