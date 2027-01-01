package com.blockarms;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;

import com.blockarms.radio.WalkieTalkieItem;
import com.blockarms.gear.AttachmentItem;
import com.blockarms.mob.ModMobs;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.SpawnEggItem;
import com.blockarms.gear.MedicalItem;
import com.blockarms.gear.MilitaryMaterial;
import com.blockarms.wall.WallDeployerItem;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class ModItems {
	private static final List<Item> ALL = new ArrayList<>();

	/** Rounds currently loaded in a gun. */
	public static final DataComponentType<Integer> LOADED = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			BlockArms.id("loaded"),
			DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	public static final Item SMALL_ROUNDS = register("small_rounds", Item::new, new Item.Properties());
	public static final Item RIFLE_ROUNDS = register("rifle_rounds", Item::new, new Item.Properties());
	public static final Item HEAVY_ROUNDS = register("heavy_rounds", Item::new, new Item.Properties());
	public static final Item SHOTGUN_SHELLS = register("shotgun_shells", Item::new, new Item.Properties());
	public static final Item GUN_PARTS = register("gun_parts", Item::new, new Item.Properties());

	public static final Item BULLET_HOLDER = register("bullet_holder", BulletHolderItem::new, new Item.Properties().stacksTo(1));

	public static final Item WALL_DEPLOYER = register("wall_deployer", WallDeployerItem::new, new Item.Properties().stacksTo(16));

	public static final Item WALKIE_TALKIE = register("walkie_talkie", WalkieTalkieItem::new, new Item.Properties().stacksTo(1));

	// Military gear.
	public static final Item PLATE_CARRIER = register("plate_carrier",
			properties -> new AttachmentItem(properties, EquipmentSlot.CHEST, "tooltip.blockarms.vest"),
			new Item.Properties()
					.humanoidArmor(MilitaryMaterial.INSTANCE, ArmorType.CHESTPLATE)
					.durability(ArmorType.CHESTPLATE.getDurability(MilitaryMaterial.BASE_DURABILITY)));
	public static final Item BALLISTIC_HELMET = register("ballistic_helmet",
			properties -> new AttachmentItem(properties, EquipmentSlot.HEAD, "tooltip.blockarms.helmet"), new Item.Properties()
			.humanoidArmor(MilitaryMaterial.INSTANCE, ArmorType.HELMET)
			.durability(ArmorType.HELMET.getDurability(MilitaryMaterial.BASE_DURABILITY)));
	public static final Item NIGHT_VISION_GOGGLES = register("night_vision_goggles",
			properties -> new AttachmentItem(properties, EquipmentSlot.HEAD, "tooltip.blockarms.goggles"),
			headGear());
	public static final Item GAS_MASK = register("gas_mask",
			properties -> new AttachmentItem(properties, EquipmentSlot.HEAD, "tooltip.blockarms.gas_mask"),
			headGear());
	public static final Item COMBAT_PANTS = register("combat_pants",
			properties -> new AttachmentItem(properties, EquipmentSlot.LEGS, "tooltip.blockarms.pants"), new Item.Properties()
			.humanoidArmor(MilitaryMaterial.INSTANCE, ArmorType.LEGGINGS)
			.durability(ArmorType.LEGGINGS.getDurability(MilitaryMaterial.BASE_DURABILITY)));
	public static final Item COMBAT_BOOTS = register("combat_boots",
			properties -> new AttachmentItem(properties, EquipmentSlot.FEET, "tooltip.blockarms.boots"), new Item.Properties()
			.humanoidArmor(MilitaryMaterial.INSTANCE, ArmorType.BOOTS)
			.durability(ArmorType.BOOTS.getDurability(MilitaryMaterial.BASE_DURABILITY))
			.attributes(ItemAttributeModifiers.builder()
					.add(Attributes.ARMOR, new AttributeModifier(BlockArms.id("boots_armor"), 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET)
					.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(BlockArms.id("boots_toughness"), 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET)
					.add(Attributes.FALL_DAMAGE_MULTIPLIER, new AttributeModifier(BlockArms.id("boots_landing"), -0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.FEET)
					.build()));
	public static final Item BANDAGE = register("bandage", properties -> new MedicalItem(properties, false), new Item.Properties().stacksTo(16));
	public static final Item MEDKIT = register("medkit", properties -> new MedicalItem(properties, true), new Item.Properties().stacksTo(8));

	// Spawn eggs for the mobs.
	public static final Item BODYGUARD_SPAWN_EGG = egg("bodyguard", ModMobs.BODYGUARD);
	public static final Item THUG_SPAWN_EGG = egg("thug", ModMobs.THUG);
	public static final Item RAIDER_SPAWN_EGG = egg("raider", ModMobs.RAIDER);
	public static final Item MERCENARY_SPAWN_EGG = egg("mercenary", ModMobs.MERCENARY);
	public static final Item JUGGERNAUT_SPAWN_EGG = egg("juggernaut", ModMobs.JUGGERNAUT);
	public static final Item WARLORD_SPAWN_EGG = egg("warlord", ModMobs.WARLORD);
	/** Calls the Warlord out. */
	public static final Item WARLORD_FLARE = register("warlord_flare", com.blockarms.mob.WarlordFlareItem::new,
			new Item.Properties().stacksTo(16).fireResistant());

	/** Only used to draw the flying bullet. */
	public static final Item BULLET = register("bullet", Item::new, new Item.Properties());

	public static final Item SCRAMBLE_HELMET = register("scramble_helmet",
			properties -> new com.blockarms.gear.AttachmentItem(properties, EquipmentSlot.HEAD, "tooltip.blockarms.scramble"), new Item.Properties()
			.humanoidArmor(ScrambleMaterial.INSTANCE, ArmorType.HELMET)
			.durability(ArmorType.HELMET.getDurability(ScrambleMaterial.BASE_DURABILITY))
			.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
					.setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE)
					.setAsset(ScrambleMaterial.ASSET)
					.build()));

	public static final Item AK47 = gun("ak47", new GunSpec(15.0F, 0.6F, 2, true, 30, 50, 80.0, 2.2F, 1, AmmoType.RIFLE));
	public static final Item M16 = gun("m16", new GunSpec(14.0F, 0.65F, 2, true, 30, 46, 96.0, 1.2F, 1, AmmoType.RIFLE));
	public static final Item M4_CARBINE = gun("m4_carbine", new GunSpec(13.0F, 0.65F, 2, true, 30, 42, 80.0, 1.5F, 1, AmmoType.RIFLE));
	public static final Item AR15 = gun("ar15", new GunSpec(14.0F, 0.65F, 4, false, 30, 42, 96.0, 0.8F, 1, AmmoType.RIFLE));
	public static final Item GLOCK17 = gun("glock17", new GunSpec(7.0F, 0.25F, 4, false, 17, 24, 48.0, 2.0F, 1, AmmoType.SMALL));
	public static final Item DESERT_EAGLE = gun("desert_eagle", new GunSpec(14.0F, 0.45F, 10, false, 7, 32, 64.0, 2.5F, 1, AmmoType.SMALL));
	public static final Item UZI = gun("uzi", new GunSpec(7.0F, 0.25F, 1, true, 32, 36, 40.0, 5.0F, 1, AmmoType.SMALL));
	public static final Item MP5 = gun("mp5", new GunSpec(8.0F, 0.3F, 2, true, 30, 36, 48.0, 1.8F, 1, AmmoType.SMALL));
	public static final Item P90 = gun("p90", new GunSpec(7.0F, 0.55F, 1, true, 50, 52, 56.0, 2.2F, 1, AmmoType.SMALL));
	public static final Item BARRETT_M82 = gun("barrett_m82", new GunSpec(60.0F, 0.95F, 30, false, 10, 70, 160.0, 0.1F, 1, AmmoType.HEAVY));
	public static final Item REMINGTON_870 = gun("remington_870", new GunSpec(4.0F, 0.15F, 18, false, 6, 60, 32.0, 6.0F, 8, AmmoType.SHELL));
	public static final Item MOSSBERG_500 = gun("mossberg_500", new GunSpec(4.0F, 0.15F, 16, false, 6, 56, 32.0, 7.0F, 8, AmmoType.SHELL));
	public static final Item COLT_M1911 = gun("colt_m1911", new GunSpec(9.0F, 0.2F, 5, false, 7, 26, 48.0, 1.8F, 1, AmmoType.SMALL));
	public static final Item BERETTA_92FS = gun("beretta_92fs", new GunSpec(7.0F, 0.25F, 4, false, 15, 26, 48.0, 1.8F, 1, AmmoType.SMALL));
	public static final Item SIG_P226 = gun("sig_p226", new GunSpec(8.0F, 0.3F, 5, false, 15, 26, 56.0, 1.5F, 1, AmmoType.SMALL));
	public static final Item RUGER_1022 = gun("ruger_1022", new GunSpec(5.0F, 0.1F, 3, false, 10, 30, 64.0, 0.8F, 1, AmmoType.SMALL));
	public static final Item WINCHESTER_1894 = gun("winchester_1894", new GunSpec(17.0F, 0.55F, 14, false, 7, 50, 96.0, 0.6F, 1, AmmoType.RIFLE));
	public static final Item STEYR_AUG = gun("steyr_aug", new GunSpec(14.0F, 0.65F, 2, true, 30, 46, 96.0, 1.1F, 1, AmmoType.RIFLE));
	public static final Item FN_FAL = gun("fn_fal", new GunSpec(18.0F, 0.75F, 3, true, 20, 50, 96.0, 1.8F, 1, AmmoType.RIFLE));
	public static final Item HK_G36 = gun("hk_g36", new GunSpec(14.0F, 0.65F, 2, true, 30, 44, 96.0, 1.2F, 1, AmmoType.RIFLE));
	public static final Item THOMPSON = gun("thompson", new GunSpec(9.0F, 0.2F, 2, true, 50, 60, 48.0, 2.5F, 1, AmmoType.SMALL));
	public static final Item LEE_ENFIELD = gun("lee_enfield", new GunSpec(19.0F, 0.75F, 22, false, 10, 60, 128.0, 0.3F, 1, AmmoType.RIFLE));
	public static final Item MOSIN_NAGANT = gun("mosin_nagant", new GunSpec(20.0F, 0.75F, 26, false, 5, 50, 128.0, 0.3F, 1, AmmoType.RIFLE));

	public static final Item SCAR_H = gun("scar_h", new GunSpec(18.0F, 0.75F, 3, true, 20, 48, 96.0, 1.5F, 1, AmmoType.RIFLE));
	public static final Item AWM = gun("awm", new GunSpec(45.0F, 0.9F, 30, false, 5, 56, 160.0, 0.1F, 1, AmmoType.HEAVY));
	public static final Item M249_SAW = gun("m249_saw", new GunSpec(13.0F, 0.65F, 1, true, 100, 110, 96.0, 2.4F, 1, AmmoType.RIFLE));
	public static final Item ECLIPSE = gun("eclipse", new GunSpec(60.0F, 0.95F, 1, true, 100, 40, 96.0, 1.2F, 1, AmmoType.HEAVY));
	public static final Item COLT_PYTHON = gun("colt_python", new GunSpec(16.0F, 0.45F, 8, false, 6, 44, 64.0, 1.5F, 1, AmmoType.SMALL));
	public static final Item SPAS12 = gun("spas12", new GunSpec(4.0F, 0.15F, 10, false, 8, 70, 32.0, 6.5F, 9, AmmoType.SHELL));
	public static final Item KRISS_VECTOR = gun("kriss_vector", new GunSpec(9.0F, 0.2F, 1, true, 25, 34, 48.0, 2.2F, 1, AmmoType.SMALL));

	private static Item egg(String name, EntityType<?> type) {
		return register(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(type));
	}

	private static Item.Properties headGear() {
		return new Item.Properties().stacksTo(1)
				.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
						.setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
						.build());
	}

	private static Item gun(String name, GunSpec spec) {
		return register(name, properties -> new GunItem(properties, name, spec), new Item.Properties()
				.stacksTo(1)
				.component(LOADED, 0)
				// Right-click aiming: walk slower, no sprinting.
				.component(DataComponents.USE_EFFECTS, new UseEffects(false, false, 0.5F)));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BlockArms.id(name));
		Item item = factory.apply(properties.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		ALL.add(item);
		return item;
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, BlockArms.id("main"), FabricCreativeModeTab.builder()
				.icon(() -> new ItemStack(AK47))
				.title(Component.translatable("creativeTab.blockarms"))
				.displayItems((parameters, output) -> ALL.stream().filter(item -> item != BULLET).forEach(output::accept))
				.build());
	}

	private ModItems() {
	}
}
