package com.blockarms;

import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ScrambleMaterial {
	public static final int BASE_DURABILITY = 33;
	public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, BlockArms.id("scramble"));
	public static final TagKey<Item> REPAIR = TagKey.create(Registries.ITEM, BlockArms.id("repairs_scramble_helmet"));

	public static final ArmorMaterial INSTANCE = new ArmorMaterial(
			BASE_DURABILITY,
			Map.of(ArmorType.HELMET, 3, ArmorType.CHESTPLATE, 8, ArmorType.LEGGINGS, 6, ArmorType.BOOTS, 3),
			10,
			SoundEvents.ARMOR_EQUIP_NETHERITE,
			2.0F,
			0.0F,
			REPAIR,
			ASSET);

	private ScrambleMaterial() {
	}
}
