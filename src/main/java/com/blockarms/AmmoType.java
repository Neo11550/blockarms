package com.blockarms;

import net.minecraft.world.item.Item;

public enum AmmoType {
	SMALL, RIFLE, HEAVY, SHELL;

	public Item item() {
		return switch (this) {
			case SMALL -> ModItems.SMALL_ROUNDS;
			case RIFLE -> ModItems.RIFLE_ROUNDS;
			case HEAVY -> ModItems.HEAVY_ROUNDS;
			case SHELL -> ModItems.SHOTGUN_SHELLS;
		};
	}
}
