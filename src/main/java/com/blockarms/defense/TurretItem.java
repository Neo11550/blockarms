package com.blockarms.defense;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Right-click to set up a turret (kind) or a cannon (no kind). Sneak while doing it for an enemy turret. */
public class TurretItem extends Item {
	private final TurretType kind;

	public TurretItem(Properties properties, TurretType kind) {
		super(properties);
		this.kind = kind;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel server)) {
			return InteractionResult.SUCCESS;
		}

		float yaw = player.getYRot();
		Vec3 ahead = Vec3.directionFromRotation(0, yaw);
		DefenseEntity machine = this.kind == null ? Defenses.CANNON_ENTITY.create(server, EntitySpawnReason.SPAWN_ITEM_USE)
				: Defenses.entity(this.kind).create(server, EntitySpawnReason.SPAWN_ITEM_USE);
		Vec3 spot = machine == null ? null : ground(server, machine, player.getX() + ahead.x * 2.2, player.getY(), player.getZ() + ahead.z * 2.2);

		if (spot == null) {
			((ServerPlayer) player).sendOverlayMessage(Component.translatable("message.blockarms.no_room"));
			return InteractionResult.FAIL;
		}

		machine.setPos(spot.x, spot.y, spot.z);
		machine.setOwner(player);
		machine.aim(yaw, 0);

		if (machine instanceof TurretEntity turret) {
			turret.setHostile(player.isShiftKeyDown());
		}

		server.addFreshEntity(machine);
		player.getItemInHand(hand).shrink(1);
		return InteractionResult.SUCCESS;
	}

	private static Vec3 ground(ServerLevel level, DefenseEntity machine, double x, double y, double z) {
		for (int lift = 2; lift >= -4; lift--) {
			Vec3 at = new Vec3(x, Math.floor(y + 0.01) + lift, z);
			AABB space = machine.getType().getDimensions().makeBoundingBox(at);

			if (level.noCollision(space) && !level.noCollision(space.move(0, -0.2, 0))) {
				return at;
			}
		}

		return null;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		String key = this.kind == null ? "cannon" : this.kind.name().toLowerCase(java.util.Locale.ROOT);
		lines.accept(Component.translatable("tooltip.blockarms." + key).withStyle(ChatFormatting.GRAY));

		if (this.kind != null) {
			lines.accept(Component.translatable("tooltip.blockarms.turret_enemy").withStyle(ChatFormatting.RED));
		}

		lines.accept(Component.translatable("tooltip.blockarms.wall.pack").withStyle(ChatFormatting.DARK_GRAY));
	}
}
