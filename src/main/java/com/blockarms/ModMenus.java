package com.blockarms;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
	public static final MenuType<BulletHolderMenu> BULLET_HOLDER = Registry.register(BuiltInRegistries.MENU,
			BlockArms.id("bullet_holder"), new MenuType<>(BulletHolderMenu::new, FeatureFlagSet.of()));

	public static void initialize() {
	}
}
