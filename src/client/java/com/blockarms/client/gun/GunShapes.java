package com.blockarms.client.gun;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.blockarms.BlockArms;

/** The 3D shapes of the guns, written by tools/make_guns.py. */
public final class GunShapes {
	/** Positions are model pixels: barrel towards +x, y up, z = 8 in the middle. */
	public record Box(float x1, float y1, float z1, float x2, float y2, float z2) {
	}

	/** One movable piece, its boxes grouped by material so each material is drawn in one go. */
	public record Part(Map<String, List<Box>> materials, float minX, float minY, float maxX, float maxY) {
	}

	public record Gun(String kind, String reload, String action, float gripX, float gripY, float foreX, float foreY,
			float muzzleX, float muzzleY, float ejectX, float ejectY, float sight, float recoil, float eye,
			Part body, Part mag, Part act) {
		public boolean isShort() {
			return this.kind.equals("pistol") || this.kind.equals("revolver");
		}
	}

	private static final Map<String, Gun> GUNS = new HashMap<>();
	private static final Map<String, int[]> CYCLES = new HashMap<>();

	public static Gun get(String name) {
		return GUNS.get(name);
	}

	/** {ticks after a shot before the action moves, ticks it takes}. */
	public static int[] cycle(String action) {
		return CYCLES.getOrDefault(action, new int[] {0, 3});
	}

	public static void load() {
		try (Reader reader = new InputStreamReader(
				GunShapes.class.getResourceAsStream("/assets/" + BlockArms.MOD_ID + "/gunshapes.json"), StandardCharsets.UTF_8)) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

			for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("guns").entrySet()) {
				JsonObject g = entry.getValue().getAsJsonObject();
				GUNS.put(entry.getKey(), new Gun(g.get("kind").getAsString(), g.get("reload").getAsString(), g.get("action").getAsString(),
						at(g, "grip", 0), at(g, "grip", 1), at(g, "fore", 0), at(g, "fore", 1), at(g, "muzzle", 0), at(g, "muzzle", 1),
						at(g, "eject", 0), at(g, "eject", 1), g.get("sight").getAsFloat(), g.get("recoil").getAsFloat(),
						g.get("eye").getAsFloat(), part(g, "body"), part(g, "mag"), part(g, "act")));
			}

			for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("cycles").entrySet()) {
				JsonArray c = entry.getValue().getAsJsonArray();
				CYCLES.put(entry.getKey(), new int[] {c.get(0).getAsInt(), c.get(1).getAsInt()});
			}
		} catch (Exception e) {
			throw new IllegalStateException("ArmedBlocks could not read its gun shapes", e);
		}
	}

	private static float at(JsonObject gun, String key, int index) {
		return gun.getAsJsonArray(key).get(index).getAsFloat();
	}

	private static Part part(JsonObject gun, String key) {
		Map<String, List<Box>> materials = new LinkedHashMap<>();
		float minX = 99;
		float minY = 99;
		float maxX = -99;
		float maxY = -99;

		for (JsonElement element : gun.getAsJsonArray(key)) {
			JsonArray b = element.getAsJsonArray();
			Box box = new Box(b.get(1).getAsFloat(), b.get(2).getAsFloat(), b.get(3).getAsFloat(),
					b.get(4).getAsFloat(), b.get(5).getAsFloat(), b.get(6).getAsFloat());
			materials.computeIfAbsent(b.get(0).getAsString(), m -> new ArrayList<>()).add(box);
			minX = Math.min(minX, box.x1());
			minY = Math.min(minY, box.y1());
			maxX = Math.max(maxX, box.x2());
			maxY = Math.max(maxY, box.y2());
		}

		return new Part(materials, minX, minY, maxX, maxY);
	}

	private GunShapes() {
	}
}
