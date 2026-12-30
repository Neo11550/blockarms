package com.blockarms.client;

import com.blockarms.BulletHolderMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

class BulletHolderScreen extends AbstractContainerScreen<BulletHolderMenu> {
	BulletHolderScreen(BulletHolderMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 136);
		this.inventoryLabelY = 42;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
		super.extractBackground(graphics, mouseX, mouseY, partial);
		int x = this.leftPos;
		int y = this.topPos;
		// A canvas ammo pouch: light panel, dark olive strip behind the ammunition.
		graphics.fill(x - 1, y - 1, x + this.imageWidth + 1, y + this.imageHeight + 1, 0xFF1C1F17);
		graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6BC);
		graphics.fill(x + 12, y + 16, x + 164, y + 39, 0xFF4D5538);
		graphics.fill(x + 12, y + 16, x + 164, y + 18, 0xFFC9A23A);

		for (Slot slot : this.menu.slots) {
			int sx = x + slot.x;
			int sy = y + slot.y;
			graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
			graphics.fill(sx, sy, sx + 17, sy + 17, 0xFFFFFFFF);
			graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
		}
	}
}
