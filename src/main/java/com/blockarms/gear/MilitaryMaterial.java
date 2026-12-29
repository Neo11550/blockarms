package com.blockarms.gear;

import java.util.Map;

import com.blockarms.BlockArms;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class MilitaryMaterial {
	public static final int BASE_DURABILITY = 28;
	/** No layer texture: the client draws these pieces as 3D models. */
	public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, BlockArms.id("military"));
	public static final TagKey<Item> REPAIR = TagKey.create(Registries.ITEM, BlockArms.id("repairs_military_gear"));

	public static final ArmorMaterial INSTANCE = new ArmorMaterial(
			BASE_DURABILITY,
			Map.of(ArmorType.HELMET, 3, ArmorType.CHESTPLATE, 5, ArmorType.LEGGINGS, 4, ArmorType.BOOTS, 2),
			8,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			2.0F,
			0.0F,
			REPAIR,
			ASSET);

	private MilitaryMaterial() {
	}
}
