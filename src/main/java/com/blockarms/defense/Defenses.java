package com.blockarms.defense;

import java.util.EnumMap;
import java.util.Map;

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

/** Registers the turrets and the cannon. */
public final class Defenses {
	private static final Map<TurretType, EntityType<TurretEntity>> ENTITIES = new EnumMap<>(TurretType.class);
	private static final Map<TurretType, Item> ITEMS = new EnumMap<>(TurretType.class);

	static {
		for (TurretType kind : TurretType.values()) {
			String name = kind.name().toLowerCase(java.util.Locale.ROOT) + "_turret";
			ENTITIES.put(kind, register(name, EntityType.Builder.<TurretEntity>of(
					(type, level) -> new TurretEntity(type, level, kind), MobCategory.MISC).sized(0.8F, 1.3F)));
			ITEMS.put(kind, ModItems.register(name, properties -> new TurretItem(properties, kind), new Item.Properties().stacksTo(16)));
		}
	}

	public static final EntityType<CannonEntity> CANNON_ENTITY = register("cannon",
			EntityType.Builder.<CannonEntity>of(CannonEntity::new, MobCategory.MISC).sized(1.1F, 1.1F));
	public static final EntityType<CannonballEntity> CANNONBALL_ENTITY = register("cannonball",
			EntityType.Builder.<CannonballEntity>of(CannonballEntity::new, MobCategory.MISC).sized(0.4F, 0.4F).updateInterval(1));
	public static final Item CANNON = ModItems.register("cannon", properties -> new TurretItem(properties, null), new Item.Properties().stacksTo(4));
	public static final Item CANNONBALL = ModItems.register("cannonball", Item::new, new Item.Properties().stacksTo(16));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BlockArms.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.clientTrackingRange(10).build(key));
	}

	public static EntityType<TurretEntity> entity(TurretType kind) {
		return ENTITIES.get(kind);
	}

	public static Item item(TurretType kind) {
		return ITEMS.get(kind);
	}

	public static void initialize() {
	}
}
