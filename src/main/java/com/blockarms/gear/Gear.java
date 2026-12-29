package com.blockarms.gear;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.blockarms.BlockArms;
import com.blockarms.ModItems;
import com.blockarms.ModSounds;
import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.core.NonNullList;

/**
 * Attachments: a plate carrier straps over any chestplate, and goggles or a gas mask clip onto any helmet.
 * The attached items are stored on the armour piece underneath.
 */
public final class Gear {
	private static final int MAX_ATTACHED = 3;

	public static final DataComponentType<ItemContainerContents> ATTACHED = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			BlockArms.id("attachments"),
			DataComponentType.<ItemContainerContents>builder()
					.persistent(ItemContainerContents.CODEC)
					.networkSynchronized(ItemContainerContents.STREAM_CODEC)
					.build());

	/** Night vision goggles flipped up out of the way. */
	public static final DataComponentType<Boolean> GOGGLES_OFF = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			BlockArms.id("goggles_off"),
			DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

	/** Players whose night vision came from goggles, so only that is switched off again. */
	private static final Set<UUID> LIT = new HashSet<>();

	public static List<ItemStack> attached(ItemStack host) {
		NonNullList<ItemStack> slots = NonNullList.withSize(MAX_ATTACHED, ItemStack.EMPTY);
		host.getOrDefault(ATTACHED, ItemContainerContents.EMPTY).copyInto(slots);
		List<ItemStack> list = new ArrayList<>(slots);
		list.removeIf(ItemStack::isEmpty);
		return list;
	}

	/** True if this piece of armour is, or carries, the given item. */
	public static boolean has(ItemStack worn, Item piece) {
		if (worn.getItem() == piece) {
			return true;
		}

		return !worn.isEmpty() && attached(worn).stream().anyMatch(stack -> stack.getItem() == piece);
	}

	/** Whether {@code addon} can be strapped onto what is being worn in that slot. */
	static boolean canHost(ItemStack host, ItemStack addon, EquipmentSlot slot) {
		if (host.isEmpty() || host.getItem() instanceof AttachmentItem || host.getItem() == Items.ELYTRA) {
			return false;
		}

		Equippable equippable = host.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.slot() == slot && !has(host, addon.getItem())
				&& attached(host).size() < MAX_ATTACHED;
	}

	static void attach(ItemStack host, ItemStack addon) {
		List<ItemStack> list = attached(host);
		list.add(addon.copyWithCount(1));
		host.set(ATTACHED, ItemContainerContents.fromItems(list));

		if (addon.getItem() == ModItems.PLATE_CARRIER) {
			ItemAttributeModifiers modifiers = host.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
					.withModifierAdded(Attributes.ARMOR,
							new AttributeModifier(BlockArms.id("vest_armor"), 5.0, AttributeModifier.Operation.ADD_VALUE),
							EquipmentSlotGroup.CHEST)
					.withModifierAdded(Attributes.ARMOR_TOUGHNESS,
							new AttributeModifier(BlockArms.id("vest_toughness"), 2.0, AttributeModifier.Operation.ADD_VALUE),
							EquipmentSlotGroup.CHEST);
			host.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
		}
	}

	/** Takes everything off a worn armour piece. Returns the items that came off. */
	private static List<ItemStack> detach(ItemStack host) {
		List<ItemStack> list = attached(host);

		if (list.isEmpty()) {
			return list;
		}

		host.remove(ATTACHED);
		host.remove(GOGGLES_OFF);
		ItemAttributeModifiers modifiers = host.get(DataComponents.ATTRIBUTE_MODIFIERS);

		if (modifiers != null) {
			host.set(DataComponents.ATTRIBUTE_MODIFIERS, new ItemAttributeModifiers(modifiers.modifiers().stream()
					.filter(entry -> !(entry.modifier().id().getNamespace().equals(BlockArms.MOD_ID)
							&& entry.modifier().id().getPath().startsWith("vest_")))
					.toList()));
		}

		return list;
	}

	private static void act(ServerPlayer player, int action) {
		ServerLevel level = (ServerLevel) player.level();

		if (action == GearActionPayload.TOGGLE_GOGGLES) {
			ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);

			if (has(head, ModItems.NIGHT_VISION_GOGGLES)) {
				boolean off = !head.getOrDefault(GOGGLES_OFF, false);
				head.set(GOGGLES_OFF, off);
				level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ATTACH, SoundSource.PLAYERS, 0.5F, off ? 0.9F : 1.5F);
				player.sendOverlayMessage(Component.translatable(off ? "message.blockarms.goggles_up" : "message.blockarms.goggles_down"));
			}

			return;
		}

		if (action == GearActionPayload.TAKE_OFF_ATTACHMENTS) {
			boolean any = false;

			for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
				for (ItemStack item : detach(player.getItemBySlot(slot))) {
					any = true;

					if (!player.getInventory().add(item)) {
						player.spawnAtLocation(level, item);
					}
				}
			}

			if (any) {
				level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ATTACH, SoundSource.PLAYERS, 0.8F, 0.8F);
			}
		}
	}

	private static void tick(ServerPlayer player) {
		ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);

		if (has(head, ModItems.GAS_MASK)) {
			player.removeEffect(MobEffects.POISON);
			player.removeEffect(MobEffects.WITHER);
			player.removeEffect(MobEffects.NAUSEA);
		}

		MobEffectInstance sight = player.getEffect(MobEffects.NIGHT_VISION);

		if (has(head, ModItems.NIGHT_VISION_GOGGLES) && !head.getOrDefault(GOGGLES_OFF, false)) {
			// Topped up well before the point where night vision starts to flicker.
			if (sight == null || sight.getDuration() < 240) {
				player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, false, false, false));
				LIT.add(player.getUUID());
			}
		} else if (LIT.remove(player.getUUID()) && sight != null && sight.getDuration() <= 320) {
			player.removeEffect(MobEffects.NIGHT_VISION);
		}
	}

	public static void initialize() {
		PayloadTypeRegistry.serverboundPlay().register(GearActionPayload.TYPE, GearActionPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(GearActionPayload.TYPE, (payload, context) -> act(context.player(), payload.action()));
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 5 == 0) {
				server.getPlayerList().getPlayers().forEach(Gear::tick);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> LIT.clear());
	}

	private Gear() {
	}
}
