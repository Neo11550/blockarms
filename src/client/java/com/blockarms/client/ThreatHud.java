package com.blockarms.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.blockarms.BlockArms;
import com.blockarms.ModItems;
import com.blockarms.ThreatPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;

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
			Map.entry("panda", 0xE7E7E7), Map.entry("dolphin", 0x8AA3B5), Map.entry("thug", 0x5C5F6E), Map.entry("raider", 0x8E3B28),
			Map.entry("mercenary", 0x74713F), Map.entry("juggernaut", 0x2F332B), Map.entry("bodyguard", 0x3F6B3A), Map.entry("warlord", 0x8A1016));

	private static List<Integer> threats = List.of();

	private record Tag(String text, int colour, int width, int x, int row, boolean inView, int pointer) {
	}

	static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(ThreatPayload.TYPE, (payload, context) -> threats = payload.ids());
		HudElementRegistry.addLast(BlockArms.id("threats"), (graphics, delta) -> draw(graphics, delta.getGameTimeDeltaPartialTick(false)));
	}

	/**
	 * A compass-like strip across the top. A mob you can see has its tag straight above it;
	 * one outside your view is pushed to whichever end you have to turn towards.
	 */
	private static void draw(GuiGraphicsExtractor graphics, float partial) {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null || client.level == null || threats.isEmpty()
				|| !com.blockarms.gear.Gear.has(client.player.getItemBySlot(EquipmentSlot.HEAD), ModItems.SCRAMBLE_HELMET)) {
			return;
		}

		Font font = client.font;
		Camera camera = client.gameRenderer.mainCamera();
		Vec3 eye = camera.position();
		double yaw = Math.toRadians(camera.yRot());
		double pitch = Math.toRadians(camera.xRot());
		Vec3 forward = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
		Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
		double halfWidth = Math.tan(Math.toRadians(camera.getFov()) / 2) * graphics.guiWidth() / graphics.guiHeight();
		int screen = graphics.guiWidth();
		List<Tag> tags = new ArrayList<>();

		// The list is nearest first, so the closest danger gets the top row.
		for (int id : threats) {
			Entity mob = client.level.getEntity(id);

			if (mob == null || !mob.isAlive()) {
				continue;
			}

			Vec3 to = mob.getPosition(partial).add(0, mob.getBbHeight() * 0.6, 0).subtract(eye);
			double depth = to.dot(forward);
			double across = depth > 0.1 ? to.dot(right) / (depth * halfWidth) : 0;
			boolean inView = depth > 0.1 && Math.abs(across) <= 1;
			boolean onRight = to.dot(right) >= 0;
			String text = mob.getName().getString() + " " + Math.round(client.player.distanceTo(mob)) + "m";

			if (!inView) {
				text = onRight ? text + " \u25B6" : "\u25C0 " + text;
			}

			int width = font.width(text) + 8;
			int pointer = (int) Math.round(screen / 2.0 * (1 + across));
			int x = inView ? Mth.clamp(pointer - width / 2, 2, screen - width - 2) : onRight ? screen - width - 2 : 2;
			int row = 0;

			while (overlaps(tags, x, width, row)) {
				row++;
			}

			if (row > 3) {
				continue;
			}

			int colour = COLOURS.getOrDefault(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath(), 0xB04040);
			tags.add(new Tag(text, colour, width, x, row, inView, pointer));
		}

		if (tags.isEmpty()) {
			return;
		}

		// The bar itself, with tick marks and a centre notch.
		graphics.fill(0, 0, screen, 18, 0xA0050506);
		graphics.fill(0, 18, screen, 19, 0xFF3A3F48);

		for (int tick = 1; tick < 24; tick++) {
			int x = tick * screen / 24;
			graphics.fill(x, 15, x + 1, 18, 0xFF5A606B);
		}

		graphics.fill(screen / 2, 11, screen / 2 + 1, 18, 0xFFC8CCD4);

		for (Tag tag : tags) {
			int y = 2 + tag.row() * 19;
			int red = tag.colour() >> 16 & 255;
			int green = tag.colour() >> 8 & 255;
			int blue = tag.colour() & 255;
			boolean light = red * 3 + green * 6 + blue > 1400;

			graphics.fill(tag.x(), y, tag.x() + tag.width(), y + 14, tag.inView() ? 0xFFC8CCD4 : 0xFF6A707A);
			graphics.fill(tag.x() + 1, y + 1, tag.x() + tag.width() - 1, y + 13, 0xFF000000 | tag.colour());
			graphics.text(font, tag.text(), tag.x() + 4, y + 3, light ? 0xFF101010 : 0xFFFFFFFF, !light);

			if (tag.inView()) {
				// A little pointer down at the exact direction of the mob.
				int px = Mth.clamp(tag.pointer(), tag.x() + 3, tag.x() + tag.width() - 4);

				for (int i = 0; i < 3; i++) {
					graphics.fill(px - 2 + i, y + 14 + i, px + 3 - i, y + 15 + i, 0xFFC8CCD4);
				}
			}
		}
	}

	private static boolean overlaps(List<Tag> tags, int x, int width, int row) {
		for (Tag tag : tags) {
			if (tag.row() == row && x < tag.x() + tag.width() + 2 && tag.x() < x + width + 2) {
				return true;
			}
		}

		return false;
	}

	private ThreatHud() {
	}
}
