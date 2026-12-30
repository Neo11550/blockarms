package com.blockarms.client.radio;

import java.util.ArrayList;
import java.util.List;

import com.blockarms.BlockArms;
import com.blockarms.radio.Radio;
import com.blockarms.radio.RadioMessagePayload;
import com.blockarms.radio.WalkieTalkieItem;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Keeps the radio log, shows the latest lines on the right, and opens the panel. */
public final class RadioClient {
	static final class Line {
		final String sender;
		final String message;
		final String channel;
		final long at;

		Line(String channel, String sender, String message) {
			this.channel = channel;
			this.sender = sender;
			this.message = message;
			this.at = System.currentTimeMillis();
		}

		Component text() {
			return this.sender.isEmpty() ? Component.literal(this.message) : Component.literal(this.sender + ": " + this.message);
		}

		int colour() {
			return this.sender.isEmpty() ? 0xFF8FBF6F : 0xFFE8ECE4;
		}
	}

	static final List<Line> LOG = new ArrayList<>();

	public static void initialize(KeyMapping.Category category) {
		KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.blockarms.radio",
				InputConstants.Type.KEYBOARD, InputConstants.KEY_Y, category));
		WalkieTalkieItem.openPanel = RadioClient::open;

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (open.consumeClick()) {
				open();
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(RadioMessagePayload.TYPE, (payload, context) -> {
			LOG.add(new Line(payload.channel(), payload.sender(), payload.message()));

			if (LOG.size() > 60) {
				LOG.remove(0);
			}
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> LOG.clear());
		HudElementRegistry.addLast(BlockArms.id("radio"), (graphics, delta) -> draw(graphics));
	}

	private static void open() {
		Minecraft client = Minecraft.getInstance();

		if (client.player != null && Radio.walkie(client.player) != null) {
			client.setScreenAndShow(new RadioScreen());
		}
	}

	/** The newest few messages, right of the screen, fading after a while. */
	private static void draw(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null || LOG.isEmpty() || RadioScreen.isOpen() || Radio.walkie(client.player) == null) {
			return;
		}

		Font font = client.font;
		int width = Math.min(150, graphics.guiWidth() / 3);
		int x = graphics.guiWidth() - width - 4;
		int y = graphics.guiHeight() / 2 + 40;
		long now = System.currentTimeMillis();
		int shown = 0;

		for (int i = LOG.size() - 1; i >= 0 && shown < 4; i--) {
			Line line = LOG.get(i);
			long age = now - line.at;

			if (age > 9000) {
				break;
			}

			float fade = Math.min(1.0F, (9000 - age) / 1500.0F);
			List<FormattedCharSequence> rows = font.split(line.text(), width - 10);
			int height = rows.size() * 10 + 4;
			y -= height + 2;
			shown++;
			graphics.fill(x, y, x + width, y + height, (int) (fade * 0xB0) << 24 | 0x0B0F0A);
			graphics.fill(x, y, x + 2, y + height, (int) (fade * 0xFF) << 24 | 0x8FBF6F);

			for (int row = 0; row < rows.size(); row++) {
				graphics.text(font, rows.get(row), x + 6, y + 3 + row * 10, (int) (fade * 0xFF) << 24 | (line.colour() & 0xFFFFFF));
			}
		}
	}

	private RadioClient() {
	}
}
