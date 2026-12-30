package com.blockarms.client.radio;

import java.util.List;

import com.blockarms.radio.Radio;
import com.blockarms.radio.RadioSendPayload;
import com.blockarms.radio.RadioTunePayload;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** A small chat panel down the right-hand side: messages, a message box, and under it the channel code box. */
class RadioScreen extends Screen {
	private static boolean open;
	private EditBox message;
	private EditBox code;
	private int left;
	private int panelWidth;
	private int top;
	private int bottom;

	RadioScreen() {
		super(Component.translatable("screen.blockarms.radio"));
	}

	static boolean isOpen() {
		return open && Minecraft.getInstance().player != null;
	}

	@Override
	protected void init() {
		open = true;
		this.panelWidth = Math.max(110, Math.min(170, this.width * 2 / 5));
		this.left = this.width - this.panelWidth - 4;
		this.top = 24;
		this.bottom = this.height - 6;
		String typed = this.message == null ? "" : this.message.getValue();
		String typedCode = this.code == null ? "" : this.code.getValue();

		this.message = new EditBox(this.font, this.left + 6, this.bottom - 40, this.panelWidth - 12, 16,
				Component.translatable("screen.blockarms.radio.message"));
		this.message.setMaxLength(Radio.MAX_MESSAGE);
		this.message.setHint(Component.translatable("screen.blockarms.radio.message"));
		this.message.setValue(typed);
		this.code = new EditBox(this.font, this.left + 6, this.bottom - 18, this.panelWidth - 12, 12,
				Component.translatable("screen.blockarms.radio.code"));
		this.code.setMaxLength(Radio.MAX_CODE);
		this.code.setHint(Component.translatable("screen.blockarms.radio.code"));
		this.code.setValue(typedCode);
		addRenderableWidget(this.message);
		addRenderableWidget(this.code);
		setInitialFocus(this.message);
	}

	@Override
	public void removed() {
		open = false;
		super.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/** No darkening: you can still see what is going on. */
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
		graphics.fill(this.left - 1, this.top - 1, this.left + this.panelWidth + 1, this.bottom + 1, 0xFF4D5538);
		graphics.fill(this.left, this.top, this.left + this.panelWidth, this.bottom, 0xD80B0F0A);
		graphics.fill(this.left, this.top, this.left + this.panelWidth, this.top + 15, 0xFF262D1C);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
		super.extractRenderState(graphics, mouseX, mouseY, partial);
		ItemStack walkie = this.minecraft.player == null ? null : Radio.walkie(this.minecraft.player);

		if (walkie == null) {
			return;
		}

		String channel = Radio.channel(walkie);
		graphics.text(this.font, Component.translatable("screen.blockarms.radio.title", channel), this.left + 6, this.top + 4, 0xFFC9E3A4);

		// Newest at the bottom, only what was said on this channel.
		int y = this.bottom - 44;

		for (int i = RadioClient.LOG.size() - 1; i >= 0; i--) {
			RadioClient.Line line = RadioClient.LOG.get(i);

			if (!line.channel.equals(channel)) {
				continue;
			}

			List<FormattedCharSequence> rows = this.font.split(line.text(), this.panelWidth - 12);
			y -= rows.size() * 10 + 3;

			if (y < this.top + 18) {
				break;
			}

			for (int row = 0; row < rows.size(); row++) {
				graphics.text(this.font, rows.get(row), this.left + 6, y + row * 10, line.colour());
			}
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
			if (this.code.isFocused()) {
				if (!Radio.cleanCode(this.code.getValue()).isEmpty()) {
					ClientPlayNetworking.send(new RadioTunePayload(this.code.getValue()));
					this.code.setValue("");
					setFocused(this.message);
				}
			} else if (!this.message.getValue().isBlank()) {
				ClientPlayNetworking.send(new RadioSendPayload(this.message.getValue()));
				this.message.setValue("");
			}

			return true;
		}

		return super.keyPressed(event);
	}
}
