package com.blockarms.client.gear;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import com.blockarms.ModItems;
import com.blockarms.client.ScrambleHelmetRenderer;
import com.blockarms.client.gun.Draw;
import com.blockarms.client.gun.GunShapes;
import com.blockarms.gear.Gear;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The 3D shapes of the worn gear, in model pixels from the body part's pivot:
 * -y is up and -z is the front.
 */
final class GearModels {
	/** Boxes grouped by material. */
	private static final class Shape {
		final Map<String, List<GunShapes.Box>> materials = new LinkedHashMap<>();

		Shape box(String material, float x1, float y1, float z1, float x2, float y2, float z2) {
			this.materials.computeIfAbsent(material, m -> new ArrayList<>()).add(new GunShapes.Box(x1, y1, z1, x2, y2, z2));
			return this;
		}

		void draw(PoseStack poseStack, SubmitNodeCollector collector, int light, ModelPart part) {
			draw(poseStack, collector, light, part, 1.0F, 1.0F, 1.0F, 0.0F);
		}

		/** Stretched about a point {@code centreY} pixels below the pivot, to sit over bulkier armour. */
		void draw(PoseStack poseStack, SubmitNodeCollector collector, int light, ModelPart part, float x, float y, float z, float centreY) {
			poseStack.pushPose();
			part.translateAndRotate(poseStack);
			poseStack.translate(0.0F, centreY / 16, 0.0F);
			poseStack.scale(x, y, z);
			poseStack.translate(0.0F, -centreY / 16, 0.0F);
			this.materials.forEach((material, boxes) -> Draw.boxes(poseStack, collector, light, material, boxes));
			poseStack.popPose();
		}
	}

	private static final Shape VEST = vest();
	private static final Shape HELMET = helmet();
	private static final Shape GOGGLES_DOWN = goggles(-4.4F);
	private static final Shape GOGGLES_UP = goggles(-9.6F);
	private static final Shape GAS_MASK = gasMask();
	private static final Shape RIGHT_LEG = leg(-1);
	private static final Shape LEFT_LEG = leg(1);
	private static final Shape BOOT = boot();

	private static Shape vest() {
		Shape s = new Shape()
				// Front and back plate bags.
				.box("camo", -3.9F, 1.6F, -3.1F, 3.9F, 10.6F, -2.1F)
				.box("camo", -3.9F, 0.8F, 2.1F, 3.9F, 10.6F, 3.1F)
				// Shoulder straps over the top.
				.box("olive", -3.6F, -0.5F, -3.0F, -1.8F, 1.8F, -2.1F)
				.box("olive", 1.8F, -0.5F, -3.0F, 3.6F, 1.8F, -2.1F)
				.box("olive", -3.6F, -0.55F, -2.2F, -1.8F, 0.1F, 2.2F)
				.box("olive", 1.8F, -0.55F, -2.2F, 3.6F, 0.1F, 2.2F)
				// Cummerbund round the sides.
				.box("olive", -4.45F, 7.0F, -2.4F, -3.9F, 10.4F, 2.4F)
				.box("olive", 3.9F, 7.0F, -2.4F, 4.45F, 10.4F, 2.4F)
				// Admin pouch, webbing and a radio with its aerial.
				.box("olive", -2.4F, 2.6F, -3.7F, 2.4F, 5.0F, -3.1F)
				.box("black", -3.7F, 5.6F, -3.25F, 3.7F, 6.0F, -3.1F)
				.box("black", -3.7F, 3.0F, 3.1F, 3.7F, 3.5F, 3.25F)
				.box("black", -3.7F, 6.0F, 3.1F, 3.7F, 6.5F, 3.25F)
				.box("black", -3.8F, 1.6F, 3.1F, -2.0F, 5.4F, 4.0F)
				.box("black", -3.4F, -3.2F, 3.4F, -3.0F, 1.6F, 3.8F)
				// Plate tag.
				.box("tan", -1.3F, 3.1F, -3.85F, 1.3F, 4.3F, -3.7F);

		// Three magazine pouches with the tops of the magazines showing.
		for (int i = 0; i < 3; i++) {
			float x = -3.6F + i * 2.5F;
			s.box("tan", x, 6.6F, -4.3F, x + 2.2F, 10.4F, -3.1F)
					.box("black", x + 0.35F, 5.7F, -4.0F, x + 1.85F, 6.6F, -3.3F)
					.box("black", x + 0.8F, 6.6F, -4.45F, x + 1.4F, 8.4F, -4.3F);
		}

		return s;
	}

