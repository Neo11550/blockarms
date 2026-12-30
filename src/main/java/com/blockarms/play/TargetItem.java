package com.blockarms.play;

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
import net.minecraft.world.phys.Vec3;

/** Right-click to stand a practice target a few blocks ahead. */
public class TargetItem extends Item {
	public TargetItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel server) {
			float yaw = Math.round(player.getYRot() / 90.0F) * 90.0F;
			Vec3 ahead = Vec3.directionFromRotation(0, yaw);
			Vec3 at = Spots.standing(server, player.getX() + ahead.x * 3, player.getY(), player.getZ() + ahead.z * 3,
					spot -> TargetEntity.boxAt(spot, yaw + 180));
			TargetEntity target = at == null ? null : PlayItems.TARGET_ENTITY.create(server, EntitySpawnReason.SPAWN_ITEM_USE);

			if (target == null) {
				if (player instanceof ServerPlayer serverPlayer) {
					serverPlayer.sendOverlayMessage(Component.translatable("message.blockarms.no_room"));
				}

				return InteractionResult.FAIL;
			}

			target.place(at.x, at.y, at.z, yaw + 180);
			server.addFreshEntity(target);
			player.getItemInHand(hand).shrink(1);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("tooltip.blockarms.target").withStyle(ChatFormatting.GRAY));
		lines.accept(Component.translatable("tooltip.blockarms.wall.pack").withStyle(ChatFormatting.DARK_GRAY));
	}
}
