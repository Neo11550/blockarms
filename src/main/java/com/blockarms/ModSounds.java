package com.blockarms;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Each gun also registers its own "shot_name" and "reload_name" (see GunItem). */
public final class ModSounds {
	public static final SoundEvent EMPTY = register("empty");
	public static final SoundEvent RADIO_IN = register("radio_in");
	public static final SoundEvent RADIO_OUT = register("radio_out");
	public static final SoundEvent RADIO_TUNE = register("radio_tune");
	public static final SoundEvent WALL_DEPLOY = register("wall_deploy");
	public static final SoundEvent HIT = register("hit");
	public static final SoundEvent ATTACH = register("attach");

	static SoundEvent register(String name) {
		Identifier id = BlockArms.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void initialize() {
	}
}
