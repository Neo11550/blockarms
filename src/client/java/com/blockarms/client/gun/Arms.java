package com.blockarms.client.gun;

import com.mojang.blaze3d.vertex.PoseStack;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;

/** The player's own arms, holding the gun, at their normal Minecraft shape. */
final class Arms {
	private static final float THICKNESS = 0.17F;
	/** Always the same size, close to a Minecraft arm's shape, so it never stretches. */
	private static final float LENGTH = 0.6F;

	/**
	 * Draws one arm, using the player's skin.
	 *
	 * @param shoulder the direction the arm comes from, in camera space
	 * @param hand     where the hand ends up, in camera space
	 */
	static void arm(PoseStack poseStack, SubmitNodeCollector collector, int light, AbstractClientPlayer player,
			boolean right, Vector3f shoulder, Vector3f hand) {
		Vector3f along = new Vector3f(hand).sub(shoulder);
		along.normalize();

		// Point steeply enough up from below that the far end of the arm stays off the screen.
		if (along.y < 0.75F) {
			float flat = (float) Math.sqrt((1 - 0.75F * 0.75F) / Math.max(1.0E-4F, along.x * along.x + along.z * along.z));
			along.set(along.x * flat, 0.75F, along.z * flat);
		}

		// Build the arm's own axes: y runs from the elbow to the hand.
		Vector3f side = new Vector3f(along).cross(0, 0.35F, -1).normalize();
		Vector3f front = new Vector3f(side).cross(along).normalize();
		Vector3f start = new Vector3f(along).mul(-LENGTH + 0.035F).add(hand);
		Matrix4f frame = new Matrix4f(
				side.x, side.y, side.z, 0,
				along.x, along.y, along.z, 0,
				front.x, front.y, front.z, 0,
				start.x, start.y, start.z, 1);

		Identifier skin = player.getSkin().body().texturePath();
		boolean slim = player.getSkin().model() == PlayerModelType.SLIM;
		int width = slim ? 3 : 4;
		float half = THICKNESS * width / 4 / 2;
		float depth = THICKNESS / 2;

		poseStack.pushPose();
		poseStack.mulPose(frame);
		box(poseStack, collector, light, skin, half, LENGTH, depth, right ? 40 : 32, right ? 16 : 48, width);
		// The sleeve layer of the skin, a touch bigger.
		box(poseStack, collector, light, skin, half + 0.011F, LENGTH + 0.011F, depth + 0.011F, right ? 40 : 48, right ? 32 : 48, width);
		poseStack.popPose();
	}

	private static void box(PoseStack poseStack, SubmitNodeCollector collector, int light, Identifier skin,
			float x, float y, float z, int u, int v, int width) {
		collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(skin), (pose, buffer) -> {
			// Skin layout: caps on the top row, then right, front, left and back.
			float top = (v + 4) / 64.0F;
			float bottom = (v + 16) / 64.0F;
			float u0 = u / 64.0F;
			float u1 = (u + 4) / 64.0F;
			float u2 = (u + 4 + width) / 64.0F;
			float u3 = (u + 8 + width) / 64.0F;
			float u4 = (u + 8 + 2 * width) / 64.0F;
			// v runs from shoulder (top of the texture) to hand (bottom).
			Draw.face(pose, buffer, light, -1, 0, 0, u0, bottom, u1, top, -x, 0, -z, -x, y, -z, -x, y, z, -x, 0, z);
			Draw.face(pose, buffer, light, 0, 0, 1, u1, bottom, u2, top, -x, 0, z, -x, y, z, x, y, z, x, 0, z);
			Draw.face(pose, buffer, light, 1, 0, 0, u2, bottom, (u + 8 + width) / 64.0F, top, x, 0, z, x, y, z, x, y, -z, x, 0, -z);
			Draw.face(pose, buffer, light, 0, 0, -1, u3, bottom, u4, top, x, 0, -z, x, y, -z, -x, y, -z, -x, 0, -z);
			float capTop = v / 64.0F;
			Draw.face(pose, buffer, light, 0, -1, 0, u1, top, u2, capTop, -x, 0, -z, -x, 0, z, x, 0, z, x, 0, -z);
			Draw.face(pose, buffer, light, 0, 1, 0, u2, top, (u + 4 + 2 * width) / 64.0F, capTop, -x, y, z, -x, y, -z, x, y, -z, x, y, z);
		});
	}

	private Arms() {
	}
}
