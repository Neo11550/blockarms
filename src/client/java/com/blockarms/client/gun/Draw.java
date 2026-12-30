package com.blockarms.client.gun;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import com.blockarms.BlockArms;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Sends textured boxes to the renderer. Sizes are in model pixels (1/16 block). */
public final class Draw {
	private static final Map<String, Identifier> MATERIALS = new HashMap<>();

	public static Identifier material(String name) {
		return MATERIALS.computeIfAbsent(name, n -> BlockArms.id("textures/item/mat_" + n + ".png"));
	}

	/** A whole gun part: one draw per material. */
	public static void part(PoseStack poseStack, SubmitNodeCollector collector, int light, GunShapes.Part part) {
		part.materials().forEach((material, boxes) -> boxes(poseStack, collector, light, material, boxes));
	}

	public static void boxes(PoseStack poseStack, SubmitNodeCollector collector, int light, String material, List<GunShapes.Box> boxes) {
		collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(material(material)), (pose, buffer) -> {
			for (GunShapes.Box b : boxes) {
				float a = b.x1() / 16, c = b.y1() / 16, e = b.z1() / 16, d = b.x2() / 16, f = b.y2() / 16, g = b.z2() / 16;
				float w = Math.min(1, (b.x2() - b.x1()) / 16), h = Math.min(1, (b.y2() - b.y1()) / 16), l = Math.min(1, (b.z2() - b.z1()) / 16);
				quad(pose, buffer, light, 0, 0, -1, 0, 0, w, h, a, c, e, a, f, e, d, f, e, d, c, e);
				quad(pose, buffer, light, 0, 0, 1, 0, 0, w, h, d, c, g, d, f, g, a, f, g, a, c, g);
				quad(pose, buffer, light, -1, 0, 0, 0, 0, l, h, a, c, g, a, f, g, a, f, e, a, c, e);
				quad(pose, buffer, light, 1, 0, 0, 0, 0, l, h, d, c, e, d, f, e, d, f, g, d, c, g);
				quad(pose, buffer, light, 0, -1, 0, 0, 0, w, l, a, c, g, a, c, e, d, c, e, d, c, g);
				quad(pose, buffer, light, 0, 1, 0, 0, 0, w, l, a, f, e, a, f, g, d, f, g, d, f, e);
			}
		});
	}

	/**
	 * Four corners, sent with both windings so it shows whichever way culling is set.
	 * Corner order gets the texture coordinates (u1,v2) (u1,v1) (u2,v1) (u2,v2).
	 */
	public static void quad(PoseStack.Pose pose, VertexConsumer buffer, int light, float nx, float ny, float nz,
			float u1, float v1, float u2, float v2, float... p) {
		for (int i = 0; i < 4; i++) {
			vertex(pose, buffer, light, nx, ny, nz, p, i, i < 2 ? u1 : u2, i == 1 || i == 2 ? v1 : v2);
		}

		for (int i = 3; i >= 0; i--) {
			vertex(pose, buffer, light, nx, ny, nz, p, i, i < 2 ? u1 : u2, i == 1 || i == 2 ? v1 : v2);
		}
	}

	/**
	 * One quad, wound to face outwards. Needed where nothing is culled: the game lights the
	 * back of a face differently, so a second copy would flicker against the first.
	 */
	static void face(PoseStack.Pose pose, VertexConsumer buffer, int light, float nx, float ny, float nz,
			float u1, float v1, float u2, float v2, float... p) {
		for (int i = 3; i >= 0; i--) {
			vertex(pose, buffer, light, nx, ny, nz, p, i, i < 2 ? u1 : u2, i == 1 || i == 2 ? v1 : v2);
		}
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, int light, float nx, float ny, float nz,
			float[] p, int i, float u, float v) {
		buffer.addVertex(pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2])
				.setColor(0xFFFFFFFF)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, nx, ny, nz);
	}

	private Draw() {
	}
}
