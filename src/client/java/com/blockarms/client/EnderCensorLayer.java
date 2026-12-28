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
	private static final int BLACK = 0xFF03060A;
	private static final int PANEL = 0xFF0B141D;
	private static final int BAR = 0xFF1C2A36;
	private static final int YELLOW = 0xFFFFD83D;
	private static final int DIM = 0xFF7A6A22;
	private static final int GREEN = 0xFF4CFF8A;
	private static final int RED = 0xFFFF4B4B;
	private static final String[] STATUS = {"SCANNING", "FACE FOUND", "BLOCKING", "FACE HIDDEN", "SAFE"};
	private static final String HEX = "0123456789ABCDEF";

	EnderCensorLayer(RenderLayerParent<S, M> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yaw, float pitch) {
		var player = Minecraft.getInstance().player;

		if (player == null || player.getItemBySlot(EquipmentSlot.HEAD).getItem() != ModItems.SCRAMBLE_HELMET) {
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

		drawWindow(screen, collector, (int) state.ageInTicks);
	}

	/** Units are 1/16 block. -y is up, smaller z is closer to the viewer. */
	private static void drawWindow(PoseStack screen, SubmitNodeCollector collector, int tick) {
		Boxes.box(screen, collector, Boxes.FULL_BRIGHT, BLACK, -8.0F, -7.0F, 0.0F, 8.0F, 7.0F, 0.5F);
		Boxes.fadingFrame(screen, collector, -8.0F, -7.0F, 8.0F, 7.0F, -0.02F, 1.2F);

		List<Boxes.Rect> rects = new ArrayList<>();

		// Border and title bar.
		rects.add(new Boxes.Rect(-8.0F, -7.0F, 8.0F, -6.7F, -0.1F, YELLOW));
		rects.add(new Boxes.Rect(-8.0F, 6.7F, 8.0F, 7.0F, -0.1F, YELLOW));
		rects.add(new Boxes.Rect(-8.0F, -6.7F, -7.7F, 6.7F, -0.1F, YELLOW));
		rects.add(new Boxes.Rect(7.7F, -6.7F, 8.0F, 6.7F, -0.1F, YELLOW));
		rects.add(new Boxes.Rect(-7.7F, -6.7F, 7.7F, -4.3F, -0.1F, BAR));
		PixelFont.text(rects, "SCRAMBLE", -7.0F, -6.3F, 0.32F, -0.2F, YELLOW);

		if (tick / 8 % 2 == 0) {
			rects.add(new Boxes.Rect(5.8F, -6.1F, 6.9F, -5.0F, -0.2F, RED));
		}

		// Status message, changes every 1.2 seconds.
		String status = STATUS[tick / 24 % STATUS.length];
		PixelFont.text(rects, status, -PixelFont.width(status, 0.32F) / 2, -3.6F, 0.32F, -0.2F, GREEN);

		// Scrolling data readout.
		rects.add(new Boxes.Rect(-7.0F, -1.4F, 1.0F, 3.6F, -0.1F, PANEL));

		for (int row = 0; row < 3; row++) {
			StringBuilder line = new StringBuilder();
			int seed = (tick / 3 + row) * 0x5E37 + 0x1F3;

			for (int i = 0; i < 6; i++) {
				line.append(HEX.charAt((seed >> (i * 2) ^ seed >> (i + 7)) & 15));
			}

			PixelFont.text(rects, line.toString(), -6.5F, -1.0F + row * 1.5F, 0.24F, -0.2F, row == 2 ? GREEN : DIM);
		}

		// Jumping signal bars.
		for (int i = 0; i < 6; i++) {
			float height = 0.6F + Math.floorMod((tick / 2 + i * 7) * 13, 44) / 10.0F;
			rects.add(new Boxes.Rect(1.8F + i, 3.6F - height, 2.4F + i, 3.6F, -0.2F, YELLOW));
		}

		// Loading bar.
		float progress = (tick % 40) / 39.0F;
		rects.add(new Boxes.Rect(-7.0F, 4.6F, 7.0F, 5.8F, -0.1F, BAR));
		rects.add(new Boxes.Rect(-7.0F, 4.6F, -7.0F + 14.0F * progress, 5.8F, -0.2F, GREEN));

		// Scan line sweeping down the window.
		float scan = -4.1F + (tick % 30) * 0.35F;
		rects.add(new Boxes.Rect(-7.7F, scan, 7.7F, scan + 0.2F, -0.3F, DIM));

		Boxes.rects(screen, collector, rects);
	}
}
