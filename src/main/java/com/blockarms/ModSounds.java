package com.blockarms;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent SHOT_PISTOL = register("shot_pistol");
	public static final SoundEvent SHOT_SMG = register("shot_smg");
	public static final SoundEvent SHOT_RIFLE = register("shot_rifle");
	public static final SoundEvent SHOT_SNIPER = register("shot_sniper");
	public static final SoundEvent SHOT_SHOTGUN = register("shot_shotgun");
	public static final SoundEvent RELOAD = register("reload");
	public static final SoundEvent EMPTY = register("empty");

	private static SoundEvent register(String name) {
		Identifier id = BlockArms.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void initialize() {
	}
}
