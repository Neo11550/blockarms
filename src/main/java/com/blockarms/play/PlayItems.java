package com.blockarms.play;

import com.blockarms.BlockArms;
import com.blockarms.ModItems;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

public final class PlayItems {
	private static final ResourceKey<EntityType<?>> TARGET_KEY = ResourceKey.create(Registries.ENTITY_TYPE, BlockArms.id("target"));

	public static final EntityType<TargetEntity> TARGET_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, TARGET_KEY,
			EntityType.Builder.<TargetEntity>of(TargetEntity::new, MobCategory.MISC)
					.sized(TargetEntity.WIDTH, TargetEntity.HEIGHT)
					.clientTrackingRange(10)
					.build(TARGET_KEY));

	public static final Item TARGET = ModItems.register("practice_target", TargetItem::new, new Item.Properties().stacksTo(16));
	public static final Item FLARE = ModItems.register("mission_flare", FlareItem::new, new Item.Properties().stacksTo(16));

	public static void initialize() {
		Goals.initialize();
		Mission.initialize();
	}
}
