package com.blockarms;

import com.blockarms.mob.ModMobs;
import com.blockarms.gear.Gear;
import com.blockarms.radio.Radio;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

public class BlockArms implements ModInitializer {
	public static final String MOD_ID = "blockarms";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModSounds.initialize();
		ModItems.initialize();
		ModEntities.initialize();
		ModParticles.initialize();
		ModEffects.initialize();
		ModMenus.initialize();
		Radio.initialize();
		Gear.initialize();
		ModMobs.initialize();
		GunControls.initialize();
		Threats.initialize();
		Robbery.initialize();
		com.blockarms.defense.Defenses.initialize();
		com.blockarms.explosive.Explosives.initialize();
		Recipes.initialize();
		com.blockarms.play.PlayItems.initialize();
	}
}
