package com.blockarms.wall;

import java.util.function.Consumer;

import com.blockarms.ModEntities;
import com.blockarms.ModSounds;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Right-click to put a barrier up in front of you. The item is used up. */
public class WallDeployerItem extends Item {
	public WallDeployerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel server) {
			ItemStack stack = player.getItemInHand(hand);

			if (!deploy(server, player)) {
				if (player instanceof ServerPlayer serverPlayer) {
					serverPlayer.sendOverlayMessage(Component.translatable("message.blockarms.no_room"));
				}

				return InteractionResult.FAIL;
			}

			stack.shrink(1);
		}

		return InteractionResult.SUCCESS;
	}

	/** Stands a wall two or three blocks ahead, facing the player. False if there is no room. */
	private static boolean deploy(ServerLevel level, Player player) {
		float yaw = Math.round(player.getYRot() / 90.0F) * 90.0F;
		Vec3 ahead = Vec3.directionFromRotation(0, yaw);
		boolean alongX = Math.abs(ahead.z) > 0.5;

		for (double distance : new double[] {2.5, 2.0, 3.0, 1.5}) {
			double x = player.getX() + ahead.x * distance;
			double z = player.getZ() + ahead.z * distance;

			// Settle on the ground: try a step up, level, then a little way down.
			for (int lift = 1; lift >= -3; lift--) {
				double y = Math.floor(player.getY() + 0.01) + lift;
				Vec3 at = new Vec3(x, y, z);
				boolean standsOnSomething = !level.noCollision(BarrierEntity.boxAt(at, alongX).move(0, -0.2, 0));

				if (standsOnSomething && level.noCollision(BarrierEntity.boxAt(at, alongX))) {
					BarrierEntity wall = ModEntities.BARRIER.create(level, EntitySpawnReason.SPAWN_ITEM_USE);

					if (wall == null) {
						return false;
					}

					wall.place(x, y, z, alongX);
					level.addFreshEntity(wall);
					level.playSound(null, x, y + 1, z, ModSounds.WALL_DEPLOY, SoundSource.BLOCKS, 1.4F, 1.0F);
					BlockPos below = BlockPos.containing(x, y - 0.5, z);

					if (!level.getBlockState(below).isAir()) {
						level.sendParticles(ParticleTypes.CLOUD, x, y + 0.1, z, 20, alongX ? 1.2 : 0.2, 0.05, alongX ? 0.2 : 1.2, 0.02);
					}

					return true;
				}
			}
		}

		return false;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("tooltip.blockarms.wall").withStyle(ChatFormatting.GRAY));
		lines.accept(Component.translatable("tooltip.blockarms.wall.pack").withStyle(ChatFormatting.DARK_GRAY));
	}
}
