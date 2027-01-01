package com.blockarms.explosive;

import com.blockarms.BlockArms;
import com.blockarms.ModItems;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

/** Registers the grenade, the flashbang and the landmine. */
public final class Explosives {
	public static final EntityType<GrenadeEntity> GRENADE_ENTITY = register("frag_grenade",
			EntityType.Builder.<GrenadeEntity>of(GrenadeEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).updateInterval(1));
	public static final EntityType<GrenadeEntity> FLASHBANG_ENTITY = register("flashbang",
			EntityType.Builder.<GrenadeEntity>of(GrenadeEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).updateInterval(1));
	public static final EntityType<LandmineEntity> LANDMINE_ENTITY = register("landmine",
			EntityType.Builder.<LandmineEntity>of(LandmineEntity::new, MobCategory.MISC).sized(0.7F, 0.15F));

	public static final Item FRAG_GRENADE = ModItems.register("frag_grenade",
			properties -> new GrenadeItem(properties, () -> GRENADE_ENTITY, "tooltip.blockarms.frag_grenade"), new Item.Properties().stacksTo(16));
	public static final Item FLASHBANG = ModItems.register("flashbang",
			properties -> new GrenadeItem(properties, () -> FLASHBANG_ENTITY, "tooltip.blockarms.flashbang"), new Item.Properties().stacksTo(16));
	public static final Item LANDMINE = ModItems.register("landmine", LandmineItem::new, new Item.Properties().stacksTo(16));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BlockArms.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.clientTrackingRange(8).build(key));
	}

	public static void initialize() {
	}
}
