package com.blockarms.mob;

import com.blockarms.BlockArms;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModMobs {
	public static final EntityType<SoldierMob> THUG = soldier("thug", SoldierMob.Rank.THUG);
	public static final EntityType<SoldierMob> RAIDER = soldier("raider", SoldierMob.Rank.RAIDER);
	public static final EntityType<SoldierMob> MERCENARY = soldier("mercenary", SoldierMob.Rank.MERCENARY);
	public static final EntityType<SoldierMob> JUGGERNAUT = soldier("juggernaut", SoldierMob.Rank.JUGGERNAUT);
	public static final EntityType<WarlordMob> WARLORD = register("warlord",
			EntityType.Builder.<WarlordMob>of(WarlordMob::new, MobCategory.MONSTER).fireImmune());
	public static final EntityType<BodyguardMob> BODYGUARD = register("bodyguard",
			EntityType.Builder.<BodyguardMob>of(BodyguardMob::new, MobCategory.CREATURE));

	private static EntityType<SoldierMob> soldier(String name, SoldierMob.Rank rank) {
		return register(name, EntityType.Builder.<SoldierMob>of((type, level) -> new SoldierMob(type, level, rank), MobCategory.MONSTER));
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BlockArms.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
				builder.sized(0.6F, 1.95F).eyeHeight(1.74F).clientTrackingRange(10).build(key));
	}

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(THUG, SoldierMob.Rank.THUG.attributes());
		FabricDefaultAttributeRegistry.register(RAIDER, SoldierMob.Rank.RAIDER.attributes());
		FabricDefaultAttributeRegistry.register(MERCENARY, SoldierMob.Rank.MERCENARY.attributes());
		FabricDefaultAttributeRegistry.register(JUGGERNAUT, SoldierMob.Rank.JUGGERNAUT.attributes());
		FabricDefaultAttributeRegistry.register(WARLORD, SoldierMob.Rank.WARLORD.attributes());
		FabricDefaultAttributeRegistry.register(BODYGUARD, BodyguardMob.attributes());
	}

	private ModMobs() {
	}
}
