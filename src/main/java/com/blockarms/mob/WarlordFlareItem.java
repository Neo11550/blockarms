package com.blockarms.mob;

import java.util.function.Consumer;

import com.blockarms.play.Spots;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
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

/** Right-click to call out the Warlord. Used up only if he actually comes. */
public class WarlordFlareItem extends Item {
	public WarlordFlareItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			if (!call(serverPlayer)) {
				return InteractionResult.FAIL;
			}

			if (!player.hasInfiniteMaterials()) {
				player.getItemInHand(hand).shrink(1);
			}
		}

		return InteractionResult.SUCCESS;
	}

	private static boolean call(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();

		if (level.getDifficulty() == Difficulty.PEACEFUL) {
			player.sendSystemMessage(Component.translatable("message.blockarms.warlord.peaceful"));
			return false;
		}

		// One at a time.
		if (!level.getEntities(ModMobs.WARLORD, other -> other.isAlive() && other.distanceToSqr(player) < 128 * 128).isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.blockarms.warlord.already"));
			return false;
		}

		// In front of the player if possible, otherwise anywhere close by with room for him.
		double facing = Math.toRadians(player.getYRot() + 90.0F);
		Vec3 at = null;

		for (int attempt = 0; attempt < 32 && at == null; attempt++) {
			double angle = facing + (attempt == 0 ? 0 : (level.getRandom().nextDouble() - 0.5) * (attempt < 8 ? 1.5 : Math.PI * 2));
			double distance = attempt < 20 ? 12.0 : 4.0 + level.getRandom().nextDouble() * 4.0;
			at = Spots.standing(level, player.getX() + Math.cos(angle) * distance, player.getY(),
					player.getZ() + Math.sin(angle) * distance, WarlordMob::room);
		}

		if (at == null) {
			player.sendOverlayMessage(Component.translatable("message.blockarms.warlord.no_room"));
			return false;
		}

		WarlordMob warlord = ModMobs.WARLORD.spawn(level, BlockPos.containing(at), EntitySpawnReason.EVENT);

		if (warlord == null) {
			return false;
		}

		warlord.setTarget(player.isCreative() ? null : player);
		return true;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("tooltip.blockarms.warlord_flare").withStyle(ChatFormatting.RED));
	}
}
