package com.blockarms.client;

import java.util.ArrayList;
import java.util.List;

import com.blockarms.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * A floating, animated computer window that hides an Enderman's face.
 * It hovers between the face and your eyes and always turns toward you.
 * Only a player wearing the helmet sees it.
 */
class EnderCensorLayer<S extends EntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
	private static final int BLACK = 0xFF000000;
	private static final int EDGE = 0xFF2A2D33;

	EnderCensorLayer(RenderLayerParent<S, M> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yaw, float pitch) {
		var player = Minecraft.getInstance().player;

		if (player == null || !com.blockarms.gear.Gear.has(player.getItemBySlot(EquipmentSlot.HEAD), ModItems.SCRAMBLE_HELMET)) {
			return;
		}

		// Find the middle of the head, measured from the camera.
		poseStack.pushPose();
		getParentModel().root().getChild("head").translateAndRotate(poseStack);
		Vector3f head = poseStack.last().pose().transformPosition(new Vector3f(0.0F, -0.25F, 0.0F));
		poseStack.popPose();

		float distance = head.length();

		if (distance < 0.01F) {
			return;
		}

		// Move the window off the face, toward the viewer, and turn it to face the viewer.
		Vector3f toCamera = new Vector3f(head).negate().normalize();
		float lift = Math.min(0.65F, distance * 0.4F);
		Vector3f centre = new Vector3f(toCamera).mul(lift).add(head);

		PoseStack screen = new PoseStack();
		screen.translate(centre.x, centre.y, centre.z);
		screen.mulPose(new Matrix4f()
				.rotateY((float) Math.atan2(toCamera.x, toCamera.z))
				.rotateX((float) -Math.asin(toCamera.y))
				.rotateX((float) Math.PI));

		// Shrink by how much closer it is, so it only ever covers the face and no more of your view.
		float size = 0.75F * (distance - lift) / distance;
		screen.scale(size, size, size);

		drawScreen(screen, collector, state.ageInTicks);
	}

	/**
	 * Solid black windows that never stop moving. The big one always stays over the face;
	 * smaller ones jump around it. Units are 1/16 block, -y is up, smaller z is closer.
	 */
	private static void drawScreen(PoseStack screen, SubmitNodeCollector collector, float age) {
		List<Boxes.Rect> rects = new ArrayList<>();

		window(rects, wander(age, 0, 5, 1.2F), wander(age, 1, 4, 1.0F), 16.0F, 14.0F, 0.0F);

		for (int i = 0; i < 6; i++) {
			int speed = 5 + i % 4;
			float x = wander(age, 10 + i, speed, 9.0F);
			float y = wander(age, 20 + i, speed, 8.0F);
			float width = 7.0F + wander(age, 30 + i, speed + 2, 3.0F);
			float height = 5.0F + wander(age, 40 + i, speed + 1, 2.0F);
			window(rects, x, y, width, height, -0.1F * (i + 1));
		}

		Boxes.rects(screen, collector, rects);
	}

	private static void window(List<Boxes.Rect> rects, float x, float y, float width, float height, float z) {
		float left = x - width / 2;
		float top = y - height / 2;
		rects.add(new Boxes.Rect(left, top, left + width, top + height, z, BLACK));
		// A thin title bar and two "buttons" make it read as a computer window.
		rects.add(new Boxes.Rect(left + 0.3F, top + 1.1F, left + width - 0.3F, top + 1.35F, z - 0.02F, EDGE));
		rects.add(new Boxes.Rect(left + width - 1.2F, top + 0.3F, left + width - 0.5F, top + 0.9F, z - 0.02F, EDGE));
		rects.add(new Boxes.Rect(left + width - 2.3F, top + 0.3F, left + width - 1.6F, top + 0.9F, z - 0.02F, EDGE));
	}

	/** A value between -range and range that slides to a new random spot every few ticks. */
	private static float wander(float age, int seed, int ticks, float range) {
		int step = (int) (age / ticks);
		float blend = Math.min(1.0F, (age / ticks - step) * 2.0F);
		float from = noise(seed, step);
		return (from + (noise(seed, step + 1) - from) * blend) * range;
	}

	private static float noise(int seed, int step) {
		int hash = (seed * 374761393 + step * 668265263) ^ 0x5F3759DF;
		hash = (hash ^ (hash >>> 13)) * 1274126177;
		return ((hash >>> 8) & 1023) / 511.5F - 1.0F;
	}
}
