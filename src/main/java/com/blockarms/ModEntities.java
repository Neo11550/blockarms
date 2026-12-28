package com.blockarms;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	private static final ResourceKey<EntityType<?>> BULLET_KEY = ResourceKey.create(Registries.ENTITY_TYPE, BlockArms.id("bullet"));

	public static final EntityType<BulletEntity> BULLET = Registry.register(BuiltInRegistries.ENTITY_TYPE, BULLET_KEY,
			EntityType.Builder.<BulletEntity>of(BulletEntity::new, MobCategory.MISC)
					.sized(0.15F, 0.15F)
					.clientTrackingRange(10)
					.updateInterval(1)
					.build(BULLET_KEY));

	public static void initialize() {
	}
}
