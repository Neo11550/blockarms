package com.blockarms;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModParticles {
	public static final SimpleParticleType BLOOD = Registry.register(BuiltInRegistries.PARTICLE_TYPE,
			BlockArms.id("blood"), FabricParticleTypes.simple());

	public static final SimpleParticleType CASING = Registry.register(BuiltInRegistries.PARTICLE_TYPE,
			BlockArms.id("casing"), FabricParticleTypes.simple());
	public static final SimpleParticleType SHELL_CASING = Registry.register(BuiltInRegistries.PARTICLE_TYPE,
			BlockArms.id("shell_casing"), FabricParticleTypes.simple());

	public static void initialize() {
	}
}