	private static Shape helmet() {
		return new Shape()
				// Shell, sitting high cut around the ears.
				.box("camo", -4.6F, -9.2F, -4.6F, 4.6F, -6.0F, 4.6F)
				.box("camo", -3.6F, -9.9F, -3.6F, 3.6F, -9.2F, 3.6F)
				.box("camo", -4.6F, -6.0F, 1.8F, 4.6F, -2.6F, 4.6F)
				.box("olive", -4.75F, -6.2F, -4.75F, 4.75F, -5.7F, -4.0F)
				// Side rails, goggle shroud, chin strap.
				.box("black", -5.0F, -6.6F, -2.8F, -4.6F, -5.6F, 2.6F)
				.box("black", 4.6F, -6.6F, -2.8F, 5.0F, -5.6F, 2.6F)
				.box("black", -1.0F, -8.4F, -5.0F, 1.0F, -6.8F, -4.6F)
				.box("black", -4.4F, -5.6F, -0.6F, -4.1F, 0.2F, 0.4F)
				.box("black", 4.1F, -5.6F, -0.6F, 4.4F, 0.2F, 0.4F)
				.box("black", -4.4F, 0.0F, -4.4F, 4.4F, 0.4F, 0.4F);
	}

	private static Shape goggles(float y) {
		Shape s = new Shape()
				.box("black", -4.7F, y - 0.3F, -4.5F, 4.7F, y + 0.3F, -4.1F)
				.box("black", -4.7F, y - 0.3F, -4.2F, -4.2F, y + 0.3F, 4.4F)
				.box("black", 4.2F, y - 0.3F, -4.2F, 4.7F, y + 0.3F, 4.4F)
				.box("metal", -1.0F, y - 1.4F, -5.6F, 1.0F, y - 0.2F, -4.4F)
				.box("black", -3.0F, y - 0.5F, -5.4F, 3.0F, y + 0.5F, -4.5F);

		for (float x : new float[] {-3.3F, 0.5F}) {
			s.box("black", x, y - 1.2F, -7.4F, x + 2.8F, y + 1.6F, -5.2F)
					.box("metal", x + 0.2F, y - 1.0F, -8.0F, x + 2.6F, y + 1.4F, -7.4F)
					.box("glass", x + 0.6F, y - 0.6F, -8.15F, x + 2.2F, y + 1.0F, -8.0F);
		}

		return s;
	}

	private static Shape gasMask() {
		return new Shape()
				// Face piece, two lenses, the filter canister and straps.
				.box("black", -3.6F, -5.8F, -4.9F, 3.6F, 0.2F, -4.0F)
				.box("metal", -3.2F, -5.1F, -5.2F, -0.6F, -2.6F, -4.9F)
				.box("metal", 0.6F, -5.1F, -5.2F, 3.2F, -2.6F, -4.9F)
				.box("glass", -2.9F, -4.8F, -5.35F, -0.9F, -2.9F, -5.2F)
				.box("glass", 0.9F, -4.8F, -5.35F, 2.9F, -2.9F, -5.2F)
				.box("black", -1.6F, -2.6F, -6.0F, 1.6F, 0.2F, -4.9F)
				.box("olive", -1.9F, -1.9F, -7.6F, 1.9F, 0.9F, -6.0F)
				.box("metal", -1.4F, -1.5F, -7.8F, 1.4F, 0.5F, -7.6F)
				.box("black", -4.45F, -4.8F, -4.4F, -4.05F, -4.0F, 4.4F)
				.box("black", 4.05F, -4.8F, -4.4F, 4.45F, -4.0F, 4.4F)
				.box("black", -4.45F, -4.8F, 4.05F, 4.45F, -4.0F, 4.45F)
				.box("black", -0.5F, -8.45F, -4.4F, 0.5F, -8.05F, 4.45F);
	}

