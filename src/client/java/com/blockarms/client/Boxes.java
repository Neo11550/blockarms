package com.blockarms.client;

import java.util.List;

import com.blockarms.BlockArms;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * Draws plain coloured boxes and glows. All sizes are in model pixels (1/16 block),
 * measured from the head pivot: -y is up, -z is the front of the face.
 */
final class Boxes {
	static final int FULL_BRIGHT = 0xF000F0;
	private static final Identifier WHITE = BlockArms.id("textures/misc/white.png");

	static void box(PoseStack poseStack, SubmitNodeCollector collector, int light, int argb,
			float x1, float y1, float z1, float x2, float y2, float z2) {
		float a = x1 / 16, b = y1 / 16, c = z1 / 16, d = x2 / 16, e = y2 / 16, f = z2 / 16;

		collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE), (pose, buffer) -> {
			face(pose, buffer, light, argb, 0, 0, -1, a, b, c, a, e, c, d, e, c, d, b, c);
			face(pose, buffer, light, argb, 0, 0, 1, d, b, f, d, e, f, a, e, f, a, b, f);
			face(pose, buffer, light, argb, -1, 0, 0, a, b, f, a, e, f, a, e, c, a, b, c);
			face(pose, buffer, light, argb, 1, 0, 0, d, b, c, d, e, c, d, e, f, d, b, f);
			face(pose, buffer, light, argb, 0, -1, 0, a, b, f, a, b, c, d, b, c, d, b, f);
			face(pose, buffer, light, argb, 0, 1, 0, a, e, c, a, e, f, d, e, f, d, e, c);
		});
	}

	record Rect(float x1, float y1, float x2, float y2, float z, int argb) {
	}

	/** Many flat glowing rectangles facing the viewer, sent in one batch. */
	static void rects(PoseStack poseStack, SubmitNodeCollector collector, List<Rect> rects) {
		collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE), (pose, buffer) -> {
			for (Rect r : rects) {
				float a = r.x1() / 16, b = r.y1() / 16, c = r.z() / 16, d = r.x2() / 16, e = r.y2() / 16;
				face(pose, buffer, FULL_BRIGHT, r.argb(), 0, 0, -1, a, b, c, a, e, c, d, e, c, d, b, c);
			}
		});
	}

	private static void face(PoseStack.Pose pose, VertexConsumer buffer, int light, int argb,
			float nx, float ny, float nz, float... p) {
		// Sent with both windings so the face shows whichever way culling is set.
		for (int i = 0; i < 4; i++) {
			vertex(pose, buffer, light, argb, nx, ny, nz, p, i);
		}

		for (int i = 3; i >= 0; i--) {
			vertex(pose, buffer, light, argb, nx, ny, nz, p, i);
		}
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, int light, int argb,
			float nx, float ny, float nz, float[] p, int i) {
		buffer.addVertex(pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2])
				.setColor(argb)
				.setUv(i < 2 ? 0 : 1, i == 1 || i == 2 ? 1 : 0)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, nx, ny, nz);
	}

	private Boxes() {
	}
}
