package com.blockarms.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.blockarms.BlockArms;
import com.blockarms.ModItems;
import com.blockarms.ThreatPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;

/** The helmet's top bar: one tag for every mob that is after you, in that mob's main colour. */
final class ThreatHud {
	private static final Map<String, Integer> COLOURS = Map.ofEntries(
			Map.entry("zombie", 0x4C7A3F), Map.entry("husk", 0x9A8A63), Map.entry("drowned", 0x3E8E7E),
			Map.entry("zombie_villager", 0x5A8A4A), Map.entry("skeleton", 0xC8C8C8), Map.entry("stray", 0x8FA8B0),
			Map.entry("bogged", 0x7A8A52), Map.entry("parched", 0xB9A57C), Map.entry("wither_skeleton", 0x2A2A2A),
			Map.entry("creeper", 0x4CBB3A), Map.entry("spider", 0x4A3A32), Map.entry("cave_spider", 0x164F5C),
			Map.entry("enderman", 0x101014), Map.entry("witch", 0x5B2E7A), Map.entry("slime", 0x6CC352),
			Map.entry("magma_cube", 0x5C1A0A), Map.entry("blaze", 0xE8A21E), Map.entry("ghast", 0xECECEC),
			Map.entry("piglin", 0xE0A47A), Map.entry("piglin_brute", 0x8A5A30), Map.entry("zombified_piglin", 0xD48A8A),
			Map.entry("hoglin", 0xB5654A), Map.entry("zoglin", 0xC8706A), Map.entry("phantom", 0x44548C),
			Map.entry("pillager", 0x55626B), Map.entry("vindicator", 0x7A8486), Map.entry("evoker", 0x3B3F45),
			Map.entry("vex", 0x8FA6C0), Map.entry("ravager", 0x6E6A66), Map.entry("guardian", 0x5F8A7A),
			Map.entry("elder_guardian", 0xC8C2B0), Map.entry("shulker", 0x956B95), Map.entry("silverfish", 0x8C8C8C),
			Map.entry("endermite", 0x3C1A55), Map.entry("warden", 0x0E4650), Map.entry("wither", 0x22201F),
			Map.entry("ender_dragon", 0x151018), Map.entry("breeze", 0xA6B8E8), Map.entry("creaking", 0x5A5048),
			Map.entry("wolf", 0xD7D3D3), Map.entry("bee", 0xEDC343), Map.entry("iron_golem", 0xDBCFC2),
			Map.entry("polar_bear", 0xF2F2F2), Map.entry("llama", 0xC09E7D), Map.entry("goat", 0xD5CDB8),
			Map.entry("panda", 0xE7E7E7), Map.entry("dolphin", 0x8AA3B5));

	private static List<Integer> threats = List.of();

	private record Tag(String text, int colour, int width) {
	}

	static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(ThreatPayload.TYPE, (payload, context) -> threats = payload.ids());
		HudElementRegistry.addLast(BlockArms.id("threats"), (graphics, delta) -> draw(graphics));
	}

	private static void draw(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null || client.level == null || threats.isEmpty()
				|| client.player.getItemBySlot(EquipmentSlot.HEAD).getItem() != ModItems.SCRAMBLE_HELMET) {
			return;
		}

		Font font = client.font;
		List<Tag> tags = new ArrayList<>();
		int total = 0;

		for (int id : threats) {
			Entity mob = client.level.getEntity(id);

			if (mob == null || !mob.isAlive()) {
				continue;
			}

			// Which way to turn to face it.
			float to = (float) Math.toDegrees(Math.atan2(client.player.getX() - mob.getX(), mob.getZ() - client.player.getZ()));
			float turn = Mth.wrapDegrees(to - client.player.getYRot());
			String arrow = Math.abs(turn) < 45 ? "\u25B2" : Math.abs(turn) > 135 ? "\u25BC" : turn > 0 ? "\u25B6" : "\u25C0";
			String text = arrow + " " + mob.getName().getString() + " " + Math.round(client.player.distanceTo(mob)) + "m";
			int colour = COLOURS.getOrDefault(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath(), 0xB04040);
			int width = font.width(text) + 8;

			// Keep to one row; the list is nearest first.
			if (total + width + 3 > graphics.guiWidth() - 8) {
				break;
			}

			tags.add(new Tag(text, colour, width));
			total += width + 3;
		}

		if (tags.isEmpty()) {
			return;
		}

		int x = (graphics.guiWidth() - total + 3) / 2;
		graphics.fill(x - 4, 0, x + total + 1, 18, 0xC0050506);

		for (Tag tag : tags) {
			int red = tag.colour() >> 16 & 255;
			int green = tag.colour() >> 8 & 255;
			int blue = tag.colour() & 255;
			boolean light = red * 3 + green * 6 + blue > 1400;

			graphics.fill(x, 2, x + tag.width(), 16, 0xFF8A8F98);
			graphics.fill(x + 1, 3, x + tag.width() - 1, 15, 0xFF000000 | tag.colour());
			graphics.text(font, tag.text(), x + 4, 5, light ? 0xFF101010 : 0xFFFFFFFF, !light);
			x += tag.width() + 3;
		}
	}

	private ThreatHud() {
	}
}