	/** Combat trousers for one leg; {@code outer} is -1 for the right leg, 1 for the left. */
	private static Shape leg(int outer) {
		float a = outer < 0 ? -3.1F : 2.25F;
		return new Shape()
				.box("camo", -2.25F, -0.2F, -2.25F, 2.25F, 9.6F, 2.25F)
				.box("black", -2.35F, 0.0F, -2.35F, 2.35F, 0.9F, 2.35F)
				.box("camo", a, 3.2F, -1.6F, a + 0.85F, 6.4F, 1.6F)
				.box("olive", a - 0.05F, 3.2F, -1.65F, a + 0.9F, 3.9F, 1.65F)
				// Knee pad.
				.box("black", -1.8F, 5.0F, -2.9F, 1.8F, 7.6F, -2.25F)
				.box("metal", -1.2F, 5.6F, -3.1F, 1.2F, 7.0F, -2.9F)
				.box("black", -2.35F, 6.0F, -2.3F, 2.35F, 6.5F, 2.35F);
	}

	private static Shape boot() {
		Shape s = new Shape()
				.box("tan", -2.3F, 7.8F, -2.3F, 2.3F, 11.6F, 2.3F)
				.box("tan", -2.3F, 10.0F, -3.3F, 2.3F, 11.6F, -2.3F)
				.box("black", -2.4F, 11.6F, -3.4F, 2.4F, 12.3F, 2.4F)
				.box("darkwood", -2.35F, 7.6F, -2.35F, 2.35F, 8.2F, 2.35F);

		for (float y : new float[] {8.6F, 9.4F, 10.2F}) {
			s.box("black", -1.0F, y, -2.45F, 1.0F, y + 0.35F, -2.3F);
		}

		return s;
	}

	/**
	 * Draws one piece of gear on the model, if it is one of ours. {@code over} means it is strapped on top of
	 * armour that is not one of these shapes, so it has to be a size up or it would be hidden inside.
	 */
	static void draw(Item piece, ItemStack host, HumanoidModel<?> model, PoseStack poseStack, SubmitNodeCollector collector, int light,
			boolean over) {
		// Helmets, goggles and masks sit around the middle of the head.
		float head = over ? 1.15F : 1.0F;

		if (piece == ModItems.PLATE_CARRIER) {
			VEST.draw(poseStack, collector, light, model.body, over ? 1.16F : 1.0F, 1.0F, over ? 1.16F : 1.0F, 6.0F);
		} else if (piece == ModItems.BALLISTIC_HELMET) {
			HELMET.draw(poseStack, collector, light, model.head, head, head, head, -4.0F);
		} else if (piece == ModItems.SCRAMBLE_HELMET) {
			ScrambleHelmetRenderer.draw(poseStack, collector, light, model.head, over ? 1.18F : 1.0F);
		} else if (piece == ModItems.NIGHT_VISION_GOGGLES) {
			(host.getOrDefault(Gear.GOGGLES_OFF, false) ? GOGGLES_UP : GOGGLES_DOWN)
					.draw(poseStack, collector, light, model.head, head, head, head, -4.0F);
		} else if (piece == ModItems.GAS_MASK) {
			GAS_MASK.draw(poseStack, collector, light, model.head, head, head, head, -4.0F);
		} else if (piece == ModItems.COMBAT_PANTS) {
			float wide = over ? 1.25F : 1.0F;
			RIGHT_LEG.draw(poseStack, collector, light, model.rightLeg, wide, 1.0F, wide, 0.0F);
			LEFT_LEG.draw(poseStack, collector, light, model.leftLeg, wide, 1.0F, wide, 0.0F);
		} else if (piece == ModItems.COMBAT_BOOTS) {
			float wide = over ? 1.4F : 1.0F;
			BOOT.draw(poseStack, collector, light, model.rightLeg, wide, 1.04F, wide, 0.0F);
			BOOT.draw(poseStack, collector, light, model.leftLeg, wide, 1.04F, wide, 0.0F);
		}
	}

	private GearModels() {
	}
}
