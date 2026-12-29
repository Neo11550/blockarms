package com.blockarms.client.gear;

import java.util.List;

import com.blockarms.ModItems;
import com.blockarms.gear.Gear;
import com.blockarms.gear.GearActionPayload;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class GearClient {
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void initialize(KeyMapping.Category category) {
		ArmorRenderer.register(new GearArmorRenderer(), ModItems.PLATE_CARRIER, ModItems.BALLISTIC_HELMET,
				ModItems.NIGHT_VISION_GOGGLES, ModItems.GAS_MASK, ModItems.COMBAT_PANTS, ModItems.COMBAT_BOOTS);

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			if (renderer.getModel() instanceof HumanoidModel) {
				helper.register(new GearLayer((RenderLayerParent) renderer));
			}
		});

		KeyMapping goggles = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.blockarms.goggles",
				InputConstants.Type.KEYBOARD, InputConstants.KEY_N, category));
		KeyMapping detach = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.blockarms.detach",
				InputConstants.Type.KEYBOARD, InputConstants.KEY_H, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (goggles.consumeClick()) {
				if (client.player != null) {
					ClientPlayNetworking.send(new GearActionPayload(GearActionPayload.TOGGLE_GOGGLES));
				}
			}

			while (detach.consumeClick()) {
				if (client.player != null) {
					ClientPlayNetworking.send(new GearActionPayload(GearActionPayload.TAKE_OFF_ATTACHMENTS));
				}
			}
		});

		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			List<ItemStack> attached = Gear.attached(stack);

			for (ItemStack addon : attached) {
				lines.add(Component.literal("+ ").append(addon.getHoverName()).withStyle(ChatFormatting.GREEN));
			}
		});
	}

	private GearClient() {
	}
}
